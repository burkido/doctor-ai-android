package com.medicineai.help.data

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.network.post
import com.medicineai.help.data.model.FeedbackRequest
import com.medicineai.help.domain.HelpRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import timber.log.Timber
import javax.inject.Inject

class HelpRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : HelpRepository {

    override suspend fun sendFeedback(content: String): EmptyDataResult<DataError.Network> {
        val request = FeedbackRequest(content)
        return httpClient.post<FeedbackRequest, Unit>(
            route = "feedback/",
            body = request
        )
    }
}