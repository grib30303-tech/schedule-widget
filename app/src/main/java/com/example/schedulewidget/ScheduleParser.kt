package com.example.schedulewidget
import java.time.DayOfWeek
import java.time.LocalTime

data class Lesson(val index: Int, val start: LocalTime, val end: LocalTime, val name: String, val room: String?)

object ScheduleParser {
    private val dayMap = mapOf(
        "понедельник" to DayOfWeek.MONDAY, "вторник" to DayOfWeek.TUESDAY,
        "среда" to DayOfWeek.WEDNESDAY, "четверг" to DayOfWeek.THURSDAY,
        "пятница" to DayOfWeek.FRIDAY, "суббота" to DayOfWeek.SATURDAY,
        "воскресенье" to DayOfWeek.SUNDAY
    )
    private val re = Regex("""^\s*(\d+)\s*[.)]\s*(\d{1,2})[.:](\d{2})\s*[–\-—]\s*(\d{1,2})[.:](\d{2})\s*[—–\-]+\s*(.+)$""")

    fun parse(text: String): Map<DayOfWeek, List<Lesson>> {
        val r = mutableMapOf<DayOfWeek, MutableList<Lesson>>()
        var cur: DayOfWeek? = null
        text.lines().forEach { raw ->
            val line = raw.trim(); if (line.isEmpty()) return@forEach
            dayMap.entries.firstOrNull { line.equals(it.key, ignoreCase = true) }?.let {
                cur = it.value; r.putIfAbsent(it.value, mutableListOf()); return@forEach
            }
            val m = re.matchEntire(line) ?: return@forEach
            val d = cur ?: return@forEach
            val rest = m.groupValues[6].trim()
            val parts = rest.split(" ").filter { it.isNotBlank() }
            val last = parts.lastOrNull()
            val room = if (last != null && last.toIntOrNull() != null) last else null
            val name = if (room != null) parts.dropLast(1).joinToString(" ") else rest
            r[d]!!.add(Lesson(
                m.groupValues[1].toInt(),
                LocalTime.of(m.groupValues[2].toInt(), m.groupValues[3].toInt()),
                LocalTime.of(m.groupValues[4].toInt(), m.groupValues[5].toInt()),
                name.trim(), room
            ))
        }
        return r
    }
}
