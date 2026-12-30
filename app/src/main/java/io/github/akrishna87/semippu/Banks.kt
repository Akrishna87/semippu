package io.github.akrishna87.semippu

import org.json.JSONObject
import java.time.LocalDate
import java.util.Locale

/** Where the app downloads the latest bank rates: the same file it ships with, as it is on GitHub now. */
const val BANK_RATES_URL = "https://raw.githubusercontent.com/Akrishna87/semippu/main/app/src/main/assets/banks.json"

/** A rate from [min] to [max] % a year; either can be missing ("from 8%", "up to 7%"). */
data class RateRange(val min: Double?, val max: Double?) {
    fun text(): String = when {
        min != null && max != null && min != max -> "${pct(min)} – ${pct(max)}"
        min != null && max != null -> pct(min)
        min != null -> "from ${pct(min)}"
        max != null -> "up to ${pct(max)}"
        else -> ""
    }
}

private fun pct(x: Double) = String.format(Locale.ROOT, "%.2f%%", x)

data class Bank(val id: String, val name: String, val sector: String, val site: String, val rates: Map<String, RateRange>)

data class BankRates(val asOf: LocalDate, val sources: List<String>, val banks: List<Bank>)

/** The products a bank's page lists, in order, with what they're called. */
val depositProducts = listOf(
    "savings" to "Savings account",
    "fd" to "Fixed deposit",
    "fdSenior" to "Extra on FDs for senior citizens",
    "rd" to "Recurring deposit",
)
val loanProducts = listOf(
    "home" to "Home loan",
    "car" to "Car loan",
    "personal" to "Personal loan",
    "gold" to "Jewellery loan",
    "property" to "Loan against property",
)

/** Reads the rates file, rejecting one that's broken or has rates no bank would offer. */
fun parseBankRates(json: String): BankRates {
    val o = JSONObject(json)
    val banks = o.getJSONArray("banks").let { a ->
        (0 until a.length()).map { i ->
            val b = a.getJSONObject(i)
            val r = b.getJSONObject("rates")
            Bank(
                b.getString("id"), b.getString("name"), b.getString("sector"), b.getString("site"),
                r.keys().asSequence().associateWith { k ->
                    val x = r.getJSONObject(k)
                    RateRange(x.optDouble("min").takeUnless { it.isNaN() }, x.optDouble("max").takeUnless { it.isNaN() })
                        .also { require(listOfNotNull(it.min, it.max).all { v -> v in 0.0..30.0 }) { "${b.getString("id")} $k" } }
                },
            )
        }
    }
    // The list needs unique ids, and each site opens in the browser.
    require(banks.isNotEmpty() && banks.distinctBy { it.id }.size == banks.size)
    require(banks.all { it.site.startsWith("https://") })
    val sources = o.optJSONArray("sources")?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList()
    return BankRates(LocalDate.parse(o.getString("asOf")), sources, banks)
}

/** Quarters counted from year 0: Jan–Mar 2027 is one more than Oct–Dec 2026. */
fun quarterOf(d: LocalDate) = d.year * 4 + (d.monthValue - 1) / 3

/**
 * The rates are checked when a new quarter starts, or if never checked. The new quarter's file can come out days
 * later, so until the phone has it ([asOf] is from an older quarter) they're checked once a day.
 */
fun bankRefreshDue(lastChecked: LocalDate?, asOf: LocalDate, today: LocalDate = LocalDate.now()) =
    lastChecked == null || quarterOf(lastChecked) < quarterOf(today) ||
        (quarterOf(asOf) < quarterOf(today) && lastChecked.isBefore(today))
