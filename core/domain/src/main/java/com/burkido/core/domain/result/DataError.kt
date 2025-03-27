package com.burkido.core.domain.result

/**
 * Represents different types of data errors that can occur in the application.
 */
sealed interface DataError : Error {

    /**
     * Network-related errors, ordered by their HTTP status code representation.
     */
    enum class Network : DataError {
        UNAUTHORIZED,             // 401
        NOT_FOUND,                // 404
        REQUEST_TIMEOUT,          // 408
        CONFLICT,                 // 409
        GONE,                     // 410
        PAYLOAD_TOO_LARGE,        // 413
        UNPROCESSABLE_ENTITY,     // 422
        TOO_MANY_REQUESTS,        // 429
        SERVER_ERROR,             // 500
        NO_INTERNET_CONNECTION,   // Custom error
        SERIALIZATION,            // Custom error
        UNKNOWN                   // Custom error
    }

    /**
     * Local errors related to the device's storage.
     */
    enum class Local : DataError {
        DISK_FULL,
        UNKNOWN
    }

}
