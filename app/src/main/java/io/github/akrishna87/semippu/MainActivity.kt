package io.github.akrishna87.semippu

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import io.github.akrishna87.semippu.ui.Accent
import io.github.akrishna87.semippu.ui.Appearance
import io.github.akrishna87.semippu.ui.Background
import io.github.akrishna87.semippu.ui.SemippuRoot
import io.github.akrishna87.semippu.ui.SemippuTheme
import io.github.akrishna87.semippu.ui.TextSize

// The scrims Android draws behind 3-button navigation, as enableEdgeToEdge() uses by default.
private val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("appearance", MODE_PRIVATE)
        val saved = Appearance(
            Accent.entries.firstOrNull { it.name == prefs.getString("accent", null) } ?: Accent.GREEN,
            TextSize.entries.firstOrNull { it.name == prefs.getString("textSize", null) } ?: TextSize.NORMAL,
            Background.entries.firstOrNull { it.name == prefs.getString("background", null) } ?: Background.SYSTEM,
        )
        setContent {
            var appearance by remember { mutableStateOf(saved) }
            // Status and navigation bar icons follow the chosen background, not the phone's.
            val dark = appearance.isDark()
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { dark },
                )
                onDispose {}
            }
            SemippuTheme(appearance) {
                SemippuRoot(appearance) {
                    appearance = it
                    prefs.edit {
                        putString("accent", it.accent.name)
                        putString("textSize", it.textSize.name)
                        putString("background", it.background.name)
                    }
                }
            }
        }
    }
}
