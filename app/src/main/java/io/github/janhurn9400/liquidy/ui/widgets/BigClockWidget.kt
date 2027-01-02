package io.github.janhurn9400.liquidy.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.janhurn9400.liquidy.ui.Inter
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// Layout in pt of a 183 pt tall, 360 pt wide widget [ESTIMATED]
private const val REF_H = 183f
private const val REF_W = 360f

/** Weekday and date bottom left, hour over minute large on the right. */
@Composable
internal fun BigClockWidget(modifier: Modifier) {
    val now by produceState(LocalDateTime.now()) {
        while (true) { value = LocalDateTime.now(); delay(1000L - System.currentTimeMillis() % 1000) }
    }
    val hour = if (android.text.format.DateFormat.is24HourFormat(LocalContext.current)) "HH" else "h"
    val locale = Locale.getDefault()
    fun fmt(pattern: String) = now.format(DateTimeFormatter.ofPattern(pattern, locale))
    BoxWithConstraints(modifier.background(widgetBackground(Color(0xFF111113)))) {
        val s = minOf(maxHeight.value / REF_H, maxWidth.value / REF_W)
        fun style(size: Float, weight: FontWeight, color: Color) = TextStyle(fontFamily = Inter, fontWeight = weight,
            fontSize = (size * s).sp, lineHeight = (size * 1.05f * s).sp, color = color)
        Box(Modifier.fillMaxSize().padding(horizontal = (20f * s).dp, vertical = (16f * s).dp)) {
            Column(Modifier.align(Alignment.BottomStart)) {
                BasicText(fmt("EEEE"), maxLines = 1, style = style(34f, FontWeight.Bold, Color.White))
                BasicText(fmt("d MMMM").uppercase(locale), maxLines = 1, style = style(14f, FontWeight.SemiBold, Color.White))
            }
            Column(Modifier.align(Alignment.CenterEnd), horizontalAlignment = Alignment.End) {
                BasicText(fmt(hour), maxLines = 1, style = style(70f, FontWeight.SemiBold, Color(0xFFB9B9BE)))
                BasicText(fmt("mm"), maxLines = 1, style = style(70f, FontWeight.SemiBold, Color(0xFFB9B9BE)))
            }
        }
    }
}
