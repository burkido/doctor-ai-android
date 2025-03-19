package com.burkido.auth.presentation.verification.components

import kotlinx.coroutines.flow.Flow

class CountDownState {

    private val countDownTimerWrapper = CountDownTimerWrapper(
        onFinish = {  }
    )

    val remainingTime: Flow<Long> = countDownTimerWrapper.timer

    fun start() {
        countDownTimerWrapper.start()
    }

    fun reset() {
        countDownTimerWrapper.reset()
    }
}