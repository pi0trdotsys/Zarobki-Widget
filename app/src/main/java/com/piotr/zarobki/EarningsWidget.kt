package com.piotr.zarobki

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ColumnScope
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.text.NumberFormat

object WidgetKeys {
    val STATUS = stringPreferencesKey("status")
    val MONTH = stringPreferencesKey("month")
    val YEAR = intPreferencesKey("year")
    val GROSS = doublePreferencesKey("gross")
    val NET = doublePreferencesKey("net")
    val GOAL = doublePreferencesKey("goal")
    val FORECAST = doublePreferencesKey("forecast")
    val LAST_SYNC = stringPreferencesKey("last_sync")
    /** Chwila ostatniego udanego pobrania; samo „14:05” z [LAST_SYNC] nie mówi, że to wczoraj. */
    val LAST_SYNC_AT = longPreferencesKey("last_sync_at")
    val ERROR_MSG = stringPreferencesKey("error_msg")
    val THEME = stringPreferencesKey("theme")
    val EDIT_URL = stringPreferencesKey("edit_url")
    val REFRESHING = booleanPreferencesKey("refreshing")
}

/** Wartości [WidgetKeys.STATUS], przy których widżet ma już dane z arkusza. */
object WidgetStatus {
    const val OK = "ok"
    /** Arkusz jest z innego roku: zamiast kwot piszemy „Arkusz z 2026”. */
    const val OTHER_YEAR = "other_year"
}

class EarningsWidget : GlanceAppWidget() {

    companion object {
        private val SMALL = DpSize(110.dp, 40.dp)
        private val SMALL_TALL = DpSize(110.dp, 64.dp)
        // Szerokości, od których obie kwoty mieszczą się obok przycisku +. Pole 2×1 ma na wielu telefonach ok. 180 dp.
        private val MEDIUM = DpSize(220.dp, 40.dp)
        private val MEDIUM_TALL = DpSize(220.dp, 64.dp)
        private val LARGE = DpSize(210.dp, 110.dp)
    }

    override val sizeMode = SizeMode.Responsive(setOf(SMALL, SMALL_TALL, MEDIUM, MEDIUM_TALL, LARGE))
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        AppLanguage.refresh(context)
        provideContent {
            val prefs = currentState<Preferences>()
            val themeName = ThemeName.fromString(prefs[WidgetKeys.THEME] ?: "TECH_DARK")

            if (themeName == ThemeName.MATERIAL_YOU) {
                GlanceTheme {
                    Content(
                        prefs,
                        WidgetColors(
                            background = GlanceTheme.colors.widgetBackground,
                            textPrimary = GlanceTheme.colors.onSurface,
                            textMuted = GlanceTheme.colors.onSurfaceVariant,
                            accentPrimary = GlanceTheme.colors.primary,
                            accentWarn = GlanceTheme.colors.tertiary,
                        )
                    )
                }
            } else {
                Content(prefs, WidgetThemes.get(themeName))
            }
        }
    }

    @Composable
    private fun Content(prefs: Preferences, c: WidgetColors) {
        val size = LocalSize.current
        when {
            size.width < LARGE.width -> CompactContent(prefs, c)
            size.height < 90.dp -> MediumContent(prefs, c)
            else -> FullContent(prefs, c)
        }
    }

    @Composable
    private fun Shell(
        c: WidgetColors,
        hPad: Dp,
        vPad: Dp,
        buttonWidth: Dp,
        plusSize: TextUnit,
        content: @Composable ColumnScope.() -> Unit
    ) {
        Row(
            modifier = GlanceModifier.fillMaxSize()
                .cornerRadius(16.dp).background(c.background)
                .padding(horizontal = hPad, vertical = vPad),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = GlanceModifier.defaultWeight().fillMaxHeight()
                    .clickable(actionRunCallback<RefreshAction>()),
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
            Spacer(GlanceModifier.width(4.dp))
            Box(
                modifier = GlanceModifier.width(buttonWidth).fillMaxHeight()
                    .cornerRadius(12.dp).background(c.accentPrimary)
                    .clickable(actionStartActivity<QuickEntryActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Text("+", style = TextStyle(color = c.background, fontSize = plusSize, fontWeight = FontWeight.Bold))
            }
        }
    }

    private fun warning(prefs: Preferences, short: Boolean): String? =
        staleHeader(prefs.hasSheetData(), prefs[WidgetKeys.ERROR_MSG], syncTime(prefs), short)

    private fun syncTime(prefs: Preferences): String =
        syncLabel(prefs[WidgetKeys.LAST_SYNC_AT], prefs[WidgetKeys.LAST_SYNC] ?: "", System.currentTimeMillis())

    private fun header(prefs: Preferences, short: Boolean): String {
        val month = prefs[WidgetKeys.MONTH] ?: ""
        val year = prefs[WidgetKeys.YEAR] ?: 0
        val base = when {
            month.isBlank() || prefs[WidgetKeys.STATUS] == WidgetStatus.OTHER_YEAR -> tr("ZAROBKI", "EARNINGS")
            short -> monthName(month).take(3).uppercase(AppLanguage.locale)
            else -> "${monthName(month)} $year".uppercase(AppLanguage.locale)
        }
        val share = if (prefs[WidgetKeys.STATUS] == WidgetStatus.OK) goalShare(prefs[WidgetKeys.NET] ?: 0.0, prefs[WidgetKeys.GOAL] ?: 0.0) else null
        val text = if (share == null) base else "$base · $share"
        return if (prefs[WidgetKeys.REFRESHING] == true) "$text ↻" else text
    }

    private fun goalLine(prefs: Preferences, short: Boolean): String? =
        if (prefs[WidgetKeys.STATUS] == WidgetStatus.OK) goalLine(prefs[WidgetKeys.GOAL] ?: 0.0, prefs[WidgetKeys.FORECAST] ?: 0.0, short) else null

    @Composable
    private fun CompactContent(prefs: Preferences, c: WidgetColors) {
        val status = prefs[WidgetKeys.STATUS] ?: "loading"
        val nf = NumberFormat.getIntegerInstance(AppLanguage.locale)
        val roomy = LocalSize.current.height >= 64.dp
        // Trzecia linia mieści się w 64 dp tylko z mniejszym pismem. W najniższym widżecie zostaje sam procent w nagłówku.
        val goal = if (roomy) goalLine(prefs, short = true) else null
        val labelSize = if (goal != null) 9.sp else if (roomy) 11.sp else 9.sp
        val valueSize = if (goal != null) 11.sp else if (roomy) 15.sp else 10.sp
        val suffix = if (roomy) " zł" else ""

        Shell(c, hPad = if (roomy) 10.dp else 6.dp, vPad = if (goal != null) 1.dp else 3.dp,
            buttonWidth = if (roomy) 30.dp else 24.dp, plusSize = if (roomy) 20.sp else 16.sp) {
            val stale = warning(prefs, short = true)
            Text(stale ?: header(prefs, short = true), maxLines = 1,
                style = TextStyle(color = if (stale == null) c.accentPrimary else c.accentWarn, fontSize = labelSize, fontWeight = FontWeight.Bold))
            if (roomy && goal == null) Spacer(GlanceModifier.height(2.dp))
            when (status) {
                "error" -> Text(tr("Błąd", "Error"), style = TextStyle(color = c.accentWarn, fontSize = valueSize))
                "loading" -> Text("...", style = TextStyle(color = c.textMuted, fontSize = valueSize))
                WidgetStatus.OTHER_YEAR -> Text(sheetFrom(prefs[WidgetKeys.YEAR] ?: 0), maxLines = 2,
                    style = TextStyle(color = c.accentWarn, fontSize = if (roomy) 13.sp else 10.sp, fontWeight = FontWeight.Bold))
                else -> {
                    Text(tr("B", "G") + " ${nf.format(prefs[WidgetKeys.GROSS] ?: 0.0)}$suffix", maxLines = 1,
                        style = TextStyle(color = c.textPrimary, fontSize = valueSize, fontWeight = FontWeight.Bold))
                    Text("N ${nf.format(prefs[WidgetKeys.NET] ?: 0.0)}$suffix", maxLines = 1,
                        style = TextStyle(color = c.accentPrimary, fontSize = valueSize, fontWeight = FontWeight.Bold))
                    if (goal != null) Text(goal, maxLines = 1,
                        style = TextStyle(color = c.textMuted, fontSize = valueSize, fontWeight = FontWeight.Bold))
                }
            }
        }
    }

    @Composable
    private fun MediumContent(prefs: Preferences, c: WidgetColors) {
        val status = prefs[WidgetKeys.STATUS] ?: "loading"
        val nf = NumberFormat.getIntegerInstance(AppLanguage.locale)

        val goal = if (LocalSize.current.height >= 64.dp) goalLine(prefs, short = false) else null

        Shell(c, hPad = 10.dp, vPad = if (goal != null) 3.dp else 6.dp, buttonWidth = 32.dp, plusSize = 20.sp) {
            val stale = warning(prefs, short = false)
            Text(stale ?: header(prefs, short = false), maxLines = 1,
                style = TextStyle(color = if (stale == null) c.accentPrimary else c.accentWarn, fontSize = 10.sp, fontWeight = FontWeight.Bold))
            Spacer(GlanceModifier.height(2.dp))
            when (status) {
                "error" -> Text(prefs[WidgetKeys.ERROR_MSG]?.let(::problemText) ?: tr("Błąd odświeżania", "Refresh failed"), maxLines = 2,
                    style = TextStyle(color = c.accentWarn, fontSize = 10.sp))
                "loading" -> Text(tr("Wczytywanie...", "Loading..."), style = TextStyle(color = c.textMuted, fontSize = 10.sp))
                WidgetStatus.OTHER_YEAR -> Text(sheetFrom(prefs[WidgetKeys.YEAR] ?: 0), maxLines = 1,
                    style = TextStyle(color = c.accentWarn, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                else -> Row {
                    Text(tr("B", "G") + " ${nf.format(prefs[WidgetKeys.GROSS] ?: 0.0)} zł", maxLines = 1,
                        style = TextStyle(color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                    Spacer(GlanceModifier.width(8.dp))
                    Text("N ${nf.format(prefs[WidgetKeys.NET] ?: 0.0)} zł", maxLines = 1,
                        style = TextStyle(color = c.accentPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                }
            }
            if (goal != null) Text(goal, maxLines = 1, style = TextStyle(color = c.textMuted, fontSize = 11.sp))
        }
    }

    @Composable
    private fun FullContent(prefs: Preferences, c: WidgetColors) {
        val status = prefs[WidgetKeys.STATUS] ?: "loading"
        val lastSync = syncTime(prefs)
        val errorMsg = prefs[WidgetKeys.ERROR_MSG] ?: ""
        val nf = NumberFormat.getNumberInstance(AppLanguage.locale).apply {
            minimumFractionDigits = 2; maximumFractionDigits = 2
        }

        val goal = goalLine(prefs, short = false)
        val gap = if (goal != null) 3.dp else 6.dp

        Shell(c, hPad = 12.dp, vPad = if (goal != null) 6.dp else 12.dp, buttonWidth = 40.dp, plusSize = 24.sp) {
            Text(header(prefs, short = false), maxLines = 1,
                style = TextStyle(color = c.accentPrimary, fontSize = if (goal != null) 10.sp else 12.sp, fontWeight = FontWeight.Bold))
            Spacer(GlanceModifier.height(gap))

            when (status) {
                "error" -> Text(problemText(errorMsg).ifBlank { tr("Błąd odświeżania", "Refresh failed") }, maxLines = 3,
                    style = TextStyle(color = c.accentWarn, fontSize = 11.sp))
                "loading" -> Text(tr("Wczytywanie...", "Loading..."), style = TextStyle(color = c.textMuted, fontSize = 11.sp))
                WidgetStatus.OTHER_YEAR -> {
                    Text(sheetFrom(prefs[WidgetKeys.YEAR] ?: 0), maxLines = 1,
                        style = TextStyle(color = c.accentWarn, fontSize = 15.sp, fontWeight = FontWeight.Bold))
                    Spacer(GlanceModifier.height(2.dp))
                    Text(tr("Podłącz w aplikacji arkusz na bieżący rok", "Connect this year's sheet in the app"), maxLines = 2,
                        style = TextStyle(color = c.textMuted, fontSize = 11.sp))
                }
                else -> {
                    Text(tr("Brutto", "Gross") + ": ${nf.format(prefs[WidgetKeys.GROSS] ?: 0.0)} zł", maxLines = 1,
                        style = TextStyle(color = c.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold))
                    Spacer(GlanceModifier.height(2.dp))
                    Text(tr("Netto", "Net") + ": ${nf.format(prefs[WidgetKeys.NET] ?: 0.0)} zł", maxLines = 1,
                        style = TextStyle(color = c.accentPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold))
                    if (goal != null) Text(goal, maxLines = 1, style = TextStyle(color = c.textMuted, fontSize = 10.sp))
                }
            }

            Spacer(GlanceModifier.height(gap))
            val footer = when {
                errorMsg.isNotBlank() && lastSync.isNotBlank() -> tr("Dane z $lastSync · dotknij, by ponowić", "Data from $lastSync · tap to retry")
                lastSync.isNotBlank() -> tr("Aktualizacja: $lastSync", "Updated: $lastSync")
                else -> tr("Dotknij, by odświeżyć", "Tap to refresh")
            }
            Text(footer, maxLines = 1,
                style = TextStyle(color = if (errorMsg.isNotBlank()) c.accentWarn else c.textMuted, fontSize = 9.sp))
        }
    }
}

class RefreshAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply {
                this[WidgetKeys.REFRESHING] = true
                if (!hasSheetData()) this[WidgetKeys.STATUS] = "loading"
            }
        }
        EarningsWidget().update(context, glanceId)
        WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<RefreshWorker>().build())
    }
}

fun Preferences.hasSheetData(): Boolean =
    this[WidgetKeys.STATUS] == WidgetStatus.OK || this[WidgetKeys.STATUS] == WidgetStatus.OTHER_YEAR

suspend fun updateAllWidgetInstances(context: Context) {
    val manager = GlanceAppWidgetManager(context)
    manager.getGlanceIds(EarningsWidget::class.java).forEach { id -> EarningsWidget().update(context, id) }
}
