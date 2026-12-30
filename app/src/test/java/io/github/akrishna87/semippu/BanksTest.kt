package io.github.akrishna87.semippu

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class BanksTest {
    // Unit tests run in the app module's folder.
    private val shipped = parseBankRates(File("src/main/assets/banks.json").readText())

    @Test
    fun theShippedRatesCoverEveryBankSensibly() {
        assertEquals(25, shipped.banks.size)
        assertEquals(shipped.banks.size, shipped.banks.map { it.id }.toSet().size)
        val known = (depositProducts + loanProducts).map { it.first }.toSet()
        for (b in shipped.banks) {
            assertTrue(b.id, b.sector == "Public" || b.sector == "Private")
            assertTrue(b.id, b.site.startsWith("https://"))
            assertTrue(b.id, b.rates.keys.all { it in known })
            for ((k, r) in b.rates) {
                if (r.min != null && r.max != null) assertTrue("${b.id} $k", r.min!! <= r.max!!)
                // Deposits pay less than 10% and loans cost more than 6%, at any Indian bank today.
                if (k in setOf("savings", "fd", "rd")) assertTrue("${b.id} $k", (r.max ?: r.min)!! < 10)
                if (loanProducts.any { it.first == k }) assertTrue("${b.id} $k", r.min!! > 6)
            }
        }
        // Every bank has at least its FD and home loan rates.
        assertTrue(shipped.banks.all { "fd" in it.rates && ("home" in it.rates || it.id in setOf("iob", "uco")) })
    }

    @Test
    fun ratesReadAsRangesFromOrUpTo() {
        assertEquals("6.50% – 6.80%", RateRange(6.5, 6.8).text())
        assertEquals("2.50%", RateRange(2.5, 2.5).text())
        assertEquals("from 8.00%", RateRange(8.0, null).text())
        assertEquals("up to 7.25%", RateRange(null, 7.25).text())
    }

    @Test
    fun ratesAreCheckedOnceAQuarter() {
        val dec = LocalDate.of(2026, 12, 19)
        assertTrue(bankRefreshDue(null, dec, dec))
        assertFalse(bankRefreshDue(LocalDate.of(2026, 10, 1), dec, dec))
        assertTrue(bankRefreshDue(LocalDate.of(2026, 9, 30), dec, dec))
        assertTrue(bankRefreshDue(dec, dec, LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun aLateFileIsCheckedForDailyUntilItComes() {
        val december = LocalDate.of(2026, 12, 19)
        val jan1 = LocalDate.of(2027, 1, 1)
        // Checked on 1 January, before the new rates were out: not again that day, but again the next.
        assertFalse(bankRefreshDue(jan1, december, jan1))
        assertTrue(bankRefreshDue(jan1, december, jan1.plusDays(1)))
        assertFalse(bankRefreshDue(jan1, LocalDate.of(2027, 1, 3), jan1.plusDays(5)))
    }

    private fun bank(id: String, site: String) = """{"id":"$id","name":"X","sector":"Public","site":"$site","rates":{}}"""

    @Test
    fun repeatedBanksAndOddLinksAreRejected() {
        fun parse(vararg banks: String) = runCatching { parseBankRates("""{"asOf":"2026-12-19","banks":[${banks.joinToString(",")}]}""") }
        assertTrue(parse(bank("x", "https://x"), bank("y", "https://y")).isSuccess)
        assertTrue(parse(bank("x", "https://x"), bank("x", "https://y")).isFailure)
        assertTrue(parse(bank("x", "http://x")).isFailure)
        assertTrue(parse(bank("x", "intent://x")).isFailure)
    }

    @Test(expected = IllegalArgumentException::class)
    fun aRateNoBankWouldOfferIsRejected() {
        parseBankRates("""{"asOf":"2026-12-19","banks":[{"id":"x","name":"X","sector":"Public","site":"https://x","rates":{"fd":{"max":75}}}]}""")
    }
}
