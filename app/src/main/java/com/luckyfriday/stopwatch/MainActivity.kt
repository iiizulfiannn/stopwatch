package com.luckyfriday.stopwatch

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun timerFormat(currentLeftSeconds: Int, timerText: TextView) {
        val timerDecimalFormat = DecimalFormat("00")
        val hours = currentLeftSeconds / 60 / 60
        val minutes = currentLeftSeconds / 60 % 60
        val seconds = currentLeftSeconds % 60

        val timeFormat = timerDecimalFormat.format(hours) + ":" + timerDecimalFormat.format(minutes) + ":" + timerDecimalFormat.format(seconds)
        timerText.text = timeFormat
    }
}