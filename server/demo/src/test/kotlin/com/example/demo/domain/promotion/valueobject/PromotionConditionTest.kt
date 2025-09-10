package com.example.demo.domain.promotion.valueobject

import com.example.demo.domain.common.valueobject.Money
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import java.time.LocalDateTime
import java.math.BigDecimal

class PromotionConditionTest {
    
    @Test
    fun `MinimumOrderAmountCondition 조건 만족 테스트`() {
        // Given
        val minimumAmount = Money.of(50000L)
        val condition = MinimumOrderAmountCondition(minimumAmount)
        val context = PromotionContext(
            cartTotal = Money.of(60000L),
            cartItems = emptyList()
        )
        
        // When
        val isSatisfied = condition.isSatisfied(context)
        
        // Then
        assertTrue(isSatisfied)
        assertEquals("최소 주문 금액 50000원 이상", condition.getDescription())
    }
    
    @Test
    fun `MinimumOrderAmountCondition 조건 불만족 테스트`() {
        // Given
        val minimumAmount = Money.of(50000L)
        val condition = MinimumOrderAmountCondition(minimumAmount)
        val context = PromotionContext(
            cartTotal = Money.of(30000L),
            cartItems = emptyList()
        )
        
        // When
        val isSatisfied = condition.isSatisfied(context)
        
        // Then
        assertFalse(isSatisfied)
    }
    
    @Test
    fun `CategoryCondition 조건 만족 테스트`() {
        // Given
        val categoryId = "electronics"
        val condition = CategoryCondition(categoryId)
        val context = PromotionContext(
            cartTotal = Money.of(10000L),
            cartItems = listOf(
                CartItemContext(
                    product = ProductContext(
                        id = "product1",
                        name = "Laptop",
                        categoryId = "electronics",
                        brandId = "brand1",
                        price = Money.of(10000L)
                    ),
                    quantity = 1,
                    totalPrice = Money.of(10000L)
                )
            )
        )
        
        // When
        val isSatisfied = condition.isSatisfied(context)
        
        // Then
        assertTrue(isSatisfied)
        assertEquals("카테고리 electronics 상품 포함", condition.getDescription())
    }
    
    @Test
    fun `CategoryCondition 조건 불만족 테스트`() {
        // Given
        val categoryId = "electronics"
        val condition = CategoryCondition(categoryId)
        val context = PromotionContext(
            cartTotal = Money.of(10000L),
            cartItems = listOf(
                CartItemContext(
                    product = ProductContext(
                        id = "product1",
                        name = "Book",
                        categoryId = "books",
                        brandId = "brand1",
                        price = Money.of(10000L)
                    ),
                    quantity = 1,
                    totalPrice = Money.of(10000L)
                )
            )
        )
        
        // When
        val isSatisfied = condition.isSatisfied(context)
        
        // Then
        assertFalse(isSatisfied)
    }
    
    @Test
    fun `UserTypeCondition 조건 만족 테스트`() {
        // Given
        val userType = "VIP"
        val condition = UserTypeCondition(userType)
        val context = PromotionContext(
            cartTotal = Money.of(10000L),
            cartItems = emptyList(),
            userType = "VIP"
        )
        
        // When
        val isSatisfied = condition.isSatisfied(context)
        
        // Then
        assertTrue(isSatisfied)
        assertEquals("사용자 타입 VIP", condition.getDescription())
    }
    
    @Test
    fun `PaymentMethodCondition 조건 만족 테스트`() {
        // Given
        val paymentMethod = "CARD"
        val condition = PaymentMethodCondition(paymentMethod)
        val context = PromotionContext(
            cartTotal = Money.of(10000L),
            cartItems = emptyList(),
            paymentMethod = "CARD"
        )
        
        // When
        val isSatisfied = condition.isSatisfied(context)
        
        // Then
        assertTrue(isSatisfied)
        assertEquals("결제 수단 CARD", condition.getDescription())
    }
    
    @Test
    fun `TimeRangeCondition 조건 만족 테스트`() {
        // Given
        val condition = TimeRangeCondition(9, 18)
        val context = PromotionContext(
            cartTotal = Money.of(10000L),
            cartItems = emptyList(),
            currentTime = LocalDateTime.of(2024, 1, 1, 14, 0) // 오후 2시
        )
        
        // When
        val isSatisfied = condition.isSatisfied(context)
        
        // Then
        assertTrue(isSatisfied)
        assertEquals("시간대 9:00 - 18:00", condition.getDescription())
    }
    
    @Test
    fun `TimeRangeCondition 조건 불만족 테스트`() {
        // Given
        val condition = TimeRangeCondition(9, 18)
        val context = PromotionContext(
            cartTotal = Money.of(10000L),
            cartItems = emptyList(),
            currentTime = LocalDateTime.of(2024, 1, 1, 20, 0) // 오후 8시
        )
        
        // When
        val isSatisfied = condition.isSatisfied(context)
        
        // Then
        assertFalse(isSatisfied)
    }
    
    @Test
    fun `TimeRangeCondition 자정을 넘나드는 시간대 테스트`() {
        // Given
        val condition = TimeRangeCondition(22, 6) // 밤 10시부터 새벽 6시까지
        val context = PromotionContext(
            cartTotal = Money.of(10000L),
            cartItems = emptyList(),
            currentTime = LocalDateTime.of(2024, 1, 1, 2, 0) // 새벽 2시
        )
        
        // When
        val isSatisfied = condition.isSatisfied(context)
        
        // Then
        assertTrue(isSatisfied)
    }
    
    @Test
    fun `유효하지 않은 값으로 조건 생성 시 예외 발생`() {
        // When & Then
        assertThrows<IllegalArgumentException> {
            MinimumOrderAmountCondition(Money.of(0L))
        }
        
        assertThrows<IllegalArgumentException> {
            CategoryCondition("")
        }
        
        assertThrows<IllegalArgumentException> {
            BrandCondition("   ")
        }
        
        assertThrows<IllegalArgumentException> {
            UserTypeCondition("")
        }
        
        assertThrows<IllegalArgumentException> {
            PaymentMethodCondition("")
        }
        
        assertThrows<IllegalArgumentException> {
            TimeRangeCondition(-1, 12)
        }
        
        assertThrows<IllegalArgumentException> {
            TimeRangeCondition(9, 24)
        }
    }
}
