package io.github.akrishna87.semippu.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.akrishna87.semippu.Field
import io.github.akrishna87.semippu.GRAMS_PER_SOVEREIGN
import io.github.akrishna87.semippu.GST_ON_METAL
import io.github.akrishna87.semippu.Guide
import io.github.akrishna87.semippu.MetalRates
import io.github.akrishna87.semippu.guides
import io.github.akrishna87.semippu.inWords
import io.github.akrishna87.semippu.metalCost
import io.github.akrishna87.semippu.metals
import io.github.akrishna87.semippu.plain
import io.github.akrishna87.semippu.rupees
import io.github.akrishna87.semippu.uds
import java.util.Locale

const val METALS = "metals"
const val UDS = "uds"

private fun perGram(x: Double) = "${rupees(x)}/g"

/** A number with Indian digit grouping and no ₹. */
private fun grouped(x: Double) = rupees(x).removePrefix("₹")

@Composable
private fun Heading(text: String) {
    Text(
        text,
        Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
}

/** The Investments tab: metal rates and the gold guide, then buying property. */
@Composable
fun InvestList(padding: PaddingValues, rates: MetalRates, onOpen: (String) -> Unit) {
    val guide = guides.associateBy { it.id }
    LazyColumn(contentPadding = padding) {
        item { Heading("Gold, silver and platinum") }
        item {
            ListItem(
                headlineContent = { Text("Today's rates and calculator") },
                supportingContent = { Text("Per gram in ${rates.city}, and what a piece costs with making charges and GST") },
                trailingContent = { Text(perGram(rates.perGram.getValue("gold22")), style = MaterialTheme.typography.titleSmall) },
                modifier = Modifier.clickable { onOpen(METALS) },
            )
        }
        item { GuideItem(guide.getValue("goldGuide"), onOpen) }
        item { Heading("Property") }
        item { GuideItem(guide.getValue("landGuide"), onOpen) }
        item { GuideItem(guide.getValue("homeGuide"), onOpen) }
        item {
            ListItem(
                headlineContent = { Text("UDS calculator") },
                supportingContent = { Text("Your flat's undivided share of the land") },
                modifier = Modifier.clickable { onOpen(UDS) },
            )
        }
    }
}

@Composable
private fun GuideItem(g: Guide, onOpen: (String) -> Unit) {
    ListItem(
        headlineContent = { Text(g.name) },
        supportingContent = { Text(g.subtitle) },
        modifier = Modifier.clickable { onOpen(g.id) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Page(title: String, onBack: () -> Unit, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
private fun ResultCard(content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { content() }
    }
}

private val gramsField = Field("grams", "Weight (grams)", GRAMS_PER_SOVEREIGN, 0.001, 100000.0, hint = "1 sovereign (pavun) = 8 g")
private val rateField = Field("rate", "Rate (₹ per gram)", 0.0, 1.0, 1e6, hint = "Today's rate; change it to your jeweller's")
private val makingField = Field(
    "making", "Making charges / wastage (%)", 0.0, 0.0, 100.0,
    hint = "Coins about 2–8%, jewellery usually 8–25%",
)

/** Today's rates, and what a piece of the chosen metal costs. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MetalScreen(rates: MetalRates, status: String?, refreshing: Boolean, onRefresh: () -> Unit, onBack: () -> Unit) {
    var metalKey by rememberSaveable { mutableStateOf("gold22") }
    var grams by rememberSaveable { mutableStateOf(plain(GRAMS_PER_SOVEREIGN)) }
    var making by rememberSaveable { mutableStateOf("0") }
    // The rate starts at today's for the chosen metal, and again when either changes.
    var rate by rememberSaveable(metalKey, rates.fetched.toString()) { mutableStateOf(plain(rates.perGram.getValue(metalKey))) }
    val metal = metals.first { it.key == metalKey }

    val g = parse(grams); val r = parse(rate); val m = parse(making)
    val errors = listOf(gramsField.error(g), rateField.error(r), makingField.error(m))
    val cost = if (errors.all { it == null }) metalCost(g!!, r!!, m!!) else null

    Page("Metal rates", onBack) {
        item {
            ResultCard {
                Text("Today in ${rates.city}, per gram", style = MaterialTheme.typography.labelLarge)
                for (x in metals) {
                    val v = rates.perGram.getValue(x.key)
                    Line(x.name, perGram(v))
                    if (x.key == "gold22") {
                        Line("1 sovereign (8 g) of 22K", rupees(v * GRAMS_PER_SOVEREIGN))
                    }
                }
                Text(
                    "As of ${day(rates.asOf)}, from ${rates.source}. Before GST and making charges; shops' board " +
                        "rates differ a little.",
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onRefresh, enabled = !refreshing) { Text(if (refreshing) "Checking…" else "Refresh") }
                status?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
        item { Text("What it costs", style = MaterialTheme.typography.titleMedium) }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (x in metals) {
                    FilterChip(selected = x.key == metalKey, onClick = { metalKey = x.key }, label = { Text(x.name) })
                }
            }
        }
        item { NumberField(gramsField, grams, errors[0]) { grams = it } }
        item { NumberField(rateField, rate, errors[1]) { rate = it } }
        item { NumberField(makingField, making, errors[2]) { making = it } }
        if (cost != null) {
            item {
                ResultCard {
                    Text("${plain(g!!)} g of ${metal.name}", style = MaterialTheme.typography.labelLarge)
                    Text(rupees(cost.total), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    inWords(cost.total)?.let { Text(it) }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    Line("Metal value", rupees(cost.metal))
                    Line("Making charges", rupees(cost.making))
                    Line("GST (${plain(GST_ON_METAL)}%)", rupees(cost.gst))
                    if (metal.gold) Line("Sovereigns", String.format(Locale.ROOT, "%.2f", g / GRAMS_PER_SOVEREIGN))
                    Text(
                        "When you sell, you get about the metal value at that day's rate, less the shop's " +
                            "deductions: making charges and GST aren't paid back.",
                        Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

private val udsFields = listOf(
    Field("land", "Total land area (sq ft)", 4800.0, 100.0, 1e8, hint = "The whole plot the building stands on; 1 ground = 2,400 sq ft"),
    Field("flat", "Your flat's super built-up area (sq ft)", 1200.0, 50.0, 1e6),
    Field("total", "All flats' super built-up area (sq ft)", 14400.0, 50.0, 1e9, hint = "Every flat's added up; ask the builder"),
    Field("gv", "Guideline value (₹ per sq ft)", 0.0, 1.0, 1e7, hint = "Optional: from tnreginet.gov.in, to value your share", optional = true),
)

/** UDS = land × your super built-up area ÷ everyone's. */
@Composable
fun UdsScreen(onBack: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(udsFields.associate { it.key to if (it.optional) "" else plain(it.default) }) }
    val v = udsFields.associate { it.key to parse(text[it.key]) }
    val errors = udsFields.associate { it.key to it.errorIn(text[it.key]) }.toMutableMap()
    if (errors.values.all { it == null } && v["flat"]!! > v["total"]!!) errors["flat"] = "More than all the flats together"
    val share = if (errors.values.all { it == null }) uds(v["land"]!!, v["flat"]!!, v["total"]!!) else null

    Page("UDS calculator", onBack) {
        item { Text("Undivided share of land", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(udsFields, key = { it.key }) { f ->
            NumberField(f, text[f.key].orEmpty(), errors[f.key]) { s -> text = text + (f.key to s) }
        }
        if (share != null) {
            item {
                ResultCard {
                    Text("Your UDS", style = MaterialTheme.typography.labelLarge)
                    Text("${grouped(share)} sq ft", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    Line("Share of the land", String.format(Locale.ROOT, "%.2f%%", share / v["land"]!! * 100))
                    Line("In cents (435.6 sq ft)", String.format(Locale.ROOT, "%.2f", share / 435.6))
                    Line("UDS ÷ your flat's area", String.format(Locale.ROOT, "%.0f%%", share / v["flat"]!! * 100))
                    v["gv"]?.let { Line("Land value at guideline", rupees(share * it)) }
                }
            }
            item {
                Text(
                    "UDS = total land area × your flat's super built-up area ÷ all flats' super built-up area. " +
                        "This is the usual split; check the UDS written in your agreement and sale deed matches. " +
                        "The more flats on the same land, the smaller each share.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/** A guide: text, numbered steps, documents with where to get them, and points. */
@Composable
fun GuideScreen(g: Guide, onBack: () -> Unit) {
    Page(g.name, onBack) {
        item { Text(g.intro, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        for (s in g.sections) {
            item { Text(s.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }
            if (s.text.isNotEmpty()) item { Text(s.text, style = MaterialTheme.typography.bodyMedium) }
            if (s.steps.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        s.steps.forEachIndexed { i, step ->
                            Row {
                                Text("${i + 1}.", Modifier.padding(end = 8.dp), fontWeight = FontWeight.Bold)
                                Text(step, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            items(s.docs, key = { s.title + it.name }) { d ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(d.name, style = MaterialTheme.typography.titleSmall)
                        Text(d.what, style = MaterialTheme.typography.bodyMedium)
                        Text("Where: ${d.where}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(s.points, key = { s.title + it.first }) { (name, text) ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(name, style = MaterialTheme.typography.titleSmall)
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
