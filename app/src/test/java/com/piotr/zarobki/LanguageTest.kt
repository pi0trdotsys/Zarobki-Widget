package com.piotr.zarobki

import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.time.LocalDate

/** Aplikacja mówi po polsku i po angielsku, a zapisane polskie teksty zostają w pamięci bez zmian. */
class LanguageTest {

    @Before
    fun english() {
        AppLanguage.polish = false
    }

    @After
    fun backToPolish() {
        AppLanguage.polish = true
    }

    @Test
    fun `Polish phone gets Polish and every other one English unless the user chose`() {
        assertTrue(AppLanguage.isPolish(chosen = null, phone = "pl"))
        assertFalse(AppLanguage.isPolish(chosen = null, phone = "en"))
        assertFalse(AppLanguage.isPolish(chosen = null, phone = "de"))
        assertFalse(AppLanguage.isPolish(chosen = "en", phone = "pl"))
        assertTrue(AppLanguage.isPolish(chosen = "pl", phone = "en"))
    }

    @Test
    fun `the same saved month is shown in both languages`() {
        val saved = parseEarnings(JSONObject("""{"month":"Lipiec","year":2026,"hours":168,"gross":6384,"net":5012.83}"""))
        val july = LocalDate.of(2026, 7, 4)
        assertEquals("July 2026: gross 6384.00 zł, net 5012.83 zł", describe(FetchResult.Success(saved), july))
        assertEquals(
            "Sheet from 2026. Connect a sheet for 2027 to see current amounts.",
            describe(FetchResult.Success(saved), LocalDate.of(2027, 1, 4))
        )
        AppLanguage.polish = true
        assertEquals("Lipiec 2026: brutto 6384,00 zł, netto 5012,83 zł", describe(FetchResult.Success(saved), july))
    }

    @Test
    fun `every month of the script has an English name`() {
        val months = Regex("\"([^\"]+)\"").findAll(script.substringAfter("MONTHS_PL = [").substringBefore("]"))
            .map { it.groupValues[1] }.toList()
        assertEquals(12, months.size)
        assertEquals(
            listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
            months.map(::monthName)
        )
        assertEquals("July", monthName("lipiec"))
        assertEquals("Mój miesiąc", monthName("Mój miesiąc"))
    }

    @Test
    fun `every error of the script and of the app has an English text`() {
        val whole = Regex("error: \"([^\"]+)\" \\}").findAll(script).map { it.groupValues[1] }.toSet()
        val withEnding = Regex("error: \"([^\"]+)\" \\+").findAll(script).map { it.groupValues[1] }.toSet()
        val own = Regex("const val \\w+ = \"([^\"]+)\"").findAll(File("$SOURCES/SheetTexts.kt").readText())
            .map { it.groupValues[1] }.toSet()
        assertTrue("$whole $withEnding $own", whole.size >= 4 && withEnding.size == 2 && own.size >= 6)
        assertEquals(whole + own, PROBLEMS_EN.keys)
        assertEquals(withEnding, PROBLEM_STARTS_EN.keys)
        assertTrue((PROBLEMS_EN.values + PROBLEM_STARTS_EN.values).none { it.isBlank() })

        assertEquals("Error: Wrong token", describe(FetchResult.Error("Nieprawidlowy token")))
        assertEquals("The sheet is for the year 2026", problemText("Arkusz dotyczy roku 2026"))
        assertEquals("timeout", problemText("timeout"))
    }

    @Test
    fun `errors of the script get their Polish letters`() {
        AppLanguage.polish = true
        val shown = Regex("error: \"([^\"]+)\"").findAll(script).map { problemText(it.groupValues[1]) }.toSet()
        assertEquals(
            setOf(
                "Nieprawidłowy token", "Nie znaleziono zakładki Podsumowanie/Ustawienia", "Brak zakładki ",
                "Nieprawidłowa liczba godzin", "Nieprawidłowa data", "Arkusz dotyczy roku ",
            ),
            shown
        )
        assertEquals("timeout", problemText("timeout"))
    }

    @Test
    fun `English csv uses commas between columns and points in numbers`() {
        val csv = earningsCsv(AllMonthsData(2026, listOf(MonthData("Styczeń", 168.0, 12345.5, 8901.25), MonthData("A, b", 1.0, 2.0, 3.0))))
        assertEquals(
            listOf("Month,Hours,Gross (PLN),Net (PLN)", "January,168.00,12345.50,8901.25", "\"A, b\",1.00,2.00,3.00", "TOTAL,169.00,12347.50,8904.25"),
            csv.removePrefix("\uFEFF").trim().lines()
        )
    }

    /** `tr()` wymaga obu języków; ten test pilnuje, żeby nikt nie wpisał napisu z jej pominięciem. */
    @Test
    fun `texts stand only next to their translation`() {
        val names = setOf("Zarobki Widget", "NullPointer Studio")
        val missing = File(SOURCES).listFiles()!!.filter { it.extension == "kt" && it.name != "SheetTexts.kt" }.flatMap { file ->
            val code = withoutPairs(file.readText().replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "").replace(Regex("(?m)^\\s*//.*$|\\s// .*$"), ""))
            val polish = Regex("\"[^\"\\n]*[ąćęłńóśźżĄĆĘŁŃÓŚŹŻ][^\"\\n]*\"").findAll(code).map { it.value.trim('"') }
                .filter { text -> text.replace(Regex("\\$\\{[^}]*\\}"), "").replace("zł", "").any { it in "ąćęłńóśźżĄĆĘŁŃÓŚŹŻ" } }
            val shown = Regex("(?:Text|SectionHeader|makeText|drawText)\\(\\s*(?:context, )?\"([^\"\\n]*\\p{L}{2}[^\"\\n]*)\"").findAll(code).map { it.groupValues[1] }
                .filter { text -> Regex("\\p{L}{2}").containsMatchIn(text.replace(Regex("\\$\\{.*\\}|\\$\\w+"), "").replace("zł", "")) }
            (polish + shown).filter { it !in names }.map { "${file.name}: $it" }
        }
        assertEquals(emptyList<String>(), missing)
    }

    @Test
    fun `no translation is empty`() {
        val empty = File(SOURCES).listFiles()!!.filter { it.extension == "kt" && Regex("\\btr\\((\"\"|[^\\n]*, \"\"\\))").containsMatchIn(it.readText()) }
        assertEquals(emptyList<File>(), empty)
    }

    /** Kod bez wywołań `tr(…)` razem z ich zawartością. */
    private fun withoutPairs(code: String): String {
        val out = StringBuilder()
        var i = 0
        while (i < code.length) {
            if (!code.startsWith("tr(", i) || (i > 0 && code[i - 1].isLetterOrDigit())) {
                out.append(code[i++])
                continue
            }
            var depth = 0
            i += 2
            do {
                if (code[i] == '(') depth++
                if (code[i] == ')') depth--
                i++
            } while (depth > 0 && i < code.length)
        }
        return out.toString()
    }

    private val script = File("../appsscript/Code.gs").readText()

    private companion object {
        const val SOURCES = "src/main/java/com/piotr/zarobki"
    }
}
