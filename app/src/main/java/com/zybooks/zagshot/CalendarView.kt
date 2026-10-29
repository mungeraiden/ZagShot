package com.zybooks.zagshot

import android.content.Intent
import android.os.Bundle
import android.widget.CalendarView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar

class CalendarView : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_calendar_view)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.calendar_view)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val calendar = findViewById<android.widget.CalendarView>(R.id.calendar)
        calendar.maxDate = System.currentTimeMillis()

        calendar.setOnDateChangeListener { _, year, month, day ->
            val selectDate = "${month +1}/$day/$year"
            val intent = Intent(this, DateView::class.java)
            intent.putExtra("select_date", selectDate)
            startActivity(intent)
        }

        val toolbar: MaterialToolbar = findViewById(R.id.top_app_bar)

        toolbar.setNavigationIcon(
            androidx.appcompat.R.drawable.abc_ic_ab_back_material
        )

        toolbar.setNavigationOnClickListener {
            finish()
        }

    }


}