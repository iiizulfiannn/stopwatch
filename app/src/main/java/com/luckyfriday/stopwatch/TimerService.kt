package com.luckyfriday.stopwatch

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.luckyfriday.stopwatch.MainActivity.Companion.ACTION_PAUSE_TIMER
import com.luckyfriday.stopwatch.MainActivity.Companion.ACTION_RESTART_TIMER
import com.luckyfriday.stopwatch.MainActivity.Companion.ACTION_RESUME_TIMER
import com.luckyfriday.stopwatch.MainActivity.Companion.ACTION_STOP_TIMER
import com.luckyfriday.stopwatch.MainActivity.Companion.ACTION_UPDATE_TIMER
import com.luckyfriday.stopwatch.MainActivity.Companion.MILLIS_TIMER_ELAPSE
import java.text.DecimalFormat

class TimerService : Service() {

    private var timerCountingUp: CountingUp? = null
    private lateinit var notificationManager: NotificationManager

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    @SuppressLint("ForegroundServiceType")
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        notificationManager = getSystemService(NotificationManager::class.java)
        when (intent?.action) {
            ACTION_PAUSE_TIMER -> timerCountingUp?.pausedTimer()
            ACTION_RESUME_TIMER -> timerCountingUp?.resumeTimer()
            ACTION_RESTART_TIMER -> timerCountingUp?.startOverTimer()
            ACTION_STOP_TIMER -> {
                timerCountingUp?.stopTimer()
                stopForeground(STOP_FOREGROUND_REMOVE)
            }

            else -> {
                createNotificationChannel()
                startForeground(NOTIFICATION_ID, createNotification("00:00:00"))
                timerCountingUp = CountingUp(Long.MAX_VALUE, 1000)
                timerCountingUp?.onTick = { millisElapsed ->
                    val time = timerFormat(millisElapsed)
                    updateNotification(time)
                    sendBroadcast(Intent(ACTION_UPDATE_TIMER).putExtra(MILLIS_TIMER_ELAPSE, millisElapsed))
                    timerCountingUp?.startTimer()
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        timerCountingUp?.stopTimer()
    }

    private fun updateNotification(time: String) {
        val notification = createNotification(time)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotification(time: String): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        notificationIntent.putExtra("fromNotification", true)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Timer is Running")
            .setContentText(time)
            .setSmallIcon(R.drawable.ic_resume)
            .setContentIntent(pendingIntent)
            .build()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            CHANNEL_ID,
            "Timer Service Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager.createNotificationChannel(serviceChannel)
    }

    private fun timerFormat(currentLeftMillis: Long): String {
        val timerDecimalFormat = DecimalFormat("00")
        val totalTime = currentLeftMillis / 1000
        val hours = totalTime / 60 / 60
        val minutes = totalTime / 60 % 60
        val seconds = totalTime % 60

        return timerDecimalFormat.format(hours) + ":" + timerDecimalFormat.format(minutes) + ":" + timerDecimalFormat.format(
            seconds
        )

    }

    companion object {
        private const val CHANNEL_ID = "TimerServiceChannel"
        const val NOTIFICATION_ID = 1
    }
}