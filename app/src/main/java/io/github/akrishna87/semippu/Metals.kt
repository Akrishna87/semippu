package io.github.akrishna87.semippu

import org.json.JSONObject
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/** Where the app downloads today's metal rates: the "Metal rates" workflow uploads them there twice a day. */
const val METAL_RATES_URL = "https://github.com/Akrishna87/semippu/releases/download/metal-rates/metals.json"

/** A metal the calculator prices, and what its per-gram rate is called in metals.json. */
data class Metal(val key: String, val name: String, val gold: Boolean)

val metals = listOf(
    Metal("gold24", "Gold 24K", true),
    Metal("gold22", "Gold 22K", true),
    Metal("gold18", "Gold 18K", true),
    Metal("silver", "Silver", false),
    Metal("platinum", "Platinum", false),
)

const val GRAMS_PER_SOVEREIGN = 8.0
const val GST_ON_METAL = 3.0

data class MetalRates(val asOf: LocalDate, val fetched: Instant, val city: String, val source: String, val perGram: Map<String, Double>)

/** Reads the rates file, rejecting one that's broken or has rates that can't be right. */
fun parseMetalRates(json: String): MetalRates {
    val o = JSONObject(json)
    val p = o.getJSONObject("perGram")
    val perGram = metals.associate { it.key to p.getDouble(it.key) }
    val (g24, g22, g18) = listOf("gold24", "gold22", "gold18").map { perGram.getValue(it) }
    require(g24 in 1000.0..100000.0 && g18 < g22 && g22 < g24) { "gold $perGram" }
    require(perGram.getValue("silver") in 10.0..5000.0 && perGram.getValue("platinum") in 500.0..50000.0) { "$perGram" }
    return MetalRates(
        LocalDate.parse(o.getString("asOf")), Instant.parse(o.getString("fetched")),
        o.getString("city"), o.getString("source"), perGram,
    )
}

/** Rates change during the day, so the app checks again when its copy is over 6 hours old. */
fun metalRefreshDue(lastChecked: Instant?, now: Instant = Instant.now()) =
    lastChecked == null || Duration.between(lastChecked, now) > Duration.ofHours(6)

data class MetalCost(val metal: Double, val making: Double, val gst: Double) {
    val total get() = metal + making + gst
}

/** What a piece costs: the metal, making charges (wastage) as a % of it, and 3% GST on both. */
fun metalCost(grams: Double, ratePerGram: Double, makingPct: Double): MetalCost {
    val metal = grams * ratePerGram
    val making = metal * makingPct / 100
    return MetalCost(metal, making, (metal + making) * GST_ON_METAL / 100)
}
