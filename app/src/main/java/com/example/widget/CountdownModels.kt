package com.example.widget

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class TargetPreset(
    val id: String,
    val shortLabel: String,
    val fullTitle: String,
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
    val hourOfDay: Int,
    val minute: Int,
) {
    PARTY_2026(
        id = "party_2026",
        shortLabel = "31 груд • 20:00",
        fullTitle = "31 груд • 20:00 (Святкування)",
        year = 2026,
        month = Calendar.DECEMBER,
        dayOfMonth = 31,
        hourOfDay = 20,
        minute = 0,
    ),
    MIDNIGHT_2027(
        id = "midnight_2027",
        shortLabel = "1 січ • 00:00",
        fullTitle = "1 січ • 00:00 (Північ 2027)",
        year = 2027,
        month = Calendar.JANUARY,
        dayOfMonth = 1,
        hourOfDay = 0,
        minute = 0,
    );

    companion object {
        fun fromId(id: String?): TargetPreset =
            entries.firstOrNull { it.id == id } ?: PARTY_2026
    }
}

enum class TrackThemePreset(
    val id: String,
    val runnerEmoji: String,
    val goalEmoji: String,
    val label: String,
) {
    JAGER_CLASSIC(
        id = "jager_classic",
        runnerEmoji = "🏃",
        goalEmoji = "🍾",
        label = "Бігун → 🍾",
    ),
    REINDEER_JAGER(
        id = "reindeer_jager",
        runnerEmoji = "🦌",
        goalEmoji = "🍾",
        label = "Олень → 🍾",
    ),
    WINTER_TOAST(
        id = "winter_toast",
        runnerEmoji = "🏃",
        goalEmoji = "🥂",
        label = "Бігун → 🥂",
    );

    companion object {
        fun fromId(id: String?): TrackThemePreset =
            entries.firstOrNull { it.id == id } ?: JAGER_CLASSIC
    }
}

data class MilestoneItem(
    val title: String,
    val subtitle: String,
    val thresholdPercent: Int,
    val reached: Boolean,
)

data class CountdownSnapshot(
    val progress: Double,
    val percentInt: Int,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isFinished: Boolean,
    val targetPreset: TargetPreset,
    val trackTheme: TrackThemePreset,
    val milestones: List<MilestoneItem>,
)

object CountdownCalculator {
    private val kyivTimeZone: TimeZone = TimeZone.getTimeZone("Europe/Kyiv")

    val startMs: Long = Calendar.getInstance(kyivTimeZone).apply {
        set(2026, Calendar.DECEMBER, 17, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun targetMsFor(preset: TargetPreset): Long =
        Calendar.getInstance(kyivTimeZone).apply {
            set(preset.year, preset.month, preset.dayOfMonth, preset.hourOfDay, preset.minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    fun compute(
        nowMs: Long = System.currentTimeMillis(),
        targetPreset: TargetPreset = TargetPreset.PARTY_2026,
        trackTheme: TrackThemePreset = TrackThemePreset.JAGER_CLASSIC,
    ): CountdownSnapshot {
        val targetMs = targetMsFor(targetPreset)
        val totalSpan = max(1L, targetMs - startMs).toDouble()
        val progressRaw = (nowMs - startMs).toDouble() / totalSpan
        val progress = min(1.0, max(0.0, progressRaw))
        val percentInt = (progress * 100.0).roundToInt().coerceIn(0, 100)

        val diffMs = max(0L, targetMs - nowMs)
        val totalSeconds = diffMs / 1000L
        val days = totalSeconds / (60L * 60L * 24L)
        val hours = (totalSeconds / (60L * 60L)) % 24L
        val minutes = (totalSeconds / 60L) % 60L
        val seconds = totalSeconds % 60L
        val isFinished = diffMs == 0L

        val milestones = listOf(
            MilestoneItem(
                title = "Старт марафону",
                subtitle = "17 груд • 00:00",
                thresholdPercent = 0,
                reached = nowMs >= startMs,
            ),
            MilestoneItem(
                title = "Чверть шляху",
                subtitle = "25% до фінішу",
                thresholdPercent = 25,
                reached = progress >= 0.25,
            ),
            MilestoneItem(
                title = "Екватор очікування",
                subtitle = "50% • Половина позаду",
                thresholdPercent = 50,
                reached = progress >= 0.50,
            ),
            MilestoneItem(
                title = "Фінішна пряма",
                subtitle = "75% • Зовсім близько",
                thresholdPercent = 75,
                reached = progress >= 0.75,
            ),
            MilestoneItem(
                title = "Святковий фініш",
                subtitle = targetPreset.shortLabel,
                thresholdPercent = 100,
                reached = isFinished,
            ),
        )

        return CountdownSnapshot(
            progress = progress,
            percentInt = percentInt,
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            isFinished = isFinished,
            targetPreset = targetPreset,
            trackTheme = trackTheme,
            milestones = milestones,
        )
    }
}
