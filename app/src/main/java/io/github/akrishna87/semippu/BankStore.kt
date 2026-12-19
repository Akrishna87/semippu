package io.github.akrishna87.semippu

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

/**
 * The bank rates: the copy shipped in the app, or a newer one downloaded from GitHub. Downloading the file is the
 * only thing Selvam uses the internet for; nothing the user types is sent.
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
        val c = URL(BANK_RATES_URL).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 15000
        val text = try {
            check(c.responseCode == 200) { "HTTP ${c.responseCode}" }
            c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
        parseBankRates(text)
        file.writeText(text)
        prefs.edit().putString("lastChecked", LocalDate.now().toString()).apply()
        load()
    }
}
