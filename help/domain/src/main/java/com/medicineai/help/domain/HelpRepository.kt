package com.medicineai.help.domain

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult

interface HelpRepository {

    /**
     * Sends user feedback to the server
     * 
     * @param content The feedback content provided by the user
     * @return An empty result that indicates success or failure
     */
    suspend fun sendFeedback(content: String): EmptyDataResult<DataError.Network>
}