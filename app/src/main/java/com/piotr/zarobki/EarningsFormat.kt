package com.piotr.zarobki

import java.time.LocalDate
import java.util.Locale

private val PL = Locale.forLanguageTag("pl-PL")

/**
 * „Arkusz z 2026”, gdy arkusz jest z innego roku niż bieżący, inaczej null.
 *
 * Skrypt wybiera wiersz po samym miesiącu, a rok bierze z Ustawienia!B5, więc w styczniu 2027
 * odsyła styczeń 2026. Takich kwot nie pokazujemy jako bieżących. Brak roku (0) niczego nie dowodzi.
 */
fun otherYearLabel(sheetYear: Int, today: LocalDate = LocalDate.now()): String? =
    if (sheetYear > 0 && sheetYear != today.year) "Arkusz z $sheetYear" else null

/** Jedno zdanie o wyniku odświeżenia, do pokazania w aplikacji. */
fun describe(result: FetchResult, today: LocalDate = LocalDate.now()): String = when (result) {
    is FetchResult.Error -> "Błąd: ${result.message}"
    is FetchResult.Success -> with(result.data) {
        otherYearLabel(year, today)
            ?.let { "$it. Podłącz arkusz na ${today.year}, żeby zobaczyć bieżące kwoty." }
            ?: "$month $year: brutto ${amount(gross)} zł, netto ${amount(net)} zł"
    }
}

private fun amount(value: Double): String = String.format(PL, "%.2f", value)

/**
 * CSV dla polskiego Excela i Arkuszy Google: średnik rozdziela kolumny, bo przecinek jest w liczbach,
 * a znacznik BOM na początku pozwala Excelowi odczytać polskie litery.
 */
fun earningsCsv(data: AllMonthsData): String {
    val rows = data.months.map { listOf(it.month, amount(it.hours), amount(it.gross), amount(it.net)) }
    val total = listOf(
        "RAZEM",
        amount(data.months.sumOf { it.hours }),
        amount(data.months.sumOf { it.gross }),
        amount(data.months.sumOf { it.net }),
    )
    val header = listOf("Miesiąc", "Godziny", "Brutto (PLN)", "Netto (PLN)")
    return (listOf(header) + rows + listOf(total))
        .joinToString("\r\n", prefix = "\uFEFF", postfix = "\r\n") { row -> row.joinToString(";", transform = ::csvCell) }
}

private fun csvCell(text: String): String =
    if (text.any { it in ";\"\r\n" }) "\"" + text.replace("\"", "\"\"") + "\"" else text
