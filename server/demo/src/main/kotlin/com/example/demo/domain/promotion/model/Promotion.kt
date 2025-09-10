package com.example.demo.domain.promotion.model

import com.example.demo.domain.common.valueobject.Money
import com.example.demo.domain.promotion.valueobject.*
import java.time.LocalDateTime

data class Promotion(
    val id: PromotionId,
    val name: String,
    val description: String,
    val type: PromotionType,
    val discountPolicy: DiscountPolicy,
    val conditions: List<PromotionCondition>,
    val priority: Priority,
    val isActive: Boolean,
    val validFrom: LocalDateTime,
    val validTo: LocalDateTime,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    
    init {
        require(name.isNotBlank()) { "Promotion name cannot be blank" }
        require(description.isNotBlank()) { "Promotion description cannot be blank" }
        require(validFrom.isBefore(validTo)) { "Valid from must be before valid to" }
    }
    
    fun isCurrentlyValid(): Boolean {
        val now = LocalDateTime.now()
        return isActive && now.isAfter(validFrom) && now.isBefore(validTo)
    }
    
    fun isApplicable(context: PromotionContext): Boolean {
        if (!isCurrentlyValid()) return false
        
        return conditions.all { condition ->
            condition.isSatisfied(context)
        }
    }
    
    fun calculateDiscount(originalAmount: Money, context: PromotionContext): Money {
        if (!isApplicable(context)) {
            return Money.zero()
        }
        
        return discountPolicy.calculateDiscount(originalAmount)
    }
    
    fun getSummary(): String {
        val conditionDescriptions = conditions.map { it.getDescription() }
        val conditionText = if (conditionDescriptions.isEmpty()) {
            "조건 없음"
        } else {
            conditionDescriptions.joinToString(", ")
        }
        
        return "${name}: ${discountPolicy.getDescription()} (${conditionText})"
    }
    
    fun activate(): Promotion {
        return copy(isActive = true, updatedAt = LocalDateTime.now())
    }
    
    fun deactivate(): Promotion {
        return copy(isActive = false, updatedAt = LocalDateTime.now())
    }
    
    fun update(
        name: String? = null,
        description: String? = null,
        discountPolicy: DiscountPolicy? = null,
        conditions: List<PromotionCondition>? = null,
        priority: Priority? = null,
        validFrom: LocalDateTime? = null,
        validTo: LocalDateTime? = null
    ): Promotion {
        return copy(
            name = name ?: this.name,
            description = description ?: this.description,
            discountPolicy = discountPolicy ?: this.discountPolicy,
            conditions = conditions ?: this.conditions,
            priority = priority ?: this.priority,
            validFrom = validFrom ?: this.validFrom,
            validTo = validTo ?: this.validTo,
            updatedAt = LocalDateTime.now()
        )
    }
}
