package com.burkido.chat.domain

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.Result
import com.burkido.core.model.data.chat.ChatResponse
import com.burkido.core.model.data.chat.HistoryItem

interface RemoteChatDataSource {

    suspend fun postMessage(
        history: List<HistoryItem>,
        message: String,
        namespace: String
    ) : Result<ChatResponse, DataError.Network>
}