package com.example.demo.domain.promotion.model

import java.util.UUID

@JvmInline
value class PromotionId(
    val value: String
) {
    
    init {
        require(value.isNotBlank()) { "PromotionId cannot be blank" }
    }
    
    companion object {
        fun generate(): PromotionId = PromotionId(UUID.randomUUID().toString())
        
        fun of(value: String): PromotionId {
            require(value.isNotBlank()) { "PromotionId cannot be blank" }
            return PromotionId(value)
        }
    }
    
    override fun toString(): String = value
}
