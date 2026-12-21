package app.orbit.hub.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

/**
 * Renders the small Markdown subset release notes use: `#`/`##`/`###` headings, `-`, `*` or
 * `•` bullets, blank lines as paragraph breaks, and inline `**bold**` and `` `code` ``.
 */
@Composable
fun Markdownish(text: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier) {
        var pendingGap = false
        for (raw in text.lines()) {
            val line = raw.trimEnd()
            if (line.isBlank()) { pendingGap = true; continue }
            if (pendingGap) { Spacer(Modifier.height(8.dp)); pendingGap = false }
            when {
                line.startsWith("### ") -> Text(inline(line.removePrefix("### ")), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp))
                line.startsWith("## ") -> Text(inline(line.removePrefix("## ")), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp))
                line.startsWith("# ") -> Text(inline(line.removePrefix("# ")), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp, bottom = 4.dp))
                isBullet(line) -> Row(Modifier.padding(vertical = 2.dp)) {
                    val indent = (line.length - line.trimStart().length).coerceAtMost(8)
                    Spacer(Modifier.width((indent * 6).dp))
                    Text("•", style = MaterialTheme.typography.bodyMedium, color = scheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(inline(line.trimStart().drop(2)), style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                }
                else -> Text(inline(line), style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            }
        }
    }
}

private fun isBullet(line: String): Boolean {
    val t = line.trimStart()
    return t.startsWith("- ") || t.startsWith("* ") || t.startsWith("• ")
}

/** Turns `**bold**` and `` `code` `` spans into styles; everything else is kept verbatim. */
fun inline(text: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end < 0) { append(text.substring(i)); break }
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(text.substring(i + 2, end)) }
                i = end + 2
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end < 0) { append(text.substring(i)); break }
                withStyle(SpanStyle(fontFamily = FontFamily.Monospace)) { append(text.substring(i + 1, end)) }
                i = end + 1
            }
            else -> {
                val next = listOf(text.indexOf("**", i), text.indexOf('`', i)).filter { it >= 0 }.minOrNull() ?: text.length
                append(text.substring(i, next))
                i = next
            }
        }
    }
}
