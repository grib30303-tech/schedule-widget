package com.example.schedulewidget
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_main)
        val e = findViewById<EditText>(R.id.edit_schedule)
        val btn = findViewById<Button>(R.id.btn_save)
        e.setText(ScheduleRepository.loadText(this))
        btn.setOnClickListener {
            ScheduleRepository.saveText(this, e.text.toString())
            ScheduleWidgetProvider.refreshAll(this)
            ScheduleWidgetProvider.scheduleNext(this)
            Toast.makeText(this, "Сохранено ✓", Toast.LENGTH_SHORT).show()
        }
    }
}
