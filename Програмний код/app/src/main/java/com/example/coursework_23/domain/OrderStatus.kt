package com.example.coursework_23.domain

enum class OrderStatus(val code: String, val labelUk: String) {
    NEW("NEW", "Нове"),
    PREPARING("PREPARING", "Готується"),
    DELIVERING("DELIVERING", "У дорозі"),
    DELIVERED("DELIVERED", "Доставлено"),
    CANCELLED("CANCELLED", "Скасовано");

    fun nextActiveStatus(): OrderStatus? = when (this) {
        NEW -> PREPARING
        PREPARING -> DELIVERING
        DELIVERING -> DELIVERED
        DELIVERED, CANCELLED -> null
    }

    fun canBeCancelled(): Boolean = this == NEW || this == PREPARING

    fun isActive(): Boolean = this == NEW || this == PREPARING || this == DELIVERING

    companion object {
        fun fromCode(code: String): OrderStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NEW
    }
}
