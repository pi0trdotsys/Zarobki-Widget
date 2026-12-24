package com.piotr.zarobki

import android.app.LocaleManager
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Język aplikacji i widżetu: taki jak w telefonie (polski przy polskim, w każdym innym przypadku angielski) albo
 * wybrany w aplikacji. Od Androida 13 wybór trzyma system, więc widać go też w ustawieniach telefonu; na starszych
 * zapisujemy go sami.
 */
object AppLanguage {
    private const val PREFS = "zarobki_language"
    private const val KEY = "language"

    /** Stan Compose: ekrany i widżet, które go czytają przez [tr], same zmieniają język. */
    var polish by mutableStateOf(true)
        internal set

    /** Język dat i liczb, zawsze ten sam co tekstów. */
    val locale: Locale get() = if (polish) Locale.forLanguageTag("pl-PL") else Locale.UK

    /** Wybrany język („pl”, „en”) albo null, gdy aplikacja idzie za telefonem. */
    fun chosen(context: Context): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val own = context.getSystemService(LocaleManager::class.java).applicationLocales
            if (own.isEmpty) null else own[0].language
        } else {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        }

    fun choose(context: Context, tag: String?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales =
                if (tag == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
        } else {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, tag).apply()
        }
        polish = isPolish(tag, phoneLanguage(context))
    }

    /** Wywoływane przy każdym wejściu do procesu: z ekranu, z widżetu i z pracy w tle. */
    fun refresh(context: Context) {
        polish = isPolish(chosen(context), phoneLanguage(context))
    }

    internal fun isPolish(chosen: String?, phone: String): Boolean = (chosen ?: phone) == "pl"

    /** Od Androida 13 pytamy system, bo zasoby procesu mogą jeszcze mówić językiem wybranym wcześniej. */
    private fun phoneLanguage(context: Context): String {
        val system = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).systemLocales
        } else {
            Resources.getSystem().configuration.locales
        }
        return if (system.isEmpty) Locale.getDefault().language else system[0].language
    }
}

/** Tekst dla użytkownika w obu językach. Bez jednego z nich kod się nie skompiluje. */
fun tr(pl: String, en: String): String = if (AppLanguage.polish) pl else en
