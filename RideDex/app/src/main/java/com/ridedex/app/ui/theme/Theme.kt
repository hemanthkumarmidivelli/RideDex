package com.ridedex.app.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ridedex.app.model.RideThemeMode

val CyanAccent = Color(0xFF00E5FF)
val AmberAccent = Color(0xFFFFB300)
val EmeraldAccent = Color(0xFF10B981)
val CrimsonAccent = Color(0xFFFF3B5C)

private val MidnightScheme = darkColorScheme(
    primary = CyanAccent,
    background = Color(0xFF05070A),
    surface = Color(0xAA121824),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC)
)

private val SolarScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    background = Color(0xFFDBE4F0),
    surface = Color(0xCCFFFFFF),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

@Composable
fun RideDexTheme(mode: RideThemeMode, content: @Composable () -> Unit) {
    val scheme = if (mode == RideThemeMode.MIDNIGHT_CARBON) MidnightScheme else SolarScheme
    MaterialTheme(colorScheme = scheme, content = content)
}

fun Modifier.obsidianGlass(
    isDark: Boolean,
    cornerRadius: Dp = 22.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val bg = if (isDark) Color(0xAD121824) else Color(0xC8FFFFFF)
    val topHighlight = if (isDark) Color(0x40FFFFFF) else Color(0xE6FFFFFF)
    val border = if (isDark) Color(0x28FFFFFF) else Color(0x220F172A)
    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(listOf(bg.copy(alpha = bg.alpha + 0.06f), bg)),
            shape
        )
        .border(1.dp, Brush.verticalGradient(listOf(topHighlight, border)), shape)
}

fun Modifier.optionalBackdropBlur(radius: Dp = 18.dp): Modifier {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.blur(radius)
    } else {
        this
    }
}
