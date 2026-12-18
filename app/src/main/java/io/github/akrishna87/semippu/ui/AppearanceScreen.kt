package io.github.akrishna87.semippu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs

const val APPEARANCE = "appearance"

/** Theme, colour, text size and font, as in Sievr. Changes apply at once, so the screen itself is the preview. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppearanceScreen(appearance: Appearance, onChange: (Appearance) -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Appearance") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { Heading("Theme") }
            item {
                FlowRow {
                    themeChoices.forEach { (id, label) ->
                        FilterChip(appearance.theme == id, { onChange(appearance.copy(theme = id)) }, { Text(label) }, Modifier.padding(end = 6.dp))
                    }
                }
            }
            item { Heading("App colour", Modifier.padding(top = 8.dp)) }
            item {
                FlowRow(Modifier.padding(top = 6.dp)) {
                    skinChoices.forEach { (c, label) ->
                        val selected = appearance.skinColor == c
                        Column(
                            Modifier.padding(end = 10.dp, bottom = 8.dp).clickable { onChange(appearance.copy(skinColor = c)) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(skinSwatch(c))
                                    .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier),
                                contentAlignment = Alignment.Center,
                            ) { if (selected) Icon(Icons.Filled.Check, "Selected", tint = Color.White) }
                            Text(label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            item { Text("Background tint", style = MaterialTheme.typography.labelMedium) }
            item {
                FlowRow {
                    listOf(0 to "Off", 1 to "Light", 2 to "Strong").forEach { (v, label) ->
                        FilterChip(appearance.skinTint == v, { onChange(appearance.copy(skinTint = v)) }, { Text(label) }, Modifier.padding(end = 6.dp))
                    }
                }
            }
            item { Heading("Text size", Modifier.padding(top = 8.dp)) }
            item {
                FlowRow {
                    textSizeChoices.forEach { (label, scale) ->
                        FilterChip(
                            abs(appearance.fontScale - scale) < 0.01f, { onChange(appearance.copy(fontScale = scale)) },
                            { Text(label) }, Modifier.padding(end = 6.dp),
                        )
                    }
                }
            }
            item { Heading("Font", Modifier.padding(top = 8.dp)) }
            item {
                FlowRow {
                    fontChoices.forEach { (id, label) ->
                        FilterChip(
                            appearance.fontFamily == id, { onChange(appearance.copy(fontFamily = id)) },
                            { Text(label, fontFamily = fontFamilyFor(id)) }, Modifier.padding(end = 6.dp),
                        )
                    }
                }
            }
            item { Heading("Preview", Modifier.padding(top = 8.dp)) }
            item { Preview() }
        }
    }
}

@Composable
private fun Heading(s: String, modifier: Modifier = Modifier) {
    Text(s, modifier, style = MaterialTheme.typography.titleSmall)
}

/** A small copy of a result card and table, to see the choice on real numbers. */
@Composable
private fun Preview() {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("PPF after 15 years", style = MaterialTheme.typography.labelLarge)
            Text("₹40,68,209", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("40.68 lakh")
        }
    }
    Column(Modifier.padding(top = 8.dp)) {
        TableRow("", "Deposited", "Opening balance", "Interest", "Balance", weight = FontWeight.Medium)
        TableRow("Year 1", "₹1,50,000", "₹0", "₹10,650", "₹1,60,650")
        TableRow("Year 2", "₹1,50,000", "₹1,60,650", "₹22,056", "₹3,32,706")
    }
}
