package com.burkido.core.domain.result

sealed interface DataError : Error {

    enum class Network : DataError {
        UNAUTHORIZED,
        NO_INTERNET_CONNECTION,
        REQUEST_TIMEOUT,
        CONFLICT,
        PAYLOAD_TOO_LARGE,
        TOO_MANY_REQUESTS,
        SERVER_ERROR,
        SERIALIZATION,
        NOT_FOUND,
        UNKNOWN
    }

    enum class Local : DataError {
        DISK_FULL,
        UNKNOWN
    }

}