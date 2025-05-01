package com.burkido.chat.presentation.type

enum class MessageType {
    SYSTEM,
    ASSISTANT,
    USER;

    companion object {
        fun from(role: String): MessageType {
            return when (role) {
                "system" -> SYSTEM
                "assistant" -> ASSISTANT
                "user" -> USER
                else -> throw IllegalArgumentException("Unknown role: $role")
            }
        }
    }
}