package com.zykrave.anirumy.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.zykrave.anirumy.core.model.AppColorMode
import com.zykrave.anirumy.core.resources.ColorUtils.isBlack
import com.zykrave.anirumy.core.resources.ColorUtils.isWhite
import com.zykrave.anirumy.core.resources.seed
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.materialkolor.dynamiccolor.ColorSpec

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AniHyouTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    blackColors: Boolean = false,
    appColor: Color? = null,
    appColorMode: AppColorMode = AppColorMode.DEFAULT,
    paletteStyle: PaletteStyle = PaletteStyle.Fidelity,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        appColorMode == AppColorMode.PROFILE || appColorMode == AppColorMode.CUSTOM -> {
            val isMonochrome = appColor != null && (appColor.isBlack || appColor.isWhite)
            dynamicColorScheme(
                seedColor = appColor ?: seed,
                isDark = darkTheme,
                isAmoled = blackColors,
                style = if (isMonochrome) PaletteStyle.Monochrome else paletteStyle,
                specVersion = ColorSpec.SpecVersion.SPEC_2025,
            )
        }

        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            val colors = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

            dynamicColorScheme(
                primary = colors.primary,
                isDark = darkTheme,
                isAmoled = blackColors,
                style = paletteStyle,
                specVersion = ColorSpec.SpecVersion.SPEC_2025,
            )
        }

        else -> dynamicColorScheme(
            seedColor = seed,
            isDark = darkTheme,
            isAmoled = blackColors,
            style = paletteStyle,
            specVersion = ColorSpec.SpecVersion.SPEC_2025
        )
    }

    val finalColorScheme = if (darkTheme) {
        colorScheme.copy(
            surfaceContainer = Color(0xFF1C1D2C),
            surfaceContainerHigh = Color(0xFF2A2B3D),
        )
    } else {
        colorScheme.copy(
            background = Color(0xFFF2EBDD),
            surface = Color(0xFFF2EBDD),
            surfaceBright = Color(0xFFFBF8F1),
            surfaceContainerLowest = Color(0xFFFBF8F1),
            surfaceContainerLow = Color(0xFFF9F4EA),
            surfaceContainer = Color(0xFFF9F4EA),
            surfaceContainerHigh = Color(0xFFF2EBDD),
            surfaceContainerHighest = Color(0xFFDDD3C2),
            surfaceDim = Color(0xFFDDD3C2),
            surfaceVariant = Color(0xFFDDD3C2),
            outlineVariant = Color(0xFFDDD3C2),
            onBackground = Color(0xFF1A1714),
            onSurface = Color(0xFF1A1714),
            onSurfaceVariant = Color(0xFF6E665B),
        )
    }

    MaterialExpressiveTheme(
        colorScheme = finalColorScheme,
        content = content
    )
}