package io.github.janhurn9400.liquidy.ui.widgets

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.janhurn9400.liquidy.R
import io.github.janhurn9400.liquidy.data.NotificationBadges
import io.github.janhurn9400.liquidy.data.SystemControls
import io.github.janhurn9400.liquidy.ui.Inter
import kotlinx.coroutines.delay

/** Share of the widget height (from the bottom) that holds previous / play / next, in equal thirds of the left half. */
private const val CONTROLS_BAND = 0.34f
private const val CONTROLS_WIDTH = 0.6f
private const val REF_H = 197f
private const val SPOTIFY = "com.spotify.music"

/**
 * A tap at ([x], [y]) inside a music widget of [w]×[h] px: previous / play-pause / next if it hits the controls.
 * False = not on a control (the player app opens).
 */
fun musicWidgetControl(x: Float, y: Float, w: Float, h: Float): Boolean {
    val media = SystemControls.media.value ?: return false
    if (y < h * (1f - CONTROLS_BAND) || x > w * CONTROLS_WIDTH) return false
    val t = media.controller.transportControls
    when ((x / (w * CONTROLS_WIDTH / 3f)).toInt()) {
        0 -> t.skipToPrevious()
        1 -> if (media.playing) t.pause() else t.play()
        else -> t.skipToNext()
    }
    return true
}

/** The running player, else Spotify; without notification access its settings page (needed to see what plays). */
internal fun musicAppIntent(context: Context): Intent? {
    if (!NotificationBadges.hasAccess(context)) { NotificationBadges.requestAccess(context); return null }
    val pm = context.packageManager
    return SystemControls.media.value?.controller?.packageName?.let { pm.getLaunchIntentForPackage(it) }
        ?: pm.getLaunchIntentForPackage(SPOTIFY)
        ?: Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
}

/** Light player card: title and controls on the left, the cover as a record on the right. */
@Composable
internal fun MusicWidget(modifier: Modifier) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { while (true) { SystemControls.refreshMedia(context); delay(1000L) } }
    val media = SystemControls.media.value
    val ink = Color(0xFF111113)
    BoxWithConstraints(modifier.background(widgetBackground(Color(0xFFF4F4F2)))) {
        val s = maxHeight.value / REF_H
        val disc = minOf(maxHeight.value * 0.72f, maxWidth.value * 0.42f)
        Box(Modifier.align(Alignment.CenterEnd).padding(end = (14f * s).dp).size(disc.dp).clip(CircleShape).background(ink),
            contentAlignment = Alignment.Center) {
            media?.art?.let { Image(it.asImageBitmap(), null, Modifier.size((disc * 0.62f).dp).clip(CircleShape), contentScale = ContentScale.Crop) }
            Box(Modifier.size((disc * 0.07f).dp).clip(CircleShape).background(Color(0xFFF4F4F2)))
        }
        Column(Modifier.padding((16f * s).dp).width((maxWidth.value - disc - 40f * s).dp)) {
            BasicText(media?.title?.ifEmpty { null } ?: stringResource(R.string.widget_music), maxLines = 2, overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = (17f * s).sp, color = ink))
            BasicText(media?.artist?.ifEmpty { null } ?: stringResource(R.string.widget_music_hint), maxLines = 2, overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFamily = Inter, fontSize = (13f * s).sp, color = ink.copy(alpha = 0.6f)))
        }
        // glyph centres = the middles of the three tap areas of [musicWidgetControl]
        val third = maxWidth.value * CONTROLS_WIDTH / 3f
        val glyph = 22f * s
        repeat(3) { i ->
            Canvas(Modifier.offset((third * i + (third - glyph) / 2).dp, (maxHeight.value * (1f - CONTROLS_BAND / 2) - glyph / 2).dp).size(glyph.dp)) {
                when (i) {
                    0 -> { triangle(ink, 0.5f, 0f); triangle(ink, 0f, 0.5f) }
                    2 -> { triangle(ink, 0f, 0.5f); triangle(ink, 0.5f, 1f) }
                    else -> if (media?.playing == true) {
                        drawRect(ink, Offset(size.width * 0.2f, 0f), androidx.compose.ui.geometry.Size(size.width * 0.22f, size.height))
                        drawRect(ink, Offset(size.width * 0.58f, 0f), androidx.compose.ui.geometry.Size(size.width * 0.22f, size.height))
                    } else triangle(ink, 0.15f, 0.95f)
                }
            }
        }
    }
}

/** Triangle from [from] (base) to [to] (tip), as fractions of the width. */
private fun DrawScope.triangle(color: Color, from: Float, to: Float) = drawPath(Path().apply {
    moveTo(size.width * from, size.height * 0.15f); lineTo(size.width * to, size.height / 2); lineTo(size.width * from, size.height * 0.85f); close()
}, color)
