package com.burkido.medicineai

import com.burkido.medicineai.navigation.AuthGraph
import com.burkido.medicineai.navigation.HomeGraph
import com.burkido.medicineai.navigation.OnboardingGraph
import kotlin.reflect.KClass

data class MainState(
    val startDestination: String = "",
    val isCheckingAuth: Boolean = false
)

fun String.toKClassRoute(): KClass<*> {
    return when (this) {
        "onboarding" -> OnboardingGraph::class
        "login" -> AuthGraph::class
        "home" -> HomeGraph::class
        else -> OnboardingGraph::class
    }
}