package com.example.schedulewidget
import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.*
import android.view.View
import android.widget.RemoteViews
import java.time.*

class ScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(ctx, mgr, it) }; scheduleNext(ctx)
    }
    override fun onReceive(ctx: Context, intent: Intent) {
        super.onReceive(ctx, intent)
        if (intent.action == ACTION) { refreshAll(ctx); scheduleNext(ctx) }
    }
    companion object {
        const val ACTION = "com.example.schedulewidget.REFRESH"
        private const val REQ = 1001
        fun refreshAll(ctx: Context) {
            val m = AppWidgetManager.getInstance(ctx)
            m.getAppWidgetIds(ComponentName(ctx, ScheduleWidgetProvider::class.java)).forEach { update(ctx, m, it) }
        }
        fun scheduleNext(ctx: Context) {
            val s = ScheduleRepository.loadSchedule(ctx)
            val next = TimeLogic.nextTransition(s) ?: return
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pi = PendingIntent.getBroadcast(ctx, REQ,
                Intent(ctx, ScheduleWidgetProvider::class.java).apply { action = ACTION },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            try {
                if (am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next + 1000, pi)
                else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next + 1000, pi)
            } catch (_: SecurityException) { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next + 1000, pi) }
        }
        private fun update(ctx: Context, mgr: AppWidgetManager, id: Int) {
            val v = RemoteViews(ctx.packageName, R.layout.widget_schedule)
            val s = ScheduleRepository.loadSchedule(ctx)
            when (val st = TimeLogic.resolve(s)) {
                is WidgetState.LessonNow -> bind(v, "● СЕЙЧАС ИДЁТ", st.lesson.name,
                    "каб. ${st.lesson.room ?: "—"} · до ${TimeLogic.fmt(st.lesson.end)}",
                    st.endMillis, "до конца", prog(st.lesson.start, st.lesson.end), true)
                is WidgetState.BreakNow -> bind(v, "⏸ ПЕРЕМЕНА", st.next.name,
                    "следующий · каб. ${st.next.room ?: "—"} · ${TimeLogic.fmt(st.next.start)}",
                    st.endMillis, "до звонка", 0, false)
                is WidgetState.BeforeFirst -> bind(v, "🌅 СКОРО НАЧНЁМСЯ", st.first.name,
                    "1-й урок · каб. ${st.first.room ?: "—"}", st.startMillis, "до начала", 0, false)
                is WidgetState.DayOver -> bind(v, "✓ УРОКИ ЗАКОНЧИЛИСЬ",
                    if (st.nextLesson != null) "Завтра: ${st.nextLesson.name}" else "Уроков больше нет",
                    if (st.nextLesson != null) "${TimeLogic.dayShort(st.nextDay)} · ${TimeLogic.fmt(st.nextLesson.start)} · каб. ${st.nextLesson.room ?: "—"}" else "Отдыхай 😌",
                    null, "", 100, false)
                WidgetState.NoSchedule -> bind(v, "РАСПИСАНИЕ", "Нет данных",
                    "Открой приложение", null, "", 0, false)
            }
            mgr.updateAppWidget(id, v)
        }
        private fun bind(v: RemoteViews, h: String, t: String, s: String,
                         endMs: Long?, lbl: String, p: Int, accent: Boolean) {
            v.setTextViewText(R.id.widget_header, h)
            v.setTextViewText(R.id.widget_title, t)
            v.setTextViewText(R.id.widget_subtitle, s)
            v.setProgressBar(R.id.widget_progress, 100, p.coerceIn(0, 100), false)
            if (endMs != null) {
                v.setChronometer(R.id.widget_chronometer, endMs, null, true)
                v.setTextViewText(R.id.widget_timer_label, lbl)
                v.setViewVisibility(R.id.widget_timer_row, View.VISIBLE)
            } else v.setViewVisibility(R.id.widget_timer_row, View.GONE)
            v.setInt(R.id.widget_dot, "setColorFilter", if (accent) 0xFFF2F2F2.toInt() else 0xFF5A5A5A.toInt())
        }
        private fun prog(a: LocalTime, b: LocalTime): Int {
            val total = Duration.between(a, b).seconds; if (total <= 0) return 0
            return ((Duration.between(a, LocalTime.now()).seconds * 100) / total).toInt().coerceIn(0, 100)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, i: Intent) {
        if (i.action == Intent.ACTION_BOOT_COMPLETED) {
            ScheduleWidgetProvider.refreshAll(ctx)
            ScheduleWidgetProvider.scheduleNext(ctx)
        }
    }
}
