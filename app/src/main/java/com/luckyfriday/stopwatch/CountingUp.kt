package com.luckyfriday.stopwatch

import android.os.CountDownTimer

class CountingUp(
    private val millisInFuture: Long,
    private val countUpInterval: Long
) {
    private var millisElapsed = 0L
    var onTick: ((millisElapsed: Long) -> Unit)? = null
    var onFinished: (() -> Unit)? = null
    private var timer = InternalTimer(this, countUpInterval)
    private var isRunning = false

    private inner class InternalTimer(
        private val parent: CountingUp,
        countUpInterval: Long
    ) : CountDownTimer(millisInFuture, countUpInterval) {
        override fun onFinish() {
            parent.millisElapsed += countUpInterval
            parent.onTick?.invoke(parent.millisElapsed)
        }

        override fun onTick(p0: Long) {
            parent.onFinished?.invoke()
        }
    }

    fun startTimer() {
        millisElapsed = 0L
        timer.start()
        isRunning = true
    }

    fun pausedTimer() {
        timer.cancel()
        isRunning = false
    }

    fun resumeTimer() {
        if (!isRunning) {
            timer = InternalTimer(this, countUpInterval)
            timer.start()
            isRunning = true
        }
    }

    fun startOverTimer() {
        timer.cancel()
        millisElapsed = 0L
        timer = InternalTimer(this, countUpInterval)
        startTimer()
    }

    fun stopTimer() {
        timer.cancel()
        millisElapsed = 0L
        timer = InternalTimer(this, countUpInterval)
    }

}