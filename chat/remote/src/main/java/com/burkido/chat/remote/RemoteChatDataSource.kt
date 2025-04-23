package com.burkido.chat.remote

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result

interface RemoteChatDataSource {

    suspend fun postMessage(request: ChatRequest) : Result<AssistantAnswerResponse, DataError.Network>

    suspend fun postAddCredit(amount: Int) : Result<AddCreditResponse, DataError.Network>
}