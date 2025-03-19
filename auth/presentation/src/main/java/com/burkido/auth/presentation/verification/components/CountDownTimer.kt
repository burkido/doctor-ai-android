package com.burkido.auth.presentation.verification.components

import android.os.CountDownTimer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CountDownTimerWrapper(
    private val totalTimeMillis: Long = 60000L,
    private val intervalMillis: Long = 1000L,
    private val onFinish: () -> Unit
) {
    private var countDownTimer: CountDownTimer? = null
    private val _timerFlow = MutableStateFlow(totalTimeMillis)
    val timer: Flow<Long> = _timerFlow.asStateFlow()

    init {
        initTimer()
    }

    private fun initTimer() {
        countDownTimer = object : CountDownTimer(totalTimeMillis, intervalMillis) {
            override fun onTick(millisUntilFinished: Long) {
                _timerFlow.value = millisUntilFinished
            }

            override fun onFinish() {
                _timerFlow.value = 0L
                onFinish()
            }
        }
        countDownTimer?.start()
    }

    fun start() {
        countDownTimer?.start()
    }

    fun reset() {
        cancel()
        _timerFlow.value = totalTimeMillis
        initTimer()
    }

    fun cancel() {
        countDownTimer?.cancel()
        countDownTimer = null
    }
}