package com.burkido.core.common.dispatchers

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val medicineAIDispatcher: MedicineAIDispatchers)

enum class MedicineAIDispatchers {
    IO,
    DEFAULT,
}