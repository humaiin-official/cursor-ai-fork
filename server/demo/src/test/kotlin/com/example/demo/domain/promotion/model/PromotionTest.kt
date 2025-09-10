package com.example.demo.domain.promotion.model

import com.example.demo.domain.common.valueobject.Money
import com.example.demo.domain.promotion.valueobject.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import java.time.LocalDateTime

class PromotionTest {
    
    private fun createTestPromotion(
        isActive: Boolean = true,
        validFrom: LocalDateTime = LocalDateTime.now().minusDays(1),
        validTo: LocalDateTime = LocalDateTime.now().plusDays(1),
        conditions: List<PromotionCondition> = emptyList()
    ): Promotion {
        return Promotion(
            id = PromotionId.generate(),
            name = "Test Promotion",
            description = "Test Description",
            type = PromotionType.PERCENTAGE_DISCOUNT,
            discountPolicy = PercentageDiscount(10),
            conditions = conditions,
            priority = Priority.MEDIUM,
            isActive = isActive,
            validFrom = validFrom,
            validTo = validTo
        )
    }
    
    private fun createTestContext(
        cartTotal: Money = Money.of(10000L),
        userType: String? = null,
        paymentMethod: String? = null
    ): PromotionContext {
        return PromotionContext(
            cartTotal = cartTotal,
            cartItems = emptyList(),
            userType = userType,
            paymentMethod = paymentMethod
        )
    }
    
    @Test
    fun `Promotion 생성 성공`() {
        // When
        val promotion = createTestPromotion()
        
        // Then
        assertEquals("Test Promotion", promotion.name)
        assertEquals("Test Description", promotion.description)
        assertEquals(PromotionType.PERCENTAGE_DISCOUNT, promotion.type)
        assertEquals(Priority.MEDIUM, promotion.priority)
        assertTrue(promotion.isActive)
    }
    
    @Test
    fun `Promotion 생성 시 유효하지 않은 값으로 예외 발생`() {
        // When & Then
        assertThrows<IllegalArgumentException> {
            Promotion(
                id = PromotionId.generate(),
                name = "",
                description = "Test Description",
                type = PromotionType.PERCENTAGE_DISCOUNT,
                discountPolicy = PercentageDiscount(10),
                conditions = emptyList(),
                priority = Priority.MEDIUM,
                isActive = true,
                validFrom = LocalDateTime.now().plusDays(1),
                validTo = LocalDateTime.now()
            )
        }
    }
    
    @Test
    fun `isCurrentlyValid 현재 유효한 프로모션 테스트`() {
        // Given
        val promotion = createTestPromotion()
        
        // When
        val isValid = promotion.isCurrentlyValid()
        
        // Then
        assertTrue(isValid)
    }
    
    @Test
    fun `isCurrentlyValid 비활성 프로모션 테스트`() {
        // Given
        val promotion = createTestPromotion(isActive = false)
        
        // When
        val isValid = promotion.isCurrentlyValid()
        
        // Then
        assertFalse(isValid)
    }
    
    @Test
    fun `isCurrentlyValid 만료된 프로모션 테스트`() {
        // Given
        val promotion = createTestPromotion(
            validFrom = LocalDateTime.now().minusDays(2),
            validTo = LocalDateTime.now().minusDays(1)
        )
        
        // When
        val isValid = promotion.isCurrentlyValid()
        
        // Then
        assertFalse(isValid)
    }
    
    @Test
    fun `isApplicable 조건 없는 프로모션 적용 가능 테스트`() {
        // Given
        val promotion = createTestPromotion()
        val context = createTestContext()
        
        // When
        val isApplicable = promotion.isApplicable(context)
        
        // Then
        assertTrue(isApplicable)
    }
    
    @Test
    fun `isApplicable 조건 있는 프로모션 적용 가능 테스트`() {
        // Given
        val promotion = createTestPromotion(
            conditions = listOf(
                MinimumOrderAmountCondition(Money.of(5000L))
            )
        )
        val context = createTestContext(cartTotal = Money.of(10000L))
        
        // When
        val isApplicable = promotion.isApplicable(context)
        
        // Then
        assertTrue(isApplicable)
    }
    
    @Test
    fun `isApplicable 조건 불만족 프로모션 적용 불가 테스트`() {
        // Given
        val promotion = createTestPromotion(
            conditions = listOf(
                MinimumOrderAmountCondition(Money.of(50000L))
            )
        )
        val context = createTestContext(cartTotal = Money.of(10000L))
        
        // When
        val isApplicable = promotion.isApplicable(context)
        
        // Then
        assertFalse(isApplicable)
    }
    
    @Test
    fun `calculateDiscount 적용 가능한 프로모션 할인 계산 테스트`() {
        // Given
        val promotion = createTestPromotion()
        val context = createTestContext()
        val originalAmount = Money.of(10000L)
        val expectedDiscount = Money.of(1000L) // 10%
        
        // When
        val actualDiscount = promotion.calculateDiscount(originalAmount, context)
        
        // Then
        assertEquals(expectedDiscount, actualDiscount)
    }
    
    @Test
    fun `calculateDiscount 적용 불가능한 프로모션 할인 계산 테스트`() {
        // Given
        val promotion = createTestPromotion(
            conditions = listOf(
                MinimumOrderAmountCondition(Money.of(50000L))
            )
        )
        val context = createTestContext(cartTotal = Money.of(10000L))
        val originalAmount = Money.of(10000L)
        
        // When
        val actualDiscount = promotion.calculateDiscount(originalAmount, context)
        
        // Then
        assertEquals(Money.zero(), actualDiscount)
    }
    
    @Test
    fun `getSummary 프로모션 요약 정보 테스트`() {
        // Given
        val promotion = createTestPromotion(
            conditions = listOf(
                MinimumOrderAmountCondition(Money.of(5000L))
            )
        )
        
        // When
        val summary = promotion.getSummary()
        
        // Then
        assertTrue(summary.contains("Test Promotion"))
        assertTrue(summary.contains("10% 할인"))
        assertTrue(summary.contains("최소 주문 금액 5000원 이상"))
    }
    
    @Test
    fun `activate 프로모션 활성화 테스트`() {
        // Given
        val promotion = createTestPromotion(isActive = false)
        
        // When
        val activatedPromotion = promotion.activate()
        
        // Then
        assertTrue(activatedPromotion.isActive)
    }
    
    @Test
    fun `deactivate 프로모션 비활성화 테스트`() {
        // Given
        val promotion = createTestPromotion(isActive = true)
        
        // When
        val deactivatedPromotion = promotion.deactivate()
        
        // Then
        assertFalse(deactivatedPromotion.isActive)
    }
    
    @Test
    fun `update 프로모션 업데이트 테스트`() {
        // Given
        val promotion = createTestPromotion()
        val newName = "Updated Promotion"
        val newDescription = "Updated Description"
        val newPriority = Priority.HIGH
        
        // When
        val updatedPromotion = promotion.update(
            name = newName,
            description = newDescription,
            priority = newPriority
        )
        
        // Then
        assertEquals(newName, updatedPromotion.name)
        assertEquals(newDescription, updatedPromotion.description)
        assertEquals(newPriority, updatedPromotion.priority)
        assertTrue(updatedPromotion.updatedAt.isAfter(promotion.updatedAt))
    }
}
