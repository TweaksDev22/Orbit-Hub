package app.orbit.hub.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import app.orbit.hub.R
import app.orbit.hub.ui.theme.OrbitColors

/** One row of the specifications table. [mono] renders the value in a monospace face. */
data class SpecRow(val label: String, val value: String, val mono: Boolean = false, val verified: Boolean = false)

/** A two-column label/value table inside a glass card, with a "Verified" badge where asked. */
@Composable
fun SpecTable(rows: List<SpecRow>, modifier: Modifier = Modifier) {
    GlassCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
        Column {
            rows.forEachIndexed { i, row ->
                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.Top) {
                    Text(row.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.42f))
                    Column(Modifier.weight(0.58f)) {
                        Text(
                            row.value,
                            style = if (row.mono) MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace) else MaterialTheme.typography.bodyMedium,
                        )
                        if (row.verified) {
                            Spacer(Modifier.size(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Outlined.Verified, contentDescription = null, Modifier.size(16.dp), tint = OrbitColors.Emerald)
                                Text(stringResource(R.string.spec_verified), style = MaterialTheme.typography.labelMedium, color = OrbitColors.Emerald)
                            }
                        }
                    }
                }
            }
        }
    }
}
