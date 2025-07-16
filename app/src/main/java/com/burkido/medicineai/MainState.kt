package com.burkido.medicineai

import com.burkido.medicineai.navigation.AuthGraph
import com.burkido.medicineai.navigation.HomeGraph
import com.burkido.medicineai.navigation.OnboardingGraph
import com.burkido.medicineai.navigation.PaywallGraph
import kotlin.reflect.KClass

data class MainState(
    val startDestination: String = "",
    val isCheckingAuth: Boolean = true,
    val paywallScreenCode: String = "MAIN"
)

fun String.toKClassRoute(): KClass<*> {
    return when (this) {
        "ONBOARDING" -> OnboardingGraph::class
        "LOGIN" -> AuthGraph::class
        "HOME" -> HomeGraph::class
        "PAYWALL" -> PaywallGraph::class
        else -> OnboardingGraph::class
    }
}