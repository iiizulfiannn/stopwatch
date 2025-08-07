package com.luckyfriday.stopwatch

import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder

class TimerService : Service() {

    private var timerCountingUp: CountingUp? = null
    private lateinit var notificationManager: NotificationManager

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return super.onStartCommand(intent, flags, startId)
    }

    companion object {
        private const val CHANNEL_ID = "TimerServiceChannel"
        const val NOTIFICATION_ID = 1
    }
}