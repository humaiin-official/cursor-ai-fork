package com.example.demo.domain.promotion.valueobject

enum class Priority(val value: Int) {
    LOWEST(1),
    LOW(2),
    MEDIUM(3),
    HIGH(4),
    HIGHEST(5);
    
    companion object {
        fun fromValue(value: Int): Priority {
            return values().find { it.value == value }
                ?: throw IllegalArgumentException("Invalid priority value: $value")
        }
    }
}
