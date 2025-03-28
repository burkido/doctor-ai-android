package com.burkido.core.domain.result

sealed class DataError : Error {

    sealed class Network : DataError() {
        data object NoInternetConnection : Network()
        data class Server(val message: String) : Network()
        data object Unknown : Network()
    }

    sealed class Local : DataError() {
        data object DiskFull : Local()
        data object Unknown : Local()
    }
}