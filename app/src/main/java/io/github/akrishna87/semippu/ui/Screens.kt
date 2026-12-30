package io.github.akrishna87.semippu.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.akrishna87.semippu.BankStore
import io.github.akrishna87.semippu.Field
import io.github.akrishna87.semippu.MetalStore
import io.github.akrishna87.semippu.bankRefreshDue
import io.github.akrishna87.semippu.guides
import io.github.akrishna87.semippu.metalRefreshDue
import kotlinx.coroutines.launch
import io.github.akrishna87.semippu.Rates
import io.github.akrishna87.semippu.Result
import io.github.akrishna87.semippu.Scheme
import io.github.akrishna87.semippu.inWords
import io.github.akrishna87.semippu.loanTypes
import io.github.akrishna87.semippu.plain
import io.github.akrishna87.semippu.ratesOutOfDate
import io.github.akrishna87.semippu.rupees
import io.github.akrishna87.semippu.schemes
import io.github.akrishna87.semippu.term

@Composable
fun SemippuRoot(appearance: Appearance, onAppearance: (Appearance) -> Unit) {
    var tab by rememberSaveable { mutableStateOf(Tab.SAVINGS) }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }

    // Bank rates: the newest copy on the phone, downloaded again when a new quarter starts or when asked.
    val context = LocalContext.current
    val store = remember { BankStore(context.applicationContext) }
    var bankRates by remember { mutableStateOf(store.load()) }
    var refreshing by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    fun refresh(quiet: Boolean) {
        if (refreshing) return
        refreshing = true
        scope.launch {
            status = try {
                bankRates = store.refresh()
                "Up to date: rates as of ${day(bankRates.asOf)}"
            } catch (e: Exception) {
                if (quiet) null else "Couldn't download the latest rates. Check your internet and try again."
            }
            refreshing = false
        }
    }
    LaunchedEffect(Unit) { if (bankRefreshDue(store.lastChecked, bankRates.asOf)) refresh(quiet = true) }

    // Metal rates change every day: downloaded on open when the phone's copy is over 6 hours old, or when asked.
    val metalStore = remember { MetalStore(context.applicationContext) }
    var metalRates by remember { mutableStateOf(metalStore.load()) }
    var metalRefreshing by remember { mutableStateOf(false) }
    var metalStatus by remember { mutableStateOf<String?>(null) }
    fun refreshMetals(quiet: Boolean) {
        if (metalRefreshing) return
        metalRefreshing = true
        scope.launch {
            metalStatus = try {
                metalRates = metalStore.refresh()
                "Up to date: rates as of ${day(metalRates.asOf)}"
            } catch (e: Exception) {
                if (quiet) null else "Couldn't download today's rates. Check your internet and try again."
            }
            metalRefreshing = false
        }
    }
    LaunchedEffect(Unit) { if (metalRefreshDue(metalStore.lastChecked)) refreshMetals(quiet = true) }

    val scheme = schemes.firstOrNull { it.id == openId }
    val loanType = loanTypes.firstOrNull { it.id == openId }
    val bank = bankRates.banks.firstOrNull { BANK + it.id == openId }
    val guide = guides.firstOrNull { it.id == openId }
    BackHandler(enabled = openId != null) { openId = null }
    when {
        scheme != null -> CalculatorScreen(scheme) { openId = null }
        loanType != null -> LoanScreen(loanType) { openId = null }
        bank != null -> BankScreen(bank, bankRates) { openId = null }
        guide != null -> GuideScreen(guide) { openId = null }
        openId == METALS -> MetalScreen(metalRates, metalStatus, metalRefreshing, { refreshMetals(quiet = false) }) { openId = null }
        openId == UDS -> UdsScreen { openId = null }
        openId == APPEARANCE -> AppearanceScreen(appearance, onAppearance) { openId = null }
        else -> HomeScreen(
            tab, { tab = it }, { openId = it },
            invest = { padding -> InvestList(padding, metalRates) { openId = it } },
        ) { padding ->
            BankList(padding, bankRates, status, refreshing, { refresh(quiet = false) }) { openId = it }
        }
    }
}

enum class Tab { SAVINGS, LOANS, INVEST, BANKS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    tab: Tab,
    onTab: (Tab) -> Unit,
    onOpen: (String) -> Unit,
    invest: @Composable (PaddingValues) -> Unit,
    banks: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Selvam") },
                actions = {
                    IconButton(onClick = { onOpen(APPEARANCE) }) { Icon(Icons.Filled.Palette, "Appearance") }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == Tab.SAVINGS, onClick = { onTab(Tab.SAVINGS) },
                    icon = { Icon(Icons.Filled.Savings, null) }, label = { Text("Savings") },
                )
                NavigationBarItem(
                    selected = tab == Tab.LOANS, onClick = { onTab(Tab.LOANS) },
                    icon = { Icon(Icons.Filled.AccountBalance, null) }, label = { Text("Loans") },
                )
                NavigationBarItem(
                    selected = tab == Tab.INVEST, onClick = { onTab(Tab.INVEST) },
                    icon = { Icon(Icons.AutoMirrored.Filled.TrendingUp, null) }, label = { Text("Investments") },
                )
                NavigationBarItem(
                    selected = tab == Tab.BANKS, onClick = { onTab(Tab.BANKS) },
                    icon = { Icon(Icons.Filled.Percent, null) }, label = { Text("Banks") },
                )
            }
        },
    ) { padding ->
        when (tab) {
            Tab.SAVINGS -> SavingsList(padding, onOpen)
            Tab.LOANS -> LoanList(padding, onOpen)
            Tab.INVEST -> invest(padding)
            Tab.BANKS -> banks(padding)
        }
    }
}

@Composable
private fun LoanList(padding: PaddingValues, onOpen: (String) -> Unit) {
    LazyColumn(contentPadding = padding) {
        item {
            Text(
                "EMI, part payments and what they save. Banks set their own rates, so enter yours.",
                Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(loanTypes, key = { it.id }) { t ->
            ListItem(
                headlineContent = { Text(t.name) },
                supportingContent = { Text("For example ${inWords(t.amount)} for ${term(t.years * 12)}") },
                trailingContent = { Text("${plain(t.rate)}%", style = MaterialTheme.typography.titleMedium) },
                modifier = Modifier.clickable { onOpen(t.id) },
            )
        }
    }
}

@Composable
private fun SavingsList(padding: PaddingValues, onOpen: (String) -> Unit) {
    LazyColumn(contentPadding = padding) {
        item {
            Text(
                "Government rates for ${Rates.QUARTER}",
                Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (ratesOutOfDate()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text(
                        "A new quarter has started, so the government may have changed these rates. Download the " +
                            "latest Selvam for the new ones, or type the rate in.",
                        Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        for ((group, list) in schemes.groupBy { it.group }) {
            item {
                Text(
                    group,
                    Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            items(list, key = { it.id }) { s ->
                ListItem(
                    headlineContent = { Text(s.name) },
                    supportingContent = { Text(s.fullName) },
                    trailingContent = {
                        val rate = s.fields.first { it.key == "rate" }.default
                        Text("${plain(rate)}%", style = MaterialTheme.typography.titleMedium)
                    },
                    modifier = Modifier.clickable { onOpen(s.id) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorScreen(scheme: Scheme, onBack: () -> Unit) {
    var text by rememberSaveable(scheme.id) {
        mutableStateOf(scheme.fields.associate { it.key to if (it.optional) "" else plain(it.default) })
    }
    val values = scheme.fields.associate { it.key to parse(text[it.key]) }
    val errors = scheme.fields.associate { it.key to it.errorIn(text[it.key]) }.toMutableMap()
    val typed = values.filterValues { it != null }.mapValues { it.value!! }
    if (errors.values.all { it == null }) scheme.check(typed)?.let { (key, message) -> errors[key] = message }
    val result = if (errors.values.all { it == null }) scheme.calc(typed) else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(scheme.name) },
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Text(scheme.fullName, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(scheme.fields, key = { it.key }) { f ->
                NumberField(f, text[f.key].orEmpty(), errors[f.key]) { v -> text = text + (f.key to v) }
            }
            if (result != null) {
                item { Summary(result) }
                item { Text(scheme.notes, style = MaterialTheme.typography.bodyMedium) }
                item { Table(result) }
            }
        }
    }
}

/** What the user typed, as a number; commas are allowed. "NaN" and "Infinity" parse as doubles but aren't amounts. */
fun parse(s: String?): Double? = s?.replace(",", "")?.trim()?.toDoubleOrNull()?.takeIf { it.isFinite() }

/** What's wrong with the text in this field; an optional one can be blank, but not something that isn't a number. */
fun Field.errorIn(text: String?): String? {
    val value = parse(text)
    return if (value == null && !text.isNullOrBlank()) "Enter a number" else error(value)
}

@Composable
fun NumberField(f: Field, value: String, error: String?, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(f.label) },
        supportingText = { Text(error ?: f.hint) },
        isError = error != null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun Summary(r: Result) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (r.payout != null) {
                Text("You receive", style = MaterialTheme.typography.labelLarge)
                Text("${rupees(r.payout)} ${r.payoutEvery}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("and your ${rupees(r.maturity)} back after ${term(r.months)}")
            } else {
                Text("${r.title} after ${term(r.months)}", style = MaterialTheme.typography.labelLarge)
                Text(rupees(r.maturity), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                inWords(r.maturity)?.let { Text(it) }
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            if (r.start > 0) Line("Balance today", rupees(r.start))
            if (r.parts.isNotEmpty()) r.parts.forEach { (label, amount) -> Line(label, rupees(amount)) }
            else Line(if (r.start > 0) "You add from now" else "You invest", rupees(r.invested))
            Line(
                when {
                    r.payout != null -> "Total interest paid to you"
                    r.start > 0 -> "Interest from now"
                    else -> "Interest earned"
                },
                rupees(r.interest),
            )
            if (r.after.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                r.after.forEach { (label, amount) -> Line(label, rupees(amount)) }
            }
            r.note?.let {
                Text(it, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun Line(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun Table(r: Result) {
    Column {
        Text("Year by year", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
        // SCSS and MIS pay their interest out, so there's no growing balance to open each year with.
        if (r.payout != null) {
            TableRow("", "Deposited", "Paid out", "Balance", weight = FontWeight.Medium)
            HorizontalDivider()
            for (row in r.rows) TableRow(row.label, rupees(row.deposited), rupees(row.interest), rupees(row.balance))
        } else {
            TableRow("", "Deposited", "Opening balance", "Interest", "Balance", weight = FontWeight.Medium)
            HorizontalDivider()
            for (row in r.rows) {
                TableRow(row.label, rupees(row.deposited), rupees(row.opening), rupees(row.interest), rupees(row.balance))
            }
        }
    }
}

/** The label, then the amounts; the last one (the balance) gets the most room. */
@Composable
fun TableRow(vararg cells: String, weight: FontWeight = FontWeight.Normal) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        cells.forEachIndexed { i, s ->
            when (i) {
                0 -> Cell(s, 0.9f, weight, TextAlign.Start)
                cells.lastIndex -> Cell(s, 1.3f, weight)
                else -> Cell(s, 1.1f, weight)
            }
        }
    }
}

@Composable
private fun RowScope.Cell(s: String, w: Float, weight: FontWeight, align: TextAlign = TextAlign.End) {
    val style = MaterialTheme.typography.bodySmall.copy(fontWeight = weight, textAlign = align)
    if (weight == FontWeight.Normal) {
        // An amount stays on one line, shrinking a little when a crore figure is too wide for its column.
        BasicText(
            s, Modifier.weight(w), style = style.copy(color = LocalContentColor.current), maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = style.fontSize),
        )
    } else {
        Text(s, Modifier.weight(w), style = style)   // headings may wrap, as "Opening balance" does
    }
}
