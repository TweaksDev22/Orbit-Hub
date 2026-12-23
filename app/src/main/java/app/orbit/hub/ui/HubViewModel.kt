package app.orbit.hub.ui

import android.app.Activity
import android.app.Application
import app.orbit.hub.Hub
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.orbit.hub.HubApp
import app.orbit.hub.R
import app.orbit.hub.data.CatalogFormatException
import app.orbit.hub.data.HubRepository
import app.orbit.hub.data.Reports
import app.orbit.hub.install.ApkSignerMismatchException
import app.orbit.hub.install.ApkVerifier
import app.orbit.hub.install.ChecksumMismatchException
import app.orbit.hub.install.Downloader
import app.orbit.hub.install.InstallResult
import app.orbit.hub.install.Installer
import app.orbit.hub.install.SignatureMismatchException
import app.orbit.hub.install.WifiRequiredException
import app.orbit.hub.model.Catalog
import app.orbit.hub.model.HubApp as CatalogApp
import app.orbit.hub.model.HubState
import app.orbit.hub.model.Palette
import app.orbit.hub.model.TaskState
import app.orbit.hub.model.ThemeMode
import app.orbit.hub.work.UpdateWorker
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** One-shot signals for the UI that do not belong in [HubState]. */
sealed class HubEvent {
    /** "Install unknown apps" is off; show a prompt and call [HubViewModel.requestInstallPermission]. */
    data object InstallPermissionRequired : HubEvent()
    /** A transient, already localized message for a snackbar. */
    data class Message(val text: String) : HubEvent()
    /** The user tapped an update notification for [appId]; navigate to its details. */
    data class ShowDetails(val appId: String) : HubEvent()
}

/**
 * Single source of truth for the Hub screens. [state] carries the catalog, what is installed, the running
 * install tasks and the settings; [events] carries one-shot signals. All error texts are already localized.
 */
class HubViewModel(application: Application) : AndroidViewModel(application) {
    private val repo: HubRepository = HubApp.repository(application)
    private val downloader = Downloader(application, repo.client, repo.prefs)
    /** Phone, tablet or TV: decides which catalogue apps [HubState.apps] offers. Read before [_state]. */
    private val formFactor = HubRepository.formFactor(application)

    private val _state = MutableStateFlow(HubState(formFactor = formFactor))
    val state: StateFlow<HubState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<HubEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<HubEvent> = _events.asSharedFlow()

    private val jobs = HashMap<String, Job>()
    private var refreshJob: Job? = null
    private val detectedHuawei = HubRepository.isHuaweiDevice(application)

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) { refreshInstalled() }
    }

    init {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        // Package broadcasts are protected (only the system sends them), so exporting is safe.
        ContextCompat.registerReceiver(application, packageReceiver, filter, ContextCompat.RECEIVER_EXPORTED)

        viewModelScope.launch {
            repo.prefs.flow.collect { prefs ->
                _state.update { it.copy(prefs = prefs, useHuaweiVariant = prefs.huaweiVariant ?: detectedHuawei) }
            }
        }
        viewModelScope.launch { repo.prefs.lastChecked.collect { t -> _state.update { it.copy(lastChecked = t) } } }
        viewModelScope.launch {
            val cached = withContext(Dispatchers.IO) { repo.cachedCatalog() }
            if (cached != null) {
                val installed = withContext(Dispatchers.IO) { repo.installedApps(cached) }
                _state.update { it.copy(catalog = cached, installed = installed, loading = false) }
            }
            refresh(force = false)
        }
    }

    override fun onCleared() {
        runCatching { getApplication<Application>().unregisterReceiver(packageReceiver) }
        super.onCleared()
    }

    // ---- Catalog ----

    /** Reloads the catalog; [force] bypasses the freshness window and asks the server with the cached ETag. */
    fun refresh(force: Boolean = false) {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            _state.update { it.copy(refreshing = true, loading = it.catalog == null) }
            try {
                val catalog = repo.fetchCatalog(force)
                val installed = withContext(Dispatchers.IO) { repo.installedApps(catalog) }
                repo.prefs.setLastChecked(System.currentTimeMillis())
                _state.update { it.copy(catalog = catalog, installed = installed, error = null, loading = false, refreshing = false) }
                refreshDownloads()
            } catch (e: IOException) {
                val cached = withContext(Dispatchers.IO) { repo.cachedCatalog() } ?: _state.value.catalog
                val installed = cached?.let { c -> withContext(Dispatchers.IO) { repo.installedApps(c) } } ?: emptyMap()
                val message = str(if (e is CatalogFormatException) R.string.error_catalog_invalid else R.string.error_catalog_offline)
                _state.update { it.copy(catalog = cached, installed = installed, error = message, loading = false, refreshing = false) }
            }
        }
    }

    /** Fills `state.downloads` from the GitHub Releases API without blocking the catalog. */
    private fun refreshDownloads() {
        viewModelScope.launch {
            val downloads = repo.fetchDownloads()
            if (downloads.isNotEmpty()) _state.update { it.copy(downloads = downloads) }
        }
    }

    /** Opens the "Report a problem" GitHub issue form for [appId], prefilled with version and device. */
    fun report(appId: String) {
        val app = catalogApp(appId) ?: return
        Reports.openReport(getApplication(), Reports.reportUrl(app, _state.value.installed[appId], _state.value.useHuaweiVariant))
    }

    /** Re-reads the installed versions of the catalog's apps (called on package broadcasts too). */
    fun refreshInstalled() {
        val catalog = _state.value.catalog ?: return
        viewModelScope.launch {
            val installed = withContext(Dispatchers.IO) { repo.installedApps(catalog) }
            _state.update { it.copy(installed = installed) }
        }
    }

    // ---- Install tasks ----

    /** Downloads, verifies and installs the latest build of [appId]; progress appears in `state.tasks[appId]`. */
    fun install(appId: String) {
        if (jobs[appId]?.isActive == true) return
        jobs[appId] = viewModelScope.launch { runInstall(appId) }
    }

    /** Installs [ids] one after another (catalog order is the caller's job) and stops at the first failure. */
    fun installAll(ids: List<String>) {
        val pending = ids.filter { jobs[it]?.isActive != true }
        if (pending.isEmpty()) return
        val chain = viewModelScope.launch {
            for (id in pending) if (!runInstall(id)) break
        }
        pending.forEach { jobs[it] = chain }
    }

    /** Stops the download/install of [appId] (and the rest of an "install all" chain it belongs to). */
    fun cancel(appId: String) {
        jobs.remove(appId)?.cancel()
        removeTask(appId)
    }

    fun retry(appId: String) = install(appId)

    /** Clears a finished or failed task from [HubState.tasks]. */
    fun dismissTask(appId: String) {
        if (jobs[appId]?.isActive == true) return
        removeTask(appId)
    }

    fun open(appId: String) {
        val app = catalogApp(appId) ?: return
        if (!Installer.open(getApplication(), app.packageName)) _events.tryEmit(HubEvent.Message(str(R.string.error_open_failed)))
    }

    fun uninstall(appId: String) {
        val app = catalogApp(appId) ?: return
        Installer.uninstall(getApplication(), app.packageName)
    }

    /** True when the app may install packages; when false, call [requestInstallPermission] from an Activity. */
    fun canInstall(): Boolean = Installer.canInstall(getApplication())

    fun requestInstallPermission(activity: Activity) = Installer.requestInstallPermission(activity)

    /** Called by MainActivity when the user taps an update notification. */
    fun showDetails(appId: String) {
        _events.tryEmit(HubEvent.ShowDetails(appId))
    }

    private suspend fun runInstall(appId: String): Boolean {
        val context = getApplication<Application>()
        val catalog = _state.value.catalog
        val app = catalog?.app(appId)
        if (catalog == null || app == null) {
            setTask(appId, TaskState.Failed(str(R.string.error_app_unknown)))
            return false
        }
        if (!Installer.canInstall(context)) {
            setTask(appId, TaskState.Failed(str(R.string.error_install_permission)))
            _events.tryEmit(HubEvent.InstallPermissionRequired)
            return false
        }
        if (Build.VERSION.SDK_INT < app.latest.minSdk) {
            setTask(appId, TaskState.Failed(str(R.string.error_install_min_sdk, app.latest.minSdk)))
            return false
        }
        val build = chooseBuild(app)
        try {
            setTask(appId, TaskState.Downloading(0f, 0L, build.size))
            val channelBuild = app.latest.tag?.let { tag -> build.copy(url = Hub.downloadUrl(tag, build.fileName)) } ?: build
            val file = downloader.download(channelBuild) { bytes, total ->
                val progress = if (total > 0) (bytes.toFloat() / total).coerceIn(0f, 1f) else 0f
                setTask(appId, TaskState.Downloading(progress, bytes, total))
            }
            setTask(appId, TaskState.Verifying)
            withContext(Dispatchers.IO) {
                val expected = catalog.signers[app.signer] ?: ApkVerifier.apkSigner(context, file) ?: throw IOException("Unreadable APK")
                ApkVerifier.verifyApk(context, file, expected)
                ApkVerifier.verifyInstalled(repo.installedInfo(app.packageName), expected)
            }
            setTask(appId, TaskState.Installing)
            return when (val result = Installer.install(context, file)) {
                is InstallResult.Success -> {
                    downloader.delete(build)
                    setTask(appId, TaskState.Done)
                    val installed = withContext(Dispatchers.IO) { repo.installedApps(catalog) }
                    _state.update { it.copy(installed = installed) }
                    delay(DONE_VISIBLE_MS)
                    if (_state.value.tasks[appId] == TaskState.Done) removeTask(appId)
                    true
                }
                is InstallResult.Cancelled, InstallResult.Delegated -> { removeTask(appId); false }
                is InstallResult.Failure -> { setTask(appId, TaskState.Failed(installFailureMessage(result.status))); false }
            }
        } catch (e: CancellationException) {
            removeTask(appId)
            throw e
        } catch (e: Exception) {
            setTask(appId, TaskState.Failed(messageFor(e)))
            return false
        }
    }

    /** The "huawei" variant when this device wants it and the release ships one; else the standard build. */
    private fun chooseBuild(app: CatalogApp) =
        if (_state.value.useHuaweiVariant) app.latest.variants["huawei"] ?: app.latest.build else app.latest.build

    private fun messageFor(e: Exception): String = when (e) {
        is WifiRequiredException -> str(R.string.error_wifi_required)
        is ChecksumMismatchException -> str(R.string.error_checksum)
        is ApkSignerMismatchException -> str(R.string.error_apk_signer)
        is SignatureMismatchException -> str(R.string.error_installed_signer)
        is IOException -> str(R.string.error_network)
        is SecurityException -> str(R.string.error_install_permission)
        else -> str(R.string.error_install_failed)
    }

    private fun installFailureMessage(status: Int): String = when (status) {
        PackageInstaller.STATUS_FAILURE_BLOCKED -> str(R.string.error_install_blocked)
        PackageInstaller.STATUS_FAILURE_CONFLICT -> str(R.string.error_install_conflict)
        PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> str(R.string.error_install_incompatible)
        PackageInstaller.STATUS_FAILURE_INVALID -> str(R.string.error_install_invalid)
        PackageInstaller.STATUS_FAILURE_STORAGE -> str(R.string.error_install_storage)
        STATUS_FAILURE_TIMEOUT -> str(R.string.error_install_timeout)
        else -> str(R.string.error_install_failed)
    }

    private fun setTask(appId: String, task: TaskState) = _state.update { it.copy(tasks = it.tasks + (appId to task)) }
    private fun removeTask(appId: String) = _state.update { it.copy(tasks = it.tasks - appId) }
    private fun catalogApp(appId: String): CatalogApp? = _state.value.catalog?.app(appId)
    private fun str(id: Int, vararg args: Any): String = getApplication<Application>().getString(id, *args)

    // ---- Settings ----

    fun markIntroSeen() { viewModelScope.launch { repo.prefs.setIntroSeen(true) } }

    /** Stores and applies the app language ([tag] BCP-47, null = system); activities recreate automatically. */
    fun setLanguage(tag: String?) {
        viewModelScope.launch {
            repo.prefs.setLanguage(tag)
            HubApp.applyLocale(tag)
        }
    }

    fun setThemeMode(mode: ThemeMode) { viewModelScope.launch { repo.prefs.setThemeMode(mode) } }
    fun setPalette(palette: Palette) { viewModelScope.launch { repo.prefs.setPalette(palette) } }
    fun setWifiOnly(value: Boolean) { viewModelScope.launch { repo.prefs.setWifiOnly(value) } }
    fun setNotifyUpdates(value: Boolean) { viewModelScope.launch { repo.prefs.setNotifyUpdates(value) } }
    fun setHuaweiVariant(value: Boolean?) { viewModelScope.launch { repo.prefs.setHuaweiVariant(value) } }
    /** Testers: also list the apps made for other device types (a TV app on a phone, phone apps on a TV). */
    fun setShowAllPlatforms(value: Boolean) { viewModelScope.launch { repo.prefs.setShowAllPlatforms(value) } }

    fun setAutoCheck(value: Boolean) {
        viewModelScope.launch {
            repo.prefs.setAutoCheck(value)
            if (value) UpdateWorker.schedule(getApplication()) else UpdateWorker.cancel(getApplication())
        }
    }

    private companion object {
        const val DONE_VISIBLE_MS = 1500L
        /** `PackageInstaller.STATUS_FAILURE_TIMEOUT`, which only exists on API 34+. */
        const val STATUS_FAILURE_TIMEOUT = 8
    }
}

/** Convenience for screens: the catalog's apps of one group in display order (unfiltered; prefer [HubState.apps]). */
fun Catalog.group(group: String): List<CatalogApp> = apps.filter { it.group == group }.sortedBy { it.order }
