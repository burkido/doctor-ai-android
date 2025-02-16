package com.burkido.core.network

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val medicineAIDispatcher: MedicineAIDispatchers)

enum class MedicineAIDispatchers {
    Default,
    IO,
}