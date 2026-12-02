package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class ConfirmExtendedColors(
    val success: Color,
    val successContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val warning: Color,
    val hairline: Color
)

val LocalConfirmColors = staticCompositionLocalOf {
    ConfirmExtendedColors(
        success = SemanticSuccessLight,
        successContainer = SemanticSuccessContainerLight,
        error = SemanticErrorLight,
        errorContainer = SemanticErrorContainerLight,
        warning = SemanticWarningLight,
        hairline = SilverBorder
    )
}

private val MonochromeLightColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = PureWhite,
    primaryContainer = Alabaster,
    onPrimaryContainer = InkBlack,
    secondary = Charcoal,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFEBEBEB),
    onSecondaryContainer = InkBlack,
    tertiary = SlateGray,
    onTertiary = PureWhite,
    background = OffWhite,
    onBackground = InkBlack,
    surface = PureWhite,
    onSurface = InkBlack,
    surfaceVariant = Alabaster,
    onSurfaceVariant = SlateGray,
    outline = SilverBorder,
    outlineVariant = Color(0xFFEEEEEE),
    error = SemanticErrorLight,
    onError = PureWhite,
    errorContainer = SemanticErrorContainerLight,
    onErrorContainer = SemanticErrorLight
)

private val MonochromeDarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = InkBlack,
    primaryContainer = Graphite,
    onPrimaryContainer = PureWhite,
    secondary = Color(0xFFD4D4D4),
    onSecondary = InkBlack,
    secondaryContainer = Charcoal,
    onSecondaryContainer = PureWhite,
    tertiary = AshGray,
    onTertiary = InkBlack,
    background = InkBlack,
    onBackground = PureWhite,
    surface = Obsidian,
    onSurface = PureWhite,
    surfaceVariant = Charcoal,
    onSurfaceVariant = Color(0xFFB3B3B3),
    outline = DarkBorder,
    outlineVariant = Color(0xFF222222),
    error = SemanticErrorDark,
    onError = InkBlack,
    errorContainer = SemanticErrorContainerDark,
    onErrorContainer = SemanticErrorDark
)

val ConfirmShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Confirm95Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MonochromeDarkColorScheme else MonochromeLightColorScheme
    val extendedColors = if (darkTheme) {
        ConfirmExtendedColors(
            success = SemanticSuccessDark,
            successContainer = SemanticSuccessContainerDark,
            error = SemanticErrorDark,
            errorContainer = SemanticErrorContainerDark,
            warning = SemanticWarningDark,
            hairline = DarkBorder
        )
    } else {
        ConfirmExtendedColors(
            success = SemanticSuccessLight,
            successContainer = SemanticSuccessContainerLight,
            error = SemanticErrorLight,
            errorContainer = SemanticErrorContainerLight,
            warning = SemanticWarningLight,
            hairline = SilverBorder
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalConfirmColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ConfirmTypography,
            shapes = ConfirmShapes,
            content = content
        )
    }
}
