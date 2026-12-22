package com.example.sharedmusic.design.theme

import android.app.Activity
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.core.view.WindowCompat
import com.example.sharedmusic.logic.settings.SharyThemeMode

// Цветовая схема Material 3 для тёмной «чёрной бумаги»
private val SharyDarkColorScheme = darkColorScheme(
    primary = SharyPaper,
    onPrimary = SharyInk,
    primaryContainer = SharyCharcoal,
    onPrimaryContainer = SharyPaper,
    secondary = SharyCharcoal,
    onSecondary = SharyPaper,
    background = SharyContour,
    onBackground = SharyPaper,
    surface = SharyInk,
    onSurface = SharyPaper,
    surfaceVariant = SharyCharcoal,
    onSurfaceVariant = SharyGraphite,
    outline = SharyPaper
)

// Цветовая схема Material 3 для светлых тем на базе молочной бумаги и чёрных чернил
private val SharyLightColorScheme = lightColorScheme(
    primary = SharyInk,
    onPrimary = SharyPaper,
    primaryContainer = SharyPaperDim,
    onPrimaryContainer = SharyInk,
    secondary = SharyPaperDim,
    onSecondary = SharyInk,
    background = SharyPaper,
    onBackground = SharyInk,
    surface = SharyWhite,
    onSurface = SharyInk,
    surfaceVariant = SharyPaperDim,
    onSurfaceVariant = SharyInkMuted,
    outline = SharyContour
)

// Точка доступа к монохромной палитре SHARY из любого Composable
object SharyThemeTokens {
    val surfaces: SharySurfacePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalSharySurfacePalette.current
}

// Корневая обёртка темы SHARY с поддержкой 3 режимов: Тёмная, Серая и Светлая.
// Все тексты по умолчанию используют шрифт Inter (см. LocalSharyTextStyle).
@Composable
fun SharyTheme(
    darkTheme: Boolean = true,
    themeMode: SharyThemeMode? = null,
    preset: SharyColorPreset = SharyColorPreset.MILK_BLACK,
    forceLightSystemBars: Boolean = false,
    content: @Composable () -> Unit
) {
    val resolvedMode = themeMode ?: if (darkTheme) SharyThemeMode.GRAY else SharyThemeMode.LIGHT

    val surfacePalette = when (preset) {
        SharyColorPreset.MILK_BLACK -> when (resolvedMode) {
            SharyThemeMode.DARK -> TrueDarkMilkBlackSurfacePalette
            SharyThemeMode.GRAY -> DarkMilkBlackSurfacePalette
            SharyThemeMode.LIGHT -> LightMilkBlackSurfacePalette
        }
    }

    val colorScheme = if (surfacePalette.isLight) SharyLightColorScheme else SharyDarkColorScheme

    val view = LocalView.current
    val isPreview = LocalInspectionMode.current
    if (isPreview) {
        // Android Studio previews do not run SharyApplication.onCreate().
        val ready = androidx.compose.runtime.remember(view) { androidx.compose.runtime.mutableStateOf(false) }
        androidx.compose.runtime.LaunchedEffect(view) {
            com.example.sharedmusic.localization.Strings.select(view.context, "ru")
            ready.value = true
        }
        if (!ready.value) return
    } else {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            val lightBars = forceLightSystemBars || surfacePalette.isLight
            controller.isAppearanceLightStatusBars = lightBars
            controller.isAppearanceLightNavigationBars = lightBars
        }
    }

    val defaultTextStyle = TextStyle(
        fontFamily = SharyFontFamily,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal
    )

    CompositionLocalProvider(
        LocalSharySurfacePalette provides surfacePalette,
        LocalSharyTextStyle provides defaultTextStyle,
        // Единый шрифт Inter для всех Text() в приложении (Material3 читает LocalTextStyle)
        LocalTextStyle provides defaultTextStyle
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SharyTypography,
            content = content
        )
    }
}
