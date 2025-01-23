package com.burkido.chat.remote

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result

interface RemoteChatDataSource {

    suspend fun postMessage(request: ChatRequest) : Result<AssistantAnswerResponse, DataError.Network>

    suspend fun postAddedCredit(amount: Int) : EmptyDataResult<DataError.Network>
}