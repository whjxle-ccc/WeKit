package dev.kitty.app.ui.utils.theme

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Single source of truth for turning [ThemeSettings] into a concrete accent seed and the derived
 * Material 3 color schemes. Shared by [ModuleTheme] and [InjectedUiTheme] so the module UI and the
 * Kitty UI injected into WeChat agree on the same colors.
 */
object SeedResolver {
    private val wallpaperSupported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /** Platform wallpaper accent (primary), or `null` when unavailable (SDK < 31). */
    @SuppressLint("NewApi") // gated on [wallpaperSupported]
    private fun wallpaperAccent(context: Context, dark: Boolean): Int? {
        if (!wallpaperSupported) return null
        val scheme = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        return scheme.primary.toArgb()
    }

    /** The platform wallpaper accent when enabled, otherwise the user's chosen seed color. */
    fun customSeed(context: Context, dark: Boolean): Int =
        if (ThemeSettings.dynamicWallpaper) {
            wallpaperAccent(context, dark) ?: ThemeSettings.seedColor
        } else {
            ThemeSettings.seedColor
        }

    /**
     * Material 3 [ColorScheme] built from [seed].
     *
     * Deliberately does not go through material-kolor's `dynamicColorScheme`: its
     * `com.materialkolor.scheme.DynamicScheme` hierarchy is stripped by R8 in the payload build
     * (the classes only ever appear in method signatures), and resolving those signatures at
     * runtime throws `NoClassDefFoundError` on any attached view. Deriving the key roles from the
     * seed keeps the visual intent without that dependency at draw time.
     */
    fun materialScheme(seed: Int, dark: Boolean): ColorScheme {
        val seedColor = Color(seed)
        val base = if (dark) darkColorScheme() else lightColorScheme()
        return base.copy(
            primary = seedColor,
            onPrimary = if (dark) Color.Black else Color.White,
            primaryContainer = seedColor.copy(alpha = if (dark) 0.35f else 0.20f),
            secondary = seedColor.copy(alpha = 0.85f),
            tertiary = seedColor.copy(alpha = 0.70f),
        )
    }
}
