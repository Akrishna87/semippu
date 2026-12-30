package io.github.akrishna87.semippu.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import io.github.akrishna87.semippu.Bank
import io.github.akrishna87.semippu.BankRates
import io.github.akrishna87.semippu.depositProducts
import io.github.akrishna87.semippu.loanProducts
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

const val BANK = "bank:"

fun day(d: LocalDate): String = d.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))

private const val CAVEAT =
    "Banks change their rates often, deposit rates depend on the tenure, and loan rates on your credit score and " +
        "income. Check with the bank before you decide."

/** The Banks tab: every bank, with its best FD rate and its lowest home loan rate. */
@Composable
fun BankList(padding: PaddingValues, rates: BankRates, status: String?, refreshing: Boolean, onRefresh: () -> Unit, onOpen: (String) -> Unit) {
    LazyColumn(contentPadding = padding) {
        item {
            Text(
                "Rates as of ${day(rates.asOf)}, from rate comparison sites. $CAVEAT",
                Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onRefresh, enabled = !refreshing) { Text(if (refreshing) "Checking…" else "Refresh") }
                status?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
        for ((sector, banks) in rates.banks.groupBy { it.sector }) {
            item {
                Text(
                    if (sector == "Public") "Public sector banks" else "Private banks",
                    Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            items(banks, key = { it.id }) { b ->
                val summary = listOfNotNull(
                    b.rates["fd"]?.let { "FD ${it.text()}" },
                    b.rates["home"]?.let { "Home loan ${it.text()}" },
                ).joinToString(" · ")
                ListItem(
                    headlineContent = { Text(b.name) },
                    supportingContent = { if (summary.isNotEmpty()) Text(summary) },
                    modifier = Modifier.clickable { onOpen(BANK + b.id) },
                )
            }
        }
    }
}

/** One bank: its deposit and loan rates, and a link to its website. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankScreen(bank: Bank, rates: BankRates, onBack: () -> Unit) {
    val uri = LocalUriHandler.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(bank.name) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            )
        },
    ) { padding ->
        LazyColumn(contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 24.dp)) {
            item {
                Text(
                    "Rates as of ${day(rates.asOf)}",
                    Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            for ((heading, products) in listOf("Deposits" to depositProducts, "Loans" to loanProducts)) {
                item {
                    Text(
                        heading,
                        Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                items(products, key = { it.first }) { (key, label) ->
                    val r = bank.rates[key]
                    ListItem(
                        headlineContent = { Text(label) },
                        trailingContent = {
                            Text(
                                r?.text() ?: "Not listed",
                                style = if (r != null) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                                color = if (r != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                }
            }
            item {
                Text(
                    "Loan rates are the lowest the bank offers, for borrowers with a good credit score; a range runs to " +
                        "the highest. \"Not listed\" means the comparison sites didn't have it: the bank's website will. $CAVEAT",
                    Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                OutlinedButton(onClick = { runCatching { uri.openUri(bank.site) } }, Modifier.padding(horizontal = 16.dp)) {
                    Text("${bank.name}'s website")
                }
            }
            if (rates.sources.isNotEmpty()) {
                item {
                    Text(
                        "Sources: " + rates.sources.joinToString(", ") { it.removePrefix("https://").substringBefore('/') }.let { s ->
                            s.split(", ").distinct().joinToString(", ")
                        },
                        Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
