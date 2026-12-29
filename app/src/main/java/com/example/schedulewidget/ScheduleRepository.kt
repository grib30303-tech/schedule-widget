package com.example.schedulewidget
import android.content.Context
import java.time.DayOfWeek

object ScheduleRepository {
    private const val PREFS = "schedule_prefs"
    private const val KEY = "raw_text"
    fun saveText(ctx: Context, t: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, t).apply()
    }
    fun loadText(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, DEFAULT_TEXT) ?: DEFAULT_TEXT
    fun loadSchedule(ctx: Context): Map<DayOfWeek, List<Lesson>> = ScheduleParser.parse(loadText(ctx))

    val DEFAULT_TEXT = """
Понедельник

1. 8.15–8.55 — Физика 20
2. 9.05–9.45 — География 19
3. 10.00–10.40 — Алгебра 13
4. 10.55–11.35 — История 15
5. 11.50–12.30 — Физкультура
6. 12.45–13.25 — Музыка 3
7. 13.35–14.15 — «Раз-ры о в-м» 5

Вторник

1. 08.15–09.00 — Химия 14
2. 09.10–09.55 — Английский 19
3. 10.05–10.50 — Геометрия 13
4. 11.10–11.55 — Русский 10
5. 12.15–13.00 — Литература 10
6. 13.15–14.00 — Информатика 8
7. 14.10–14.55 — Труд

Среда

1. 08.15–09.00 — Физика 20
2. 09.10–09.55 — Химия 14
3. 10.05–10.50 — Алгебра 13
4. 11.10–11.55 — История 15
5. 12.15–13.00 — Физкультура
6. 13.15–14.00 — Вероятность 13
7. 14.10–14.55 — Русский 10

Четверг

1. 8.15–8.55 — Химия 14
2. 9.05–9.45 — Геометрия 13
3. 10.00–10.40 — Английский 5
4. 10.55–11.35 — Английский 5
5. 11.50–12.30 — Биология 1
6. 12.45–13.25 — История 15
7. 13.35–14.15 — «Россия» 5

Пятница

1. 08.15–09.00 — Русский 10
2. 09.10–09.55 — География 19
3. 10.05–10.50 — Алгебра 13
4. 11.10–11.55 — Физкультура
5. 12.15–13.00 — Биология 1
6. 13.15–14.00 — Литература 10
7. 14.10–14.55 — ОБЗР 21
""".trimIndent()
}
