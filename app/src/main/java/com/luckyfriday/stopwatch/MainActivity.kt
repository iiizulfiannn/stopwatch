package com.luckyfriday.stopwatch

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.luckyfriday.stopwatch.databinding.ActivityMainBinding
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var bindingMain: ActivityMainBinding
    private var timerCountingUp: CountingUp? = null
    private var secondsLeft = 0

    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            if (intent?.action == ACTION_UPDATE_TIMER) {
                if (timerCountingUp == null) {
                    timerCountingUp = CountingUp(Long.MAX_VALUE, 1000)
                    timerCountingUp?.startTimer()
                }
                val millisElapsed = intent.getLongExtra(MILLIS_TIMER_ELAPSE, 0)
                val seconds = (millisElapsed / 1000.0F).toInt()
                if (seconds != secondsLeft) {
                    secondsLeft = seconds
                    timerFormat(seconds, bindingMain.tvTimer)
                }

            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        bindingMain = ActivityMainBinding.inflate(layoutInflater)
        setContentView(bindingMain.root)
        if (intent.getBooleanExtra("fromNotification", false)) {
            manageButton(isReset = false)
        } else {
            manageButton(isReset = true)
        }
        val filter = IntentFilter(ACTION_UPDATE_TIMER)
        registerReceiver(timerReceiver, filter, RECEIVER_EXPORTED)

        bindingMain.btnStartOver.ivStartOverReset.setImageResource(R.drawable.ic_start_over)
        bindingMain.btnReset.ivStartOverReset.setImageResource(R.drawable.ic_reset)
        bindingMain.icButtonStart.root.apply {
            setOnClickListener {
                manageButton(isReset = false)
            }
        }
        bindingMain.btnReset.root.apply {
            setOnClickListener {
                manageButton(isReset = true)
            }
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onResume() {
        super.onResume()
        val filter = IntentFilter(ACTION_UPDATE_TIMER)
        registerReceiver(timerReceiver, filter)
    }

    private fun startTimerService() {
        val serviceIntent = Intent(this, TimerService::class.java)
        startService(serviceIntent)
    }

    private fun pausedTimerService() {
        val serviceIntent = Intent(this, TimerService::class.java)
        serviceIntent.action = ACTION_PAUSE_TIMER
        startService(serviceIntent)
    }

    private fun resumedTimerService() {
        val serviceIntent = Intent(this, TimerService::class.java)
        serviceIntent.action = ACTION_RESUME_TIMER
        startService(serviceIntent)
    }

    private fun restartTimerService() {
        val serviceIntent = Intent(this, TimerService::class.java)
        serviceIntent.action = ACTION_RESTART_TIMER
        startService(serviceIntent)
    }

    private fun stopTimerService() {
        val serviceIntent = Intent(this, TimerService::class.java)
        serviceIntent.action = ACTION_STOP_TIMER
        startService(serviceIntent)
    }



    private fun manageButton(isReset: Boolean) {
        if (isReset) {
            bindingMain.icButtonStart.root.visibility = View.VISIBLE
            bindingMain.btnPausedResume.root.visibility = View.GONE
            bindingMain.btnStartOver.root.visibility = View.GONE
            bindingMain.btnReset.root.visibility = View.GONE
            bindingMain.ivOvalButtonBackground.visibility = View.GONE
            bindingMain.ivBackgroundRectangleButton.visibility = View.GONE
        } else {
            bindingMain.icButtonStart.root.visibility = View.GONE
            bindingMain.btnPausedResume.root.visibility = View.VISIBLE
            bindingMain.btnStartOver.root.visibility = View.VISIBLE
            bindingMain.btnReset.root.visibility = View.VISIBLE
            bindingMain.ivOvalButtonBackground.visibility = View.VISIBLE
            bindingMain.ivBackgroundRectangleButton.visibility = View.VISIBLE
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

    companion object {
        const val ACTION_PAUSE_TIMER = "ACTION_PAUSE_TIMER"
        const val ACTION_RESUME_TIMER = "ACTION_RESUME_TIMER"
        const val ACTION_RESTART_TIMER = "ACTION_RESTART_TIMER"
        const val ACTION_UPDATE_TIMER = "ACTION_UPDATE_TIMER"
        const val ACTION_STOP_TIMER = "ACTION_STOP_TIMER"
        const val MILLIS_TIMER_ELAPSE = "MILLIS_TIMER_ELAPSE"

    }
}