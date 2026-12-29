package com.example.schedulewidget
import java.time.*
import java.time.format.DateTimeFormatter

sealed class WidgetState {
    data class LessonNow(val lesson: Lesson, val endMillis: Long) : WidgetState()
    data class BreakNow(val next: Lesson, val endMillis: Long) : WidgetState()
    data class BeforeFirst(val first: Lesson, val startMillis: Long) : WidgetState()
    data class DayOver(val nextLesson: Lesson?, val nextDay: DayOfWeek?) : WidgetState()
    data object NoSchedule : WidgetState()
}

object TimeLogic {
    fun resolve(s: Map<DayOfWeek, List<Lesson>>, now: LocalDateTime = LocalDateTime.now()): WidgetState {
        if (s.isEmpty()) return WidgetState.NoSchedule
        val lessons = s[now.dayOfWeek].orEmpty()
        val t = now.toLocalTime()
        if (lessons.isNotEmpty()) {
            lessons.firstOrNull { !t.isBefore(it.start) && t.isBefore(it.end) }
                ?.let { return WidgetState.LessonNow(it, ms(now.toLocalDate(), it.end)) }
            val nx = lessons.firstOrNull { t.isBefore(it.start) }
            if (nx != null) return if (t.isBefore(lessons.first().start))
                WidgetState.BeforeFirst(nx, ms(now.toLocalDate(), nx.start))
            else WidgetState.BreakNow(nx, ms(now.toLocalDate(), nx.start))
        }
        for (i in 1..7) {
            val d = now.toLocalDate().plusDays(i.toLong())
            val l = s[d.dayOfWeek].orEmpty()
            if (l.isNotEmpty()) return WidgetState.DayOver(l.first(), d.dayOfWeek)
        }
        return WidgetState.DayOver(null, null)
    }

    fun nextTransition(s: Map<DayOfWeek, List<Lesson>>, now: LocalDateTime = LocalDateTime.now()): Long? {
        val lessons = s[now.dayOfWeek].orEmpty()
        val t = now.toLocalTime()
        val c = mutableListOf<LocalTime>()
        lessons.forEach { if (it.start.isAfter(t)) c.add(it.start); if (it.end.isAfter(t)) c.add(it.end) }
        c.minOrNull()?.let { return ms(now.toLocalDate(), it) }
        for (i in 1..7) {
            val d = now.toLocalDate().plusDays(i.toLong())
            val l = s[d.dayOfWeek].orEmpty()
            if (l.isNotEmpty()) return ms(d, l.first().start)
        }
        return null
    }

    fun fmt(t: LocalTime): String = t.format(DateTimeFormatter.ofPattern("HH:mm"))
    fun dayShort(d: DayOfWeek?): String = when (d) {
        DayOfWeek.MONDAY -> "Пн"; DayOfWeek.TUESDAY -> "Вт"; DayOfWeek.WEDNESDAY -> "Ср"
        DayOfWeek.THURSDAY -> "Чт"; DayOfWeek.FRIDAY -> "Пт"; DayOfWeek.SATURDAY -> "Сб"
        DayOfWeek.SUNDAY -> "Вс"; else -> ""
    }
    private fun ms(d: LocalDate, t: LocalTime): Long =
        LocalDateTime.of(d, t).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
