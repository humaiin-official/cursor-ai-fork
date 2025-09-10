package com.example.demo.domain.promotion.valueobject

import com.example.demo.domain.common.valueobject.Money
import java.math.BigDecimal

sealed class PromotionCondition {
    abstract fun isSatisfied(context: PromotionContext): Boolean
    abstract fun getDescription(): String
}

data class MinimumOrderAmountCondition(
    val minimumAmount: Money
) : PromotionCondition() {
    
    init {
        require(minimumAmount.amount > BigDecimal.ZERO) { "Minimum amount must be positive" }
    }
    
    override fun isSatisfied(context: PromotionContext): Boolean {
        return context.cartTotal.amount >= minimumAmount.amount
    }
    
    override fun getDescription(): String = "최소 주문 금액 ${minimumAmount.amount}원 이상"
}

data class CategoryCondition(
    val categoryId: String
) : PromotionCondition() {
    
    init {
        require(categoryId.isNotBlank()) { "Category ID cannot be blank" }
    }
    
    override fun isSatisfied(context: PromotionContext): Boolean {
        return context.cartItems.any { it.product.categoryId == categoryId }
    }
    
    override fun getDescription(): String = "카테고리 ${categoryId} 상품 포함"
}

data class BrandCondition(
    val brandId: String
) : PromotionCondition() {
    
    init {
        require(brandId.isNotBlank()) { "Brand ID cannot be blank" }
    }
    
    override fun isSatisfied(context: PromotionContext): Boolean {
        return context.cartItems.any { it.product.brandId == brandId }
    }
    
    override fun getDescription(): String = "브랜드 ${brandId} 상품 포함"
}

data class UserTypeCondition(
    val userType: String
) : PromotionCondition() {
    
    init {
        require(userType.isNotBlank()) { "User type cannot be blank" }
    }
    
    override fun isSatisfied(context: PromotionContext): Boolean {
        return context.userType == userType
    }
    
    override fun getDescription(): String = "사용자 타입 ${userType}"
}

data class PaymentMethodCondition(
    val paymentMethod: String
) : PromotionCondition() {
    
    init {
        require(paymentMethod.isNotBlank()) { "Payment method cannot be blank" }
    }
    
    override fun isSatisfied(context: PromotionContext): Boolean {
        return context.paymentMethod == paymentMethod
    }
    
    override fun getDescription(): String = "결제 수단 ${paymentMethod}"
}

data class TimeRangeCondition(
    val startHour: Int,
    val endHour: Int
) : PromotionCondition() {
    
    init {
        require(startHour in 0..23) { "Start hour must be between 0 and 23" }
        require(endHour in 0..23) { "End hour must be between 0 and 23" }
    }
    
    override fun isSatisfied(context: PromotionContext): Boolean {
        val currentHour = context.currentTime.hour
        return if (startHour <= endHour) {
            currentHour in startHour..endHour
        } else {
            currentHour >= startHour || currentHour <= endHour
        }
    }
    
    override fun getDescription(): String = "시간대 ${startHour}:00 - ${endHour}:00"
}

// 프로모션 조건 평가를 위한 컨텍스트
data class PromotionContext(
    val cartTotal: Money,
    val cartItems: List<CartItemContext>,
    val userType: String? = null,
    val paymentMethod: String? = null,
    val currentTime: java.time.LocalDateTime = java.time.LocalDateTime.now()
)

data class CartItemContext(
    val product: ProductContext,
    val quantity: Int,
    val totalPrice: Money
)

data class ProductContext(
    val id: String,
    val name: String,
    val categoryId: String,
    val brandId: String,
    val price: Money
)
