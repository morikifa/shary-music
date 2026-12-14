package com.example.sharedmusic.design.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.sharedmusic.R

// ============================================================================
// Типографика комикс-интерфейса SHARY: Inter (OFL) — плотный гротеск
// с высоким контрастом жирных начертаний. Крупные заголовки — ExtraBold,
// подписи — Medium, всё остальное — Regular.
// ============================================================================

val SharyFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold)
)

// Готовые стили для экранов (fontFamily всегда Inter)
object SharyText {
    val Display = TextStyle(
        fontFamily = SharyFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.6).sp
    )
    val Title = TextStyle(
        fontFamily = SharyFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.4).sp
    )
    val Headline = TextStyle(
        fontFamily = SharyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp
    )
    val Body = TextStyle(
        fontFamily = SharyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 19.sp
    )
    val BodyStrong = TextStyle(
        fontFamily = SharyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    )
    val Caption = TextStyle(
        fontFamily = SharyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
    val Label = TextStyle(
        fontFamily = SharyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
    val Micro = TextStyle(
        fontFamily = SharyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.3.sp
    )
}

// Базовый стиль по умолчанию для всех Text/BasicTextField в приложении
val LocalSharyTextStyle = staticCompositionLocalOf {
    TextStyle(fontFamily = SharyFontFamily)
}

// Material3 Typography с семейством Inter
val SharyTypography = Typography(
    displayLarge = SharyText.Display.copy(fontSize = 34.sp, lineHeight = 38.sp),
    displayMedium = SharyText.Display.copy(fontSize = 30.sp, lineHeight = 34.sp),
    displaySmall = SharyText.Display,
    headlineLarge = SharyText.Title.copy(fontSize = 24.sp, lineHeight = 28.sp),
    headlineMedium = SharyText.Title,
    headlineSmall = SharyText.Headline.copy(fontSize = 18.sp),
    titleLarge = SharyText.Title.copy(fontSize = 18.sp, lineHeight = 22.sp),
    titleMedium = SharyText.Headline,
    titleSmall = SharyText.BodyStrong,
    bodyLarge = SharyText.Body,
    bodyMedium = SharyText.Body.copy(fontSize = 13.sp),
    bodySmall = SharyText.Caption,
    labelLarge = SharyText.Label.copy(fontSize = 13.sp),
    labelMedium = SharyText.Label,
    labelSmall = SharyText.Micro
)

object SharyType {
    val textStyle: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = LocalSharyTextStyle.current
}
