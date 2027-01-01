package com.piotr.zarobki

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.floor

/**
 * „Arkusz z 2026”, gdy arkusz jest z innego roku niż bieżący, inaczej null.
 *
 * Skrypt wybiera wiersz po samym miesiącu, a rok bierze z Ustawienia!B5, więc w styczniu 2027
 * odsyła styczeń 2026. Takich kwot nie pokazujemy jako bieżących. Brak roku (0) niczego nie dowodzi.
 */
fun otherYearLabel(sheetYear: Int, today: LocalDate = LocalDate.now()): String? =
    if (sheetYear > 0 && sheetYear != today.year) sheetFrom(sheetYear) else null

internal fun sheetFrom(year: Int): String = tr("Arkusz z $year", "Sheet from $year")

/**
 * Kiedy pobrano kwoty: „14:05” dzisiaj, „24.12” wcześniej, bo sama godzina wyglądałaby na dzisiejszą.
 * Widżet sprzed aktualizacji ma zapisaną tylko godzinę [saved].
 */
internal fun syncLabel(at: Long?, saved: String, now: Long, zone: ZoneId = ZoneId.systemDefault()): String {
    if (at == null) return saved
    val time = Instant.ofEpochMilli(at).atZone(zone)
    val today = time.toLocalDate() == Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    return DateTimeFormatter.ofPattern(if (today) "HH:mm" else tr("d.MM", "d MMM"), AppLanguage.locale).format(time)
}

/** Ostrzeżenie zamiast nazwy miesiąca, gdy odświeżenie się nie udało i widżet pokazuje kwoty z [time]; null = kwoty są aktualne. */
internal fun staleHeader(hasData: Boolean, error: String?, time: String, short: Boolean): String? = when {
    !hasData || error.isNullOrBlank() -> null
    short -> "⚠ $time".trim()
    else -> tr("⚠ DANE Z $time", "⚠ DATA FROM $time").trim()
}

/** „48%” celu netto albo null, gdy arkusz nie ma celu. W dół, żeby 100% znaczyło cel osiągnięty. */
internal fun goalShare(net: Double, goal: Double): String? =
    if (goal > 0) "${floor(net / goal * 100 + 1e-9).toInt()}%" else null

/**
 * Linia o celu na widżecie: prognoza, a przed pierwszym wpisem w miesiącu sam cel. Null, gdy arkusz nie ma celu.
 * [short] jest dla widżetu 2×1, gdzie kwoty mają jednoliterowe skróty.
 */
internal fun goalLine(goal: Double, forecast: Double, short: Boolean): String? {
    val nf = NumberFormat.getIntegerInstance(AppLanguage.locale)
    return when {
        goal <= 0 -> null
        forecast <= 0 -> tr("Cel", "Goal") + " ${nf.format(goal)} zł"
        short -> tr("P", "F") + " ${nf.format(forecast)} zł"
        else -> tr("Prognoza", "Forecast") + " ${nf.format(forecast)} / ${nf.format(goal)} zł"
    }
}

/** Jedno zdanie o wyniku odświeżenia, do pokazania w aplikacji. */
fun describe(result: FetchResult, today: LocalDate = LocalDate.now()): String = when (result) {
    is FetchResult.Error -> tr("Błąd: ", "Error: ") + problemText(result.message)
    is FetchResult.Success -> with(result.data) {
        otherYearLabel(year, today)
            ?.let { "$it. " + tr(
                "Podłącz arkusz na ${today.year}, żeby zobaczyć bieżące kwoty.",
                "Connect a sheet for ${today.year} to see current amounts."
            ) }
            ?: "${monthName(month)} $year: " + tr("brutto", "gross") + " ${amount(gross)} zł, " + tr("netto", "net") + " ${amount(net)} zł" +
                (if (forecast > 0) ", " + tr("prognoza", "forecast") + " ${amount(forecast)} zł" else "") +
                (if (goal > 0) ", " + tr("cel", "goal") + " ${amount(goal)} zł" else "")
    }
}

private fun amount(value: Double): String = String.format(AppLanguage.locale, "%.2f", value)

/**
 * CSV dla polskiego Excela i Arkuszy Google: średnik rozdziela kolumny, bo przecinek jest w liczbach,
 * a znacznik BOM na początku pozwala Excelowi odczytać polskie litery. Po angielsku kolumny dzieli przecinek, a liczby kropka.
 */
fun earningsCsv(data: AllMonthsData): String {
    val separator = tr(";", ",")
    val rows = data.months.map { listOf(monthName(it.month), amount(it.hours), amount(it.gross), amount(it.net)) }
    val total = listOf(
        tr("RAZEM", "TOTAL"),
        amount(data.months.sumOf { it.hours }),
        amount(data.months.sumOf { it.gross }),
        amount(data.months.sumOf { it.net }),
    )
    val header = listOf(
        tr("Miesiąc", "Month"), tr("Godziny", "Hours"), tr("Brutto (PLN)", "Gross (PLN)"), tr("Netto (PLN)", "Net (PLN)")
    )
    return (listOf(header) + rows + listOf(total))
        .joinToString("\r\n", prefix = "\uFEFF", postfix = "\r\n") { row -> row.joinToString(separator) { csvCell(it, separator) } }
}

private fun csvCell(text: String, separator: String): String =
    if (text.any { it in "$separator\"\r\n" }) "\"" + text.replace("\"", "\"\"") + "\"" else text
