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
import io.github.akrishna87.semippu.ui.Appearance
import io.github.akrishna87.semippu.ui.SemippuRoot
import io.github.akrishna87.semippu.ui.SemippuTheme

// The scrims Android draws behind 3-button navigation, as enableEdgeToEdge() uses by default.
private val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("appearance", MODE_PRIVATE)
        val saved = Appearance(
            // "background" is where the previous build kept the same choice, with the same names in capitals.
            theme = prefs.getString("theme", null) ?: prefs.getString("background", null)?.lowercase() ?: "system",
            skinColor = prefs.getLong("skinColor", 0L),
            skinTint = prefs.getInt("skinTint", 1),
            fontScale = prefs.getFloat("fontScale", 1f),
            fontFamily = prefs.getString("fontFamily", null) ?: "system",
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
                        clear()
                        putString("theme", it.theme)
                        putLong("skinColor", it.skinColor)
                        putInt("skinTint", it.skinTint)
                        putFloat("fontScale", it.fontScale)
                        putString("fontFamily", it.fontFamily)
                    }
                }
            }
        }
    }
}
