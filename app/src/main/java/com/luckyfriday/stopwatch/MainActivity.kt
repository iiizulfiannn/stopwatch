package com.luckyfriday.stopwatch

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.ShapeDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.luckyfriday.stopwatch.databinding.ActivityMainBinding
import java.text.DecimalFormat
import java.util.Random

class MainActivity : AppCompatActivity() {

    private lateinit var bindingMain: ActivityMainBinding
    private var timerCountingUp: CountingUp? = null
    private var secondsLeft = 0
    private var isPaused = false

    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_UPDATE_TIMER) {
                if (timerCountingUp == null) {
                    timerCountingUp = CountingUp(Long.MAX_VALUE, 1000)
                    timerCountingUp?.startTimer()
                }
                val millisElapsed = intent.getLongExtra(MILLIS_TIMER_ELAPSE, 0)
                val seconds = (millisElapsed / 1000.0f).toInt()
                if (seconds != secondsLeft) {
                    secondsLeft = seconds
                    timerFormat(secondsLeft, bindingMain.tvTimer)
                }
                bindingMain.pbTimer.apply {
                    max = 60000
                    val currentProgress = (millisElapsed % bindingMain.pbTimer.max).toInt()
                    progress = currentProgress

                    if (currentProgress == 59000) {
                        val layerDrawable = context?.let {
                            ContextCompat.getDrawable(
                                it,
                                R.drawable.time_progress_achieved
                            )
                        } as LayerDrawable
                        val drawable = layerDrawable.getDrawable(0)
                        if (drawable is ShapeDrawable) {
                            val randomColor = generateRandomColor()
                            drawable.paint.color = randomColor
                        } else if (drawable is GradientDrawable) {
                            val randomColor = generateRandomColor()
                            drawable.setColor(randomColor)
                        }
                        bindingMain.pbTimer.progressDrawable = layerDrawable
                    }
                }
            }
        }
    }

    private fun generateRandomColor(): Int {
        val randomColor = Random()
        return Color.argb(
            255,
            randomColor.nextInt(256),
            randomColor.nextInt(256),
            randomColor.nextInt(256)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        bindingMain = ActivityMainBinding.inflate(layoutInflater)
        setContentView(bindingMain.root)
        bindingMain.btnStartOver.ivStartOverReset.setImageResource(R.drawable.ic_start_over)
        bindingMain.btnReset.ivStartOverReset.setImageResource(R.drawable.ic_reset)
        bindingMain.icButtonStart.root.apply {
            setOnClickListener {
                manageButton(isReset = false)
                startTimerService()
            }
        }
        bindingMain.btnReset.root.apply {
            setOnClickListener {
                manageButton(isReset = true)
                stopTimerService()
                isPaused = false
                timerFormat(0, bindingMain.tvTimer)
                bindingMain.pbTimer.apply {
                    progressDrawable = ContextCompat.getDrawable(context, R.drawable.time_progress)
                    progress = 0
                }
            }
        }
        bindingMain.btnStartOver.root.apply {
            setOnClickListener {
                restartTimerService()
                isPaused = false
            }
        }
        bindingMain.btnPausedResume.root.apply {
            setOnClickListener {
                if (isPaused) {
                    resumedTimerService()
                    isPaused = false
                    bindingMain.btnPausedResume.ivButtonOvalPausedResume.setImageResource(R.drawable.ic_paused)
                } else {
                    pausedTimerService()
                    isPaused = true
                    bindingMain.btnPausedResume.ivButtonOvalPausedResume.setImageResource(R.drawable.ic_resume)
                }
            }
        }

        if (intent.getBooleanExtra("fromNotification", false)) {
            manageButton(isReset = false)
        } else {
            manageButton(isReset = true)
        }

        val filter = IntentFilter(ACTION_UPDATE_TIMER)
        registerReceiver(timerReceiver, filter, RECEIVER_NOT_EXPORTED)
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter(ACTION_UPDATE_TIMER)

        registerReceiver(timerReceiver, filter, RECEIVER_NOT_EXPORTED)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(timerReceiver)

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.cancel(TimerService.NOTIFICATION_ID)

        val serviceIntent = Intent(this, TimerService::class.java)
        stopService(serviceIntent)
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
        val hours = currentLeftSeconds / 3600
        val minutes = (currentLeftSeconds % 3600) / 60
        val seconds = currentLeftSeconds % 60

        val timeFormat =
            timerDecimalFormat.format(hours) + ":" + timerDecimalFormat.format(minutes) + ":" + timerDecimalFormat.format(
                seconds
            )
        timerText.text = timeFormat
    }

    companion object {
        const val ACTION_PAUSE_TIMER = "ACTION_PAUSE_TIMER"
        const val ACTION_RESUME_TIMER = "ACTION_RESUME_TIMER"
        const val ACTION_RESTART_TIMER = "ACTION_RESTART_TIMER"
        const val ACTION_UPDATE_TIMER = "com.luckyfriday.stopwatch.ACTION_UPDATE_TIMER"
        const val ACTION_STOP_TIMER = "ACTION_STOP_TIMER"
        const val MILLIS_TIMER_ELAPSE = "MILLIS_TIMER_ELAPSE"

    }
}