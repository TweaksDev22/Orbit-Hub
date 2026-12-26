package app.orbit.hub

import app.orbit.hub.data.CatalogParser
import app.orbit.hub.model.FormFactor
import app.orbit.hub.model.HubState
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Which apps each edition offers on which device. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class OfferedAppsTest {
    private fun offered(device: FormFactor, tvEdition: Boolean) =
        HubState(catalog = CatalogParser.parse(TestCatalog.JSON), formFactor = device, tvEdition = tvEdition).apps.map { it.id }

    @Test fun `phones and tablets never see a television app`() {
        val expected = listOf("services", "manager", "hub")
        assertEquals(expected, offered(FormFactor.PHONE, tvEdition = false))
        assertEquals(expected, offered(FormFactor.TABLET, tvEdition = false))
    }

    @Test fun `the television edition offers the television apps`() =
        assertEquals(listOf("services", "movies-tv", "hub-tv"), offered(FormFactor.TV, tvEdition = true))

    @Test fun `the phone edition on a television only offers the television edition`() =
        assertEquals(listOf("hub-tv"), offered(FormFactor.TV, tvEdition = false))
}

object TestCatalog {
    private fun app(id: String, order: Int, group: String, platforms: String, pkg: String = "app.test.$id", pending: Boolean = false) = """
        {"id":"$id","package":"$pkg","order":$order,"group":"$group","platforms":[$platforms],"pending":$pending,"color":"#5B5BFF","signer":"orbit",
         "name":{"en":"Name $id","ar":"اسم $id"},"tagline":{"en":"Tagline $id","ar":"وصف قصير لتطبيق $id يبيّن ما يفعله"},
         "description":{"en":"About $id","ar":"شرح $id"},
         "features":[${(1..8).joinToString { """{"icon":"🎬","title":{"en":"Feature $it","ar":"ميزة $it"},"text":{"en":"Text","ar":"نص يشرح الميزة"}}""" }}],
         "latest":{"versionCode":2,"versionName":"1.1.0","minSdk":24,"notes":{"en":"- One\n- Two","ar":"- أول تغيير\n- ثاني تغيير"},
                   "build":{"url":"https://example.com/$id.apk","sha256":"${if (pending) "" else "ab"}","size":50000000}}}"""

    private const val HANDHELD = "\"phone\",\"tablet\""
    val JSON = """{"schema":1,"signers":{"orbit":"cd"},"apps":[${listOf(
        app("services", 1, "core", "$HANDHELD,\"tv\""), app("manager", 3, "tools", HANDHELD), app("movies-tv", 6, "tools", "\"tv\""),
        app("soon-tv", 7, "tools", "\"tv\"", pending = true), app("hub", 9, "hub", "$HANDHELD,\"tv\""), app("hub-tv", 10, "hub", "\"tv\""),
    ).joinToString()}]}"""
}
