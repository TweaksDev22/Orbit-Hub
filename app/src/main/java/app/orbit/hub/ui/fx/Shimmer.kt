package app.orbit.hub.ui.fx

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.orbit.hub.ui.theme.LocalDarkTheme

/** A specular sweep travelling across the content every ~1.8 s; used for loading skeletons. */
fun Modifier.shimmerSweep(enabled: Boolean = true): Modifier = composed {
    if (!enabled) return@composed this
    val t by rememberInfiniteTransition(label = "shimmer").animateFloat(
        -0.6f, 1.6f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), label = "sweep",
    )
    val dark = LocalDarkTheme.current
    val c = if (dark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.7f)
    drawWithContent {
        drawContent()
        val x = size.width * t
        drawRect(
            Brush.linearGradient(
                listOf(Color.Transparent, c, Color.Transparent),
                start = Offset(x - size.width * 0.25f, 0f), end = Offset(x + size.width * 0.25f, size.height),
            ),
        )
    }
}

/** A glass card the size of an app card with placeholder bars, used while the catalog loads. */
@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    val bar = if (LocalDarkTheme.current) Color.White.copy(alpha = 0.10f) else Color(0xFF1B1F3B).copy(alpha = 0.08f)
    GlassSurface(modifier.fillMaxWidth().shimmerSweep(LocalAmbientMotion.current), shadow = false) {
        Row(Modifier.padding(14.dp)) {
            Box(Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(bar))
            Spacer(Modifier.width(14.dp))
            Column {
                Box(Modifier.fillMaxWidth(0.5f).height(16.dp).clip(RoundedCornerShape(8.dp)).background(bar))
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth(0.8f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(bar))
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth(0.35f).height(10.dp).clip(RoundedCornerShape(5.dp)).background(bar))
            }
        }
    }
}
