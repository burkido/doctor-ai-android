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
        "ONBOARDING" -> OnboardingGraph::class
        "LOGIN" -> AuthGraph::class
        "HOME" -> HomeGraph::class
        else -> OnboardingGraph::class
    }
}