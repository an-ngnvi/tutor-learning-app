package com.example.myapplication

import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

object FocusTimerManager {

    interface TimerListener {
        fun onTimerFinish(xpEarned: Int)
        fun onTimerTick(millisUntilFinished: Long)
        fun onIdleTimerReset() // Changed from onIdleTimerPause
    }

    private var timer: CountDownTimer? = null
    private var idleTimer: CountDownTimer? = null
    private var listener: TimerListener? = null

    private val _isTimerRunning = MutableLiveData(false)
    val isTimerRunning: LiveData<Boolean> = _isTimerRunning

    private val _timeLeftInMillis = MutableLiveData(0L)
    val timeLeftInMillis: LiveData<Long> = _timeLeftInMillis

    private var timeSetInMillis: Long = 0L
    private const val XP_PER_MINUTE = 10
    private const val IDLE_TIMEOUT_MS = 5 * 60 * 1000L // 5 minutes

    fun setListener(listener: TimerListener?) {
        this.listener = listener
    }

    fun setTime(minutes: Int) {
        if (isTimerRunning.value != true) {
            timeSetInMillis = minutes * 60 * 1000L
            _timeLeftInMillis.postValue(timeSetInMillis)
        }
    }

    fun startTimer() {
        if (isTimerRunning.value == true || timeLeftInMillis.value == 0L) return

        _isTimerRunning.postValue(true)
        startIdleTimer()

        timer = object : CountDownTimer(timeLeftInMillis.value ?: 0L, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                _timeLeftInMillis.postValue(millisUntilFinished)
                listener?.onTimerTick(millisUntilFinished)
            }

            override fun onFinish() {
                val minutesFocused = (timeSetInMillis / (60 * 1000)).toInt()
                val xpEarned = minutesFocused * XP_PER_MINUTE
                listener?.onTimerFinish(xpEarned)
                resetTimer(notifyListener = false) // Don't notify reset on normal finish
            }
        }.start()
    }

    fun pauseTimer() {
        if (isTimerRunning.value == true) {
            timer?.cancel()
            idleTimer?.cancel()
            _isTimerRunning.postValue(false)
        }
    }

    fun resetIdleTimer() {
        if (isTimerRunning.value == true) {
            idleTimer?.cancel()
            startIdleTimer()
        }
    }

    private fun startIdleTimer() {
        idleTimer = object : CountDownTimer(IDLE_TIMEOUT_MS, IDLE_TIMEOUT_MS) {
            override fun onTick(millisUntilFinished: Long) {}
            override fun onFinish() {
                if (isTimerRunning.value == true) {
                    resetTimer(notifyListener = true)
                }
            }
        }.start()
    }

    private fun resetTimer(notifyListener: Boolean) {
        timer?.cancel()
        idleTimer?.cancel()
        _isTimerRunning.postValue(false)
        _timeLeftInMillis.postValue(timeSetInMillis)
        if (notifyListener) {
            listener?.onIdleTimerReset()
        }
    }
}
