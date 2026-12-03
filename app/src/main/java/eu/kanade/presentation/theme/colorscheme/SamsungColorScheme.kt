// Adapted from https://github.com/Erfan-TAV/car-maintenance-tracker
package eu.kanade.presentation.theme.colorscheme

import android.content.Context
import android.provider.Settings
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * The color palette picked on a Samsung phone. One UI hands other apps its default blue as Android's dynamic colors,
 * whatever palette is picked, but the picked one can be read from its settings.
 */
internal class SamsungColorScheme private constructor(palette: List<Tones>) : BaseColorScheme() {

    private val accent1 = palette[0]
    private val accent2 = palette[1]
    private val accent3 = palette[2]
    private val neutral1 = palette[3]
    private val neutral2 = palette[4]

    override val darkScheme = darkColorScheme(
        primary = accent1[80],
        onPrimary = accent1[20],
        primaryContainer = accent1[30],
        onPrimaryContainer = accent1[90],
        inversePrimary = accent1[40],
        secondary = accent2[80],
        onSecondary = accent2[20],
        secondaryContainer = accent2[30],
        onSecondaryContainer = accent2[90],
        tertiary = accent3[80],
        onTertiary = accent3[20],
        tertiaryContainer = accent3[30],
        onTertiaryContainer = accent3[90],
        background = neutral1[6],
        onBackground = neutral1[90],
        surface = neutral1[6],
        onSurface = neutral1[90],
        surfaceVariant = neutral2[30],
        onSurfaceVariant = neutral2[80],
        surfaceTint = accent1[80],
        inverseSurface = neutral1[90],
        inverseOnSurface = neutral1[20],
        outline = neutral2[60],
        outlineVariant = neutral2[30],
        surfaceBright = neutral1[24],
        surfaceDim = neutral1[6],
        surfaceContainer = neutral1[12],
        surfaceContainerHigh = neutral1[17],
        surfaceContainerHighest = neutral1[22],
        surfaceContainerLow = neutral1[10],
        surfaceContainerLowest = neutral1[4],
    ).withFixedColors()

    override val lightScheme = lightColorScheme(
        primary = accent1[40],
        onPrimary = accent1[100],
        primaryContainer = accent1[90],
        onPrimaryContainer = accent1[10],
        inversePrimary = accent1[80],
        secondary = accent2[40],
        onSecondary = accent2[100],
        secondaryContainer = accent2[90],
        onSecondaryContainer = accent2[10],
        tertiary = accent3[40],
        onTertiary = accent3[100],
        tertiaryContainer = accent3[90],
        onTertiaryContainer = accent3[10],
        background = neutral1[98],
        onBackground = neutral1[10],
        surface = neutral1[98],
        onSurface = neutral1[10],
        surfaceVariant = neutral2[90],
        onSurfaceVariant = neutral2[30],
        surfaceTint = accent1[40],
        inverseSurface = neutral1[20],
        inverseOnSurface = neutral1[95],
        outline = neutral2[50],
        outlineVariant = neutral2[80],
        surfaceBright = neutral1[98],
        surfaceDim = neutral1[87],
        surfaceContainer = neutral1[94],
        surfaceContainerHigh = neutral1[92],
        surfaceContainerHighest = neutral1[90],
        surfaceContainerLow = neutral1[96],
        surfaceContainerLowest = neutral1[100],
    ).withFixedColors()

    private fun ColorScheme.withFixedColors() = copy(
        primaryFixed = accent1[90],
        primaryFixedDim = accent1[80],
        onPrimaryFixed = accent1[10],
        onPrimaryFixedVariant = accent1[30],
        secondaryFixed = accent2[90],
        secondaryFixedDim = accent2[80],
        onSecondaryFixed = accent2[10],
        onSecondaryFixedVariant = accent2[30],
        tertiaryFixed = accent3[90],
        tertiaryFixedDim = accent3[80],
        onTertiaryFixed = accent3[10],
        onTertiaryFixedVariant = accent3[30],
    )

    /** One hue's colors at [TONES]; the tones between them are mixed. */
    internal class Tones(private val colors: List<Color>) {
        operator fun get(tone: Int): Color {
            val index = TONES.indexOfFirst { it <= tone }
            if (TONES[index] == tone) return colors[index]
            val fraction = (tone - TONES[index]) / (TONES[index - 1] - TONES[index]).toFloat()
            return lerp(colors[index], colors[index - 1], fraction)
        }
    }

    companion object {
        private val TONES = listOf(100, 99, 95, 90, 80, 70, 60, 50, 40, 30, 20, 10, 0)

        /** Null without a palette: not a Samsung phone, or the palette is turned off. */
        fun fromSettings(context: Context): SamsungColorScheme? {
            fun setting(name: String) = runCatching {
                Settings.System.getString(context.contentResolver, name)
            }.getOrNull()
            if (setting("wallpapertheme_state") != "1") return null
            return parsePalette(setting("wallpapertheme_color"))?.let(::SamsungColorScheme)
        }

        /** "[-1, -132101, …]": 13 tones each of accent 1–3 and neutral 1–2. Null when it isn't that. */
        internal fun parsePalette(text: String?): List<Tones>? {
            val colors = text?.trim('[', ']')
                ?.split(',')
                ?.map { it.trim().toIntOrNull() ?: return null }
                ?.takeIf { it.size == 5 * TONES.size }
                ?: return null
            return colors.chunked(TONES.size) { tones -> Tones(tones.map { Color(it) }) }
        }
    }
}
