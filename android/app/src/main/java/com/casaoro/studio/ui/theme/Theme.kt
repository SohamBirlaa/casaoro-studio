package com.casaoro.studio.ui.theme

import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.casaoro.studio.ui.motion.LocalReducedMotion

@Immutable
data class CasaOroExtendedColors(
    val accentText: Color,
    val success: Color,
    val warning: Color,
)

val LocalCasaOroExtendedColors = staticCompositionLocalOf {
    CasaOroExtendedColors(
        accentText = CasaOroLightPalette.AccentText,
        success = CasaOroLightPalette.Success,
        warning = CasaOroLightPalette.Warning,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CasaOroLightPalette.Primary,
    onPrimary = CasaOroLightPalette.OnPrimary,
    primaryContainer = CasaOroLightPalette.PrimaryContainer,
    onPrimaryContainer = CasaOroLightPalette.OnPrimaryContainer,
    secondary = CasaOroLightPalette.Secondary,
    onSecondary = CasaOroLightPalette.OnSecondary,
    tertiary = CasaOroLightPalette.Tertiary,
    onTertiary = CasaOroLightPalette.OnTertiary,
    background = CasaOroLightPalette.Background,
    onBackground = CasaOroLightPalette.OnBackground,
    surface = CasaOroLightPalette.Surface,
    onSurface = CasaOroLightPalette.OnSurface,
    surfaceVariant = CasaOroLightPalette.SurfaceVariant,
    onSurfaceVariant = CasaOroLightPalette.OnSurfaceVariant,
    outline = CasaOroLightPalette.Outline,
    outlineVariant = CasaOroLightPalette.OutlineVariant,
    error = CasaOroLightPalette.Error,
    onError = CasaOroLightPalette.OnError,
)

private val DarkColorScheme = darkColorScheme(
    primary = CasaOroDarkPalette.Primary,
    onPrimary = CasaOroDarkPalette.OnPrimary,
    primaryContainer = CasaOroDarkPalette.PrimaryContainer,
    onPrimaryContainer = CasaOroDarkPalette.OnPrimaryContainer,
    secondary = CasaOroDarkPalette.Secondary,
    onSecondary = CasaOroDarkPalette.OnSecondary,
    tertiary = CasaOroDarkPalette.Tertiary,
    onTertiary = CasaOroDarkPalette.OnTertiary,
    background = CasaOroDarkPalette.Background,
    onBackground = CasaOroDarkPalette.OnBackground,
    surface = CasaOroDarkPalette.Surface,
    onSurface = CasaOroDarkPalette.OnSurface,
    surfaceVariant = CasaOroDarkPalette.SurfaceVariant,
    onSurfaceVariant = CasaOroDarkPalette.OnSurfaceVariant,
    outline = CasaOroDarkPalette.Outline,
    outlineVariant = CasaOroDarkPalette.OutlineVariant,
    error = CasaOroDarkPalette.Error,
    onError = CasaOroDarkPalette.OnError,
)

private val CasaOroShapes = Shapes(
    small = RoundedCornerShape(CasaOroSpacing.RadiusSm),
    medium = RoundedCornerShape(CasaOroSpacing.RadiusMd),
    large = RoundedCornerShape(CasaOroSpacing.RadiusLg),
)

@Composable
fun CasaOroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    forceReducedMotion: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemReduced = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1.0f,
        ) == 0f
    }.getOrDefault(false)

    val extended = if (darkTheme) {
        CasaOroExtendedColors(
            accentText = CasaOroDarkPalette.AccentText,
            success = CasaOroDarkPalette.Success,
            warning = CasaOroDarkPalette.Warning,
        )
    } else {
        CasaOroExtendedColors(
            accentText = CasaOroLightPalette.AccentText,
            success = CasaOroLightPalette.Success,
            warning = CasaOroLightPalette.Warning,
        )
    }

    CompositionLocalProvider(
        LocalCasaOroExtendedColors provides extended,
        LocalReducedMotion provides (forceReducedMotion ?: systemReduced),
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = CasaOroTypography,
            shapes = CasaOroShapes,
            content = content,
        )
    }
}
