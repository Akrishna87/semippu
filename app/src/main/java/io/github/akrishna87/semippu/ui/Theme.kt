package io.github.akrishna87.semippu.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/** The app's colours. Each has a light and a dark version; the phone's setting picks between them. */
enum class Accent(val label: String, val light: ColorScheme, val dark: ColorScheme) {
    GREEN(
        "Green",
        lightColorScheme(
            primary = Color(0xFF1B6B3A),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFA6F4B5),
            onPrimaryContainer = Color(0xFF00210C),
            secondary = Color(0xFF506352),
            secondaryContainer = Color(0xFFD3E8D3),
            onSecondaryContainer = Color(0xFF0E1F12),
            background = Color(0xFFFBFDF7),
            surface = Color(0xFFFBFDF7),
            surfaceVariant = Color(0xFFDDE5DA),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFEFF5EF),
            surfaceContainer = Color(0xFFE9F0E9),
            surfaceContainerHigh = Color(0xFFE3EAE4),
            surfaceContainerHighest = Color(0xFFDEE4DE),
        ),
        darkColorScheme(
            primary = Color(0xFF8BD79B),
            onPrimary = Color(0xFF00391A),
            primaryContainer = Color(0xFF005227),
            onPrimaryContainer = Color(0xFFA6F4B5),
            secondary = Color(0xFFB7CCB8),
            secondaryContainer = Color(0xFF394B3C),
            onSecondaryContainer = Color(0xFFD3E8D3),
            background = Color(0xFF191C19),
            surface = Color(0xFF191C19),
            surfaceVariant = Color(0xFF414941),
            surfaceContainerLowest = Color(0xFF0C120C),
            surfaceContainerLow = Color(0xFF1A1F1A),
            surfaceContainer = Color(0xFF1E231E),
            surfaceContainerHigh = Color(0xFF282D29),
            surfaceContainerHighest = Color(0xFF333833),
        ),
    ),

    BLUE(
        "Blue",
        lightColorScheme(
            primary = Color(0xFF185EAC),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD9E2FE),
            onPrimaryContainer = Color(0xFF001C3B),
            secondary = Color(0xFF545E78),
            secondaryContainer = Color(0xFFD9E2FE),
            onSecondaryContainer = Color(0xFF0F1B31),
            background = Color(0xFFFBFCFF),
            surface = Color(0xFFFBFCFF),
            surfaceVariant = Color(0xFFDEE2F1),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF1F3FB),
            surfaceContainer = Color(0xFFECEEF5),
            surfaceContainerHigh = Color(0xFFE6E8F0),
            surfaceContainerHighest = Color(0xFFE0E2EA),
        ),
        darkColorScheme(
            primary = Color(0xFFB1C6FD),
            onPrimary = Color(0xFF00315F),
            primaryContainer = Color(0xFF004787),
            onPrimaryContainer = Color(0xFFD9E2FE),
            secondary = Color(0xFFBCC6E4),
            secondaryContainer = Color(0xFF3D465F),
            onSecondaryContainer = Color(0xFFD9E2FE),
            background = Color(0xFF1C1D23),
            surface = Color(0xFF1C1D23),
            surfaceVariant = Color(0xFF434653),
            surfaceContainerLowest = Color(0xFF0F1117),
            surfaceContainerLow = Color(0xFF1C1D23),
            surfaceContainer = Color(0xFF202127),
            surfaceContainerHigh = Color(0xFF2A2C32),
            surfaceContainerHighest = Color(0xFF35373D),
        ),
    ),

    TEAL(
        "Teal",
        lightColorScheme(
            primary = Color(0xFF04696C),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF90F2F5),
            onPrimaryContainer = Color(0xFF012021),
            secondary = Color(0xFF396667),
            secondaryContainer = Color(0xFFBCEBEC),
            onSecondaryContainer = Color(0xFF012021),
            background = Color(0xFFF3FEFF),
            surface = Color(0xFFF3FEFF),
            surfaceVariant = Color(0xFFD0E7E7),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFEAF6F6),
            surfaceContainer = Color(0xFFE5F0F0),
            surfaceContainerHigh = Color(0xFFDFEAEA),
            surfaceContainerHighest = Color(0xFFD9E5E5),
        ),
        darkColorScheme(
            primary = Color(0xFF73D6D8),
            onPrimary = Color(0xFF003738),
            primaryContainer = Color(0xFF024F51),
            onPrimaryContainer = Color(0xFF90F2F5),
            secondary = Color(0xFFA0CFD0),
            secondaryContainer = Color(0xFF204D4F),
            onSecondaryContainer = Color(0xFFBCEBEC),
            background = Color(0xFF171F1F),
            surface = Color(0xFF171F1F),
            surfaceVariant = Color(0xFF374A4B),
            surfaceContainerLowest = Color(0xFF071313),
            surfaceContainerLow = Color(0xFF171F1F),
            surfaceContainer = Color(0xFF1B2323),
            surfaceContainerHigh = Color(0xFF252E2E),
            surfaceContainerHighest = Color(0xFF303939),
        ),
    ),

    PURPLE(
        "Purple",
        lightColorScheme(
            primary = Color(0xFF794B96),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFF2DAFF),
            onPrimaryContainer = Color(0xFF2D034A),
            secondary = Color(0xFF685971),
            secondaryContainer = Color(0xFFEFDCF8),
            onSecondaryContainer = Color(0xFF23162B),
            background = Color(0xFFFEFBFF),
            surface = Color(0xFFFEFBFF),
            surfaceVariant = Color(0xFFE9DFED),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF7F2F9),
            surfaceContainer = Color(0xFFF1ECF3),
            surfaceContainerHigh = Color(0xFFEBE6ED),
            surfaceContainerHighest = Color(0xFFE6E1E8),
        ),
        darkColorScheme(
            primary = Color(0xFFDCBAEE),
            onPrimary = Color(0xFF461B63),
            primaryContainer = Color(0xFF5F337C),
            onPrimaryContainer = Color(0xFFF2DAFF),
            secondary = Color(0xFFD2C0DC),
            secondaryContainer = Color(0xFF504158),
            onSecondaryContainer = Color(0xFFEFDCF8),
            background = Color(0xFF201C21),
            surface = Color(0xFF201C21),
            surfaceVariant = Color(0xFF4C444F),
            surfaceContainerLowest = Color(0xFF140F15),
            surfaceContainerLow = Color(0xFF201C21),
            surfaceContainer = Color(0xFF242025),
            surfaceContainerHigh = Color(0xFF2E2B30),
            surfaceContainerHighest = Color(0xFF39363B),
        ),
    ),

    ORANGE(
        "Orange",
        lightColorScheme(
            primary = Color(0xFF934A1D),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFDBC9),
            onPrimaryContainer = Color(0xFF2E1500),
            secondary = Color(0xFF745849),
            secondaryContainer = Color(0xFFFEDCCA),
            onSecondaryContainer = Color(0xFF2C1605),
            background = Color(0xFFFFFBFA),
            surface = Color(0xFFFFFBFA),
            surfaceVariant = Color(0xFFF1DFD6),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFBF2ED),
            surfaceContainer = Color(0xFFF5ECE8),
            surfaceContainerHigh = Color(0xFFEFE6E2),
            surfaceContainerHighest = Color(0xFFEAE1DC),
        ),
        darkColorScheme(
            primary = Color(0xFFF5BA9A),
            onPrimary = Color(0xFF532201),
            primaryContainer = Color(0xFF773204),
            onPrimaryContainer = Color(0xFFFFDBC9),
            secondary = Color(0xFFE1C0AE),
            secondaryContainer = Color(0xFF5B4133),
            onSecondaryContainer = Color(0xFFFEDCCA),
            background = Color(0xFF221C19),
            surface = Color(0xFF221C19),
            surfaceVariant = Color(0xFF52443D),
            surfaceContainerLowest = Color(0xFF170F0A),
            surfaceContainerLow = Color(0xFF221C19),
            surfaceContainer = Color(0xFF27201D),
            surfaceContainerHigh = Color(0xFF312B27),
            surfaceContainerHighest = Color(0xFF3C3632),
        ),
    ),

    ROSE(
        "Rose",
        lightColorScheme(
            primary = Color(0xFFA43753),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFD9DE),
            onPrimaryContainer = Color(0xFF3F0015),
            secondary = Color(0xFF79555A),
            secondaryContainer = Color(0xFFFFD9DE),
            onSecondaryContainer = Color(0xFF301218),
            background = Color(0xFFFEFBFC),
            surface = Color(0xFFFEFBFC),
            surfaceVariant = Color(0xFFF3DDE0),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFCF1F2),
            surfaceContainer = Color(0xFFF6EBED),
            surfaceContainerHigh = Color(0xFFF1E6E7),
            surfaceContainerHighest = Color(0xFFEBE0E1),
        ),
        darkColorScheme(
            primary = Color(0xFFFFB2BE),
            onPrimary = Color(0xFF660127),
            primaryContainer = Color(0xFF88193C),
            onPrimaryContainer = Color(0xFFFFD9DE),
            secondary = Color(0xFFE6BCC2),
            secondaryContainer = Color(0xFF5F3D43),
            onSecondaryContainer = Color(0xFFFFD9DE),
            background = Color(0xFF231C1D),
            surface = Color(0xFF231C1D),
            surfaceVariant = Color(0xFF544245),
            surfaceContainerLowest = Color(0xFF180F10),
            surfaceContainerLow = Color(0xFF231C1D),
            surfaceContainer = Color(0xFF272021),
            surfaceContainerHigh = Color(0xFF322A2B),
            surfaceContainerHighest = Color(0xFF3D3536),
        ),
    );
}

/** Text size, on top of the size set in the phone's own settings. */
enum class TextSize(val label: String, val scale: Float) {
    SMALL("Small", 0.9f), NORMAL("Normal", 1f), LARGE("Large", 1.15f), EXTRA_LARGE("Extra large", 1.3f),
}

/** Light or dark. Black is dark with a pure black background, which saves battery on AMOLED screens. */
enum class Background(val label: String) {
    SYSTEM("System"), LIGHT("Light"), DARK("Dark"), BLACK("Black");

    fun isDark(phoneIsDark: Boolean) = when (this) {
        SYSTEM -> phoneIsDark
        LIGHT -> false
        DARK, BLACK -> true
    }
}

/** What the person chose on the Appearance screen. */
data class Appearance(
    val accent: Accent = Accent.GREEN,
    val textSize: TextSize = TextSize.NORMAL,
    val background: Background = Background.SYSTEM,
) {
    @Composable
    fun isDark() = background.isDark(isSystemInDarkTheme())
}

@Composable
fun SemippuTheme(appearance: Appearance, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val fontScale = density.fontScale * appearance.textSize.scale
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
        val accent = appearance.accent
        val colors = when {
            appearance.background == Background.BLACK -> accent.dark.copy(
                background = Color.Black, surface = Color.Black,
                surfaceContainerLowest = Color.Black, surfaceContainerLow = Color.Black,
            )
            appearance.isDark() -> accent.dark
            else -> accent.light
        }
        MaterialTheme(colorScheme = colors, content = content)
    }
}
