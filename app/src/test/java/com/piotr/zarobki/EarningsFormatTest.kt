package com.piotr.zarobki

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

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
}
