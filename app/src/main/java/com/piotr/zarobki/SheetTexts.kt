package com.piotr.zarobki

/**
 * Teksty, które powstają po polsku i tak są zapisywane: nazwy miesięcy z arkusza i komunikaty błędów, także te ze
 * skryptu Google. Widżet trzyma je w swoim stanie, więc tłumaczymy je dopiero przy pokazywaniu. Dzięki temu stare
 * zapisy działają dalej, a wdrożonego skryptu nie trzeba zmieniać.
 */
object Problems {
    const val UNKNOWN = "Nieznany błąd połączenia"
    const val OUTDATED_SCRIPT = "Zaktualizuj wdrożenie Apps Script (brak obsługi wpisywania godzin)"
    const val NO_URL = "Brak skonfigurowanego adresu URL"
    const val NO_ANSWER = "Brak odpowiedzi serwera"
    const val OPEN_APP = "Otwórz aplikację i podaj adres URL"
    const val ENTER_URL = "Podaj adres Web App"
}

private val MONTHS = mapOf(
    "Styczeń" to "January", "Luty" to "February", "Marzec" to "March", "Kwiecień" to "April",
    "Maj" to "May", "Czerwiec" to "June", "Lipiec" to "July", "Sierpień" to "August",
    "Wrzesień" to "September", "Październik" to "October", "Listopad" to "November", "Grudzień" to "December",
)

internal val PROBLEMS_EN = mapOf(
    Problems.UNKNOWN to "Unknown connection error",
    Problems.OUTDATED_SCRIPT to "Update the Apps Script deployment (this one can't save hours)",
    Problems.NO_URL to "No web app URL has been set",
    Problems.NO_ANSWER to "No answer from the server",
    Problems.OPEN_APP to "Open the app and enter the URL",
    Problems.ENTER_URL to "Enter the web app URL",
    // Z appsscript/Code.gs, który pisze bez polskich liter.
    "Nieprawidlowy token" to "Wrong token",
    "Nie znaleziono zakladki Podsumowanie/Ustawienia" to "The Podsumowanie or Ustawienia tab is missing",
    "Nieprawidlowa liczba godzin" to "Wrong number of hours",
    "Nieprawidlowa data" to "Wrong date",
)

/** Błędy ze skryptu z nazwą zakładki albo rokiem na końcu. */
internal val PROBLEM_STARTS_EN = mapOf(
    "Brak zakladki " to "Missing tab: ",
    "Arkusz dotyczy roku " to "The sheet is for the year ",
)

/** Nazwa miesiąca z arkusza w języku aplikacji. Własna nazwa użytkownika zostaje bez zmian. */
fun monthName(month: String): String {
    if (AppLanguage.polish) return month
    return MONTHS.entries.find { it.key.equals(month.trim(), ignoreCase = true) }?.value ?: month
}

/** Code.gs pisze bez polskich liter, a wdrożony skrypt zostaje u użytkownika, więc litery dodajemy przy pokazywaniu. */
private val SCRIPT_LETTERS = mapOf(
    "Nieprawidlow" to "Nieprawidłow", "Brak zakladki" to "Brak zakładki", "Nie znaleziono zakladki" to "Nie znaleziono zakładki",
)

/** Zapisany komunikat w języku aplikacji. Nieznany, na przykład z Androida, zostaje bez zmian. */
fun problemText(message: String): String {
    if (AppLanguage.polish) {
        val (plain, polish) = SCRIPT_LETTERS.entries.find { message.startsWith(it.key) } ?: return message
        return polish + message.removePrefix(plain)
    }
    PROBLEMS_EN[message]?.let { return it }
    val (start, english) = PROBLEM_STARTS_EN.entries.find { message.startsWith(it.key) } ?: return message
    return english + message.removePrefix(start)
}
