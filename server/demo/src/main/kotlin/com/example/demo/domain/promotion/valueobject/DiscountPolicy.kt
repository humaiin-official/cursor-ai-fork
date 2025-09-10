package com.example.demo.domain.promotion.valueobject

import com.example.demo.domain.common.valueobject.Money
import java.math.BigDecimal

sealed class DiscountPolicy {
    abstract fun calculateDiscount(originalAmount: Money): Money
    abstract fun getDescription(): String
}

data class PercentageDiscount(
    val percentage: Int
) : DiscountPolicy() {
    
    init {
        require(percentage in 1..100) { "Percentage must be between 1 and 100" }
    }
    
    override fun calculateDiscount(originalAmount: Money): Money {
        val discountAmount = (originalAmount.amount * BigDecimal(percentage)) / BigDecimal(100)
        return Money(discountAmount)
    }
    
    override fun getDescription(): String = "${percentage}% 할인"
}

data class FixedAmountDiscount(
    val amount: Money
) : DiscountPolicy() {
    
    init {
        require(amount.amount > BigDecimal.ZERO) { "Fixed amount must be positive" }
    }
    
    override fun calculateDiscount(originalAmount: Money): Money {
        return if (amount.amount >= originalAmount.amount) {
            originalAmount
        } else {
            amount
        }
    }
    
    override fun getDescription(): String = "${amount.amount}원 할인"
}

data class BuyXGetYDiscount(
    val buyQuantity: Int,
    val getQuantity: Int,
    val discountPercentage: Int = 100
) : DiscountPolicy() {
    
    init {
        require(buyQuantity > 0) { "Buy quantity must be positive" }
        require(getQuantity > 0) { "Get quantity must be positive" }
        require(discountPercentage in 1..100) { "Discount percentage must be between 1 and 100" }
    }
    
    override fun calculateDiscount(originalAmount: Money): Money {
        // 이 정책은 수량 기반이므로 단순 금액 계산으로는 처리할 수 없음
        // 실제로는 CartItem의 수량을 고려해야 함
        return Money(BigDecimal.ZERO)
    }
    
    override fun getDescription(): String = "${buyQuantity}개 구매시 ${getQuantity}개 ${discountPercentage}% 할인"
}

object FreeShipping : DiscountPolicy() {
    
    override fun calculateDiscount(originalAmount: Money): Money {
        // 무료 배송은 배송비를 0으로 만드는 정책
        // 실제로는 배송비를 별도로 관리해야 함
        return Money(BigDecimal.ZERO)
    }
    
    override fun getDescription(): String = "무료 배송"
}
