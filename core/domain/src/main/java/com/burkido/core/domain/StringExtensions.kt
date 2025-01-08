package com.burkido.core.domain

fun String?.orFallback(defaultValue: String): String = this ?: defaultValue
