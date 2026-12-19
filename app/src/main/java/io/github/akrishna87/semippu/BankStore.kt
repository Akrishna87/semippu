package io.github.akrishna87.semippu

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.LocalDate

/**
 * The bank rates: the copy shipped in the app, or a newer one downloaded from GitHub. Downloading this and the
 * metal rates is the only thing Selvam uses the internet for; nothing the user types is sent.
 */
class BankStore(private val context: Context) {
    private val file = File(context.filesDir, "banks.json")
    private val prefs = context.getSharedPreferences("banks", Context.MODE_PRIVATE)

    /** The newer of the shipped and the downloaded rates. */
    fun load(): BankRates {
        val bundled = parseBankRates(context.assets.open("banks.json").bufferedReader().use { it.readText() })
        val downloaded = runCatching { parseBankRates(file.readText()) }.getOrNull()
        return if (downloaded != null && downloaded.asOf.isAfter(bundled.asOf)) downloaded else bundled
    }

    val lastChecked: LocalDate? get() = prefs.getString("lastChecked", null)?.let(LocalDate::parse)

    /** Downloads the latest rates; throws if they can't be fetched or don't make sense. */
    suspend fun refresh(): BankRates = withContext(Dispatchers.IO) {
        val text = download(BANK_RATES_URL)
        parseBankRates(text)
        file.writeText(text)
        prefs.edit().putString("lastChecked", LocalDate.now().toString()).apply()
        load()
    }
}

/** The file at [url] as text; throws if it can't be fetched. Call off the main thread. */
fun download(url: String): String {
    val c = URL(url).openConnection() as HttpURLConnection
    c.connectTimeout = 15000
    c.readTimeout = 15000
    return try {
        check(c.responseCode == 200) { "HTTP ${c.responseCode}" }
        c.inputStream.bufferedReader().use { it.readText() }
    } finally {
        c.disconnect()
    }
}

/** Today's metal rates: the copy shipped in the app, or a newer one downloaded from GitHub. */
class MetalStore(private val context: Context) {
    private val file = File(context.filesDir, "metals.json")

    fun load(): MetalRates {
        val bundled = parseMetalRates(context.assets.open("metals.json").bufferedReader().use { it.readText() })
        val downloaded = runCatching { parseMetalRates(file.readText()) }.getOrNull()
        return if (downloaded != null && downloaded.fetched.isAfter(bundled.fetched)) downloaded else bundled
    }

    /** When the phone last downloaded the rates, so it doesn't fetch them on every open. */
    val lastChecked: Instant? get() = if (file.exists()) Instant.ofEpochMilli(file.lastModified()) else null

    suspend fun refresh(): MetalRates = withContext(Dispatchers.IO) {
        val text = download(METAL_RATES_URL)
        parseMetalRates(text)
        file.writeText(text)
        load()
    }
}
