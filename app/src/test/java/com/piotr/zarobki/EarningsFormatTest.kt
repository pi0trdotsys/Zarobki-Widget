package com.piotr.zarobki

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class EarningsFormatTest {

    private val newYear = LocalDate.of(2027, 1, 4)

    /** Odpowiedź obecnego skryptu w styczniu 2027, gdy arkusz jest nadal z 2026. */
    private val oldSheet = parseEarnings(
        JSONObject("""{"month":"Styczeń","year":2026,"hours":168,"gross":6384,"net":5012.83,"editUrl":"https://docs.google.com/x"}""")
    )

    @Test
    fun `old sheet is reported instead of last year's amounts`() {
        assertEquals("Arkusz z 2026", otherYearLabel(oldSheet.year, newYear))
        val text = describe(FetchResult.Success(oldSheet), newYear)
        assertTrue(text, text.startsWith("Arkusz z 2026"))
        assertFalse(text, "6384" in text || "5012" in text)
    }

    @Test
    fun `sheet for the current year shows amounts`() {
        val today = LocalDate.of(2026, 1, 4)
        assertNull(otherYearLabel(oldSheet.year, today))
        assertEquals("Styczeń 2026: brutto 6384,00 zł, netto 5012,83 zł", describe(FetchResult.Success(oldSheet), today))
    }

    @Test
    fun `sheet prepared for next year is reported too`() {
        assertEquals("Arkusz z 2027", otherYearLabel(2027, LocalDate.of(2026, 12, 24)))
    }

    @Test
    fun `missing year in the sheet is not treated as an old sheet`() {
        assertNull(otherYearLabel(parseEarnings(JSONObject("""{"month":"Styczeń","year":""}""")).year, newYear))
    }

    @Test
    fun `error is described`() {
        assertEquals("Błąd: Nieprawidłowy token", describe(FetchResult.Error("Nieprawidlowy token"), newYear))
    }

    @Test
    fun `csv keeps four columns with Polish decimals`() {
        // Regresja: przecinek rozdzielał kolumny i był w liczbach, więc arkusz kalkulacyjny widział 7 kolumn.
        val csv = earningsCsv(
            AllMonthsData(2026, listOf(MonthData("Styczeń", 168.0, 12345.5, 8901.25), MonthData("Luty", 7.5, 285.0, 223.79)))
        )
        val rows = csv.removePrefix("\uFEFF").trim().lines().map { it.split(";") }
        assertEquals(listOf("Miesiąc", "Godziny", "Brutto (PLN)", "Netto (PLN)"), rows[0])
        assertEquals(listOf("Styczeń", "168,00", "12345,50", "8901,25"), rows[1])
        assertEquals(listOf("Luty", "7,50", "285,00", "223,79"), rows[2])
        assertEquals(listOf("RAZEM", "175,50", "12630,50", "9125,04"), rows[3])
        assertEquals(4, rows.size)
    }

    @Test
    fun `csv opens with Polish letters and quotes odd month names`() {
        val csv = earningsCsv(AllMonthsData(2026, listOf(MonthData("Maj; \"nowa\" stawka", 1.0, 2.0, 3.0))))
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv, "\"Maj; \"\"nowa\"\" stawka\";1,00;2,00;3,00" in csv)
    }

    @Test
    fun `small widgets warn when the amounts are old`() {
        assertEquals("⚠ 14:05", staleHeader(hasData = true, error = Problems.NO_ANSWER, time = "14:05", short = true))
        assertEquals("⚠ DANE Z 24.12", staleHeader(hasData = true, error = Problems.NO_ANSWER, time = "24.12", short = false))
        assertNull("świeże kwoty", staleHeader(hasData = true, error = null, time = "14:05", short = true))
        assertNull("sam błąd ma osobny napis", staleHeader(hasData = false, error = Problems.NO_ANSWER, time = "", short = true))
    }

    @Test
    fun `an hour from another day is shown as a date`() {
        val zone = ZoneId.of("Europe/Warsaw")
        val saved = ZonedDateTime.of(2026, 12, 24, 14, 5, 0, 0, zone)
        fun label(now: ZonedDateTime) = syncLabel(saved.toInstant().toEpochMilli(), "14:05", now.toInstant().toEpochMilli(), zone)
        assertEquals("14:05", label(saved.plusHours(3)))
        assertEquals("24.12", label(saved.plusHours(12)))
        assertEquals("widżet sprzed aktualizacji", "14:05", syncLabel(null, "14:05", 0, zone))
    }

    private val withGoal = parseEarnings(
        JSONObject("""{"month":"Styczeń","year":2027,"hours":8,"gross":304,"net":238.71,"goal":5000,"forecast":4535.54}""")
    )

    /** Java wstawia między tysiące twardą spację, różną zależnie od wersji. */
    private fun String.plainSpaces() = replace(Regex("[\\u00A0\\u202F]"), " ")

    @Test
    fun `goal and forecast from the sheet are shown`() {
        assertEquals("4%", goalShare(withGoal.net, withGoal.goal))
        assertEquals("P 4 536 zł", goalLine(withGoal.goal, withGoal.forecast, short = true)?.plainSpaces())
        assertEquals("Prognoza 4 536 / 5 000 zł", goalLine(withGoal.goal, withGoal.forecast, short = false)?.plainSpaces())
        assertEquals(
            "Styczeń 2027: brutto 304,00 zł, netto 238,71 zł, prognoza 4535,54 zł, cel 5000,00 zł",
            describe(FetchResult.Success(withGoal), newYear)
        )
    }

    @Test
    fun `before the first entry only the goal is shown`() {
        assertEquals("Cel 5 000 zł", goalLine(5000.0, 0.0, short = true)?.plainSpaces())
        assertEquals("0%", goalShare(0.0, 5000.0))
    }

    @Test
    fun `script without a goal leaves the widget as it was`() {
        assertEquals(0.0, oldSheet.goal, 0.0)
        assertNull(goalShare(oldSheet.net, oldSheet.goal))
        assertNull(goalLine(oldSheet.goal, oldSheet.forecast, short = true))
    }

    @Test
    fun `hundred percent means the goal is reached`() {
        assertEquals("99%", goalShare(4999.99, 5000.0))
        assertEquals("100%", goalShare(5000.0, 5000.0))
        assertEquals("112%", goalShare(5600.0, 5000.0))
    }
}
