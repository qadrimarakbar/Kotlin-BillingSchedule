package com.qadri.billingschedule.ui.theme

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat


// 🔥 Data Class untuk Custom Colors
data class ExtendedColors(
    val barLineColor: Color,
    val textCardInvoiceColor: Color,
    val TextTitleColor: Color,
)

// 🔥 Default Custom Colors
val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        barLineColor = BarLightLineColor,
        textCardInvoiceColor = TextLightCardInvoiceColor,
        TextTitleColor = TextLightTitleColor
    )
}

// 🔥 Light & Dark Color Scheme
private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    primaryContainer = PrimaryContainer,
    onPrimary = Color(0xFFFFFFFF),
    surface = LightGray,
    onSurface = DarkGray,
    background = Color(0xFF000000),
    onBackground = Color(0x97000000),
)

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    primaryContainer = PrimaryContainer,
    onPrimary = Color(0xFF212121),
    surface = LightGray,
    onSurface = DarkGray,
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFFEEEEEE),
)

// 🔥 Custom Theme
@Composable
fun MyAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // 🔥 CustomColor
    val extendedColors = ExtendedColors(
        barLineColor = if (darkTheme) BarDarkLineColor else BarLightLineColor,
        textCardInvoiceColor = if (darkTheme) TextDarkCardInvoiceColor else TextLightCardInvoiceColor,
        TextTitleColor = if (darkTheme) TextDarkTitleColor else TextLightTitleColor,
    )

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}

// 🔥 Ekstensi untuk Akses Custom Warna
val MaterialTheme.extendedColors: ExtendedColors
    @Composable
    get() = LocalExtendedColors.current

@Composable
fun StatusBar(color: Color) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as ComponentActivity).window
        window.statusBarColor = color.toArgb()
        val insetsController = WindowInsetsControllerCompat(window, view)
        insetsController.isAppearanceLightStatusBars = color.luminance() > 0.5f
    }
}