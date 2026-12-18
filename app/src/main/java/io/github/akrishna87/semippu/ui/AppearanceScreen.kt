package io.github.akrishna87.semippu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

const val APPEARANCE = "appearance"

/** Colour and text size. Changes apply at once, so the screen itself is the preview. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppearanceScreen(appearance: Appearance, onChange: (Appearance) -> Unit, onBack: () -> Unit) {
    val dark = appearance.isDark()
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { Heading("Colour") }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Accent.entries.forEach { a ->
                        Swatch(a, if (dark) a.dark else a.light, a == appearance.accent) {
                            onChange(appearance.copy(accent = a))
                        }
                    }
                }
            }
            item { Heading("Background") }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Background.entries.forEach { b ->
                        FilterChip(
                            selected = b == appearance.background,
                            onClick = { onChange(appearance.copy(background = b)) },
                            label = { Text(b.label) },
                        )
                    }
                }
            }
            item {
                Text(
                    "System follows your phone's light or dark setting. Dark is charcoal grey; Black is pure black, which saves battery on AMOLED screens.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item { Heading("Text size") }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextSize.entries.forEach { t ->
                        FilterChip(
                            selected = t == appearance.textSize,
                            onClick = { onChange(appearance.copy(textSize = t)) },
                            label = { Text(t.label) },
                        )
                    }
                }
            }
            item { Heading("Preview") }
            item { Preview() }
        }
    }
}

@Composable
private fun Heading(s: String) {
    Text(s, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun Swatch(accent: Accent, colors: androidx.compose.material3.ColorScheme, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .width(64.dp)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .background(colors.primary, CircleShape)
                .border(3.dp, if (selected) MaterialTheme.colorScheme.onSurface else colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Icon(Icons.Filled.Check, null, tint = colors.onPrimary)
        }
        Text(accent.label, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
    }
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
