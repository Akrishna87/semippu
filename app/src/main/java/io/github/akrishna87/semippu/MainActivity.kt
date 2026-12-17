package io.github.akrishna87.semippu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import io.github.akrishna87.semippu.ui.Accent
import io.github.akrishna87.semippu.ui.Appearance
import io.github.akrishna87.semippu.ui.SemippuRoot
import io.github.akrishna87.semippu.ui.SemippuTheme
import io.github.akrishna87.semippu.ui.TextSize

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("appearance", MODE_PRIVATE)
        val saved = Appearance(
            Accent.entries.firstOrNull { it.name == prefs.getString("accent", null) } ?: Accent.GREEN,
            TextSize.entries.firstOrNull { it.name == prefs.getString("textSize", null) } ?: TextSize.NORMAL,
        )
        setContent {
            var appearance by remember { mutableStateOf(saved) }
            SemippuTheme(appearance) {
                SemippuRoot(appearance) {
                    appearance = it
                    prefs.edit { putString("accent", it.accent.name).putString("textSize", it.textSize.name) }
                }
            }
        }
    }
}
