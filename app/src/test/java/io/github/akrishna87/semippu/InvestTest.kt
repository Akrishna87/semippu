package io.github.akrishna87.semippu

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Instant

class InvestTest {
    @Test
    fun shippedMetalRatesAreValid() {
        val r = parseMetalRates(File("src/main/assets/metals.json").readText())
        assertEquals(metals.map { it.key }.toSet(), r.perGram.keys)
        assertEquals("Chennai", r.city)
    }

    @Test(expected = IllegalArgumentException::class)
    fun ratesWith22KAbove24KAreRejected() {
        parseMetalRates(
            """{"asOf":"2026-12-19","fetched":"2026-12-19T07:00:00Z","city":"Chennai","source":"x",
              "perGram":{"gold24":12000,"gold22":12500,"gold18":9000,"silver":165,"platinum":3900}}""",
        )
    }

    @Test
    fun jewelleryCostAddsMakingThenGstOnBoth() {
        // A sovereign of 22K at ₹11,685 a gram with 12% wastage: 93,480 + 11,217.60 = 1,04,697.60, plus 3% GST.
        val c = metalCost(8.0, 11685.0, 12.0)
        assertEquals(93480.0, c.metal, 1e-6)
        assertEquals(11217.6, c.making, 1e-6)
        assertEquals(3140.928, c.gst, 1e-6)
        assertEquals(107838.528, c.total, 1e-6)
    }

    @Test
    fun metalRatesAreCheckedAfterSixHours() {
        val t = Instant.parse("2026-12-19T07:00:00Z")
        assertTrue(metalRefreshDue(null, t))
        assertFalse(metalRefreshDue(t, t.plusSeconds(5 * 3600)))
        assertTrue(metalRefreshDue(t, t.plusSeconds(7 * 3600)))
    }

    @Test
    fun udsIsTheFlatsShareOfTheLand() {
        // 2 grounds (4,800 sq ft) shared by flats totalling 14,400 sq ft: a 1,200 sq ft flat gets 400 sq ft.
        assertEquals(400.0, uds(4800.0, 1200.0, 14400.0), 1e-9)
    }

    @Test
    fun guidesExplainEveryDocument() {
        for (g in guides) {
            assertTrue(g.id, g.sections.isNotEmpty())
            for (d in g.sections.flatMap { it.docs }) assertTrue(d.name, d.what.isNotBlank() && d.where.isNotBlank())
        }
        assertEquals(guides.size, guides.map { it.id }.toSet().size)
    }
}
