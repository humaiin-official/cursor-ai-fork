package com.example.demo.infrastructure.persistence.promotion

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import java.math.BigDecimal
import java.time.LocalDateTime

class AppliedPromotionEntityTest {
    
    private fun createTestAppliedPromotionEntity(
        cartId: String = "test-cart-1",
        promotionId: String = "test-promotion-1",
        discountAmount: BigDecimal = BigDecimal("1000")
    ): AppliedPromotionEntity {
        return AppliedPromotionEntity.create(
            cartId = cartId,
            promotionId = promotionId,
            discountAmount = discountAmount
        )
    }
    
    @Test
    fun `AppliedPromotionEntity 생성 성공`() {
        // When
        val appliedPromotion = createTestAppliedPromotionEntity()
        
        // Then
        assertEquals("test-cart-1", appliedPromotion.cartId)
        assertEquals("test-promotion-1", appliedPromotion.promotionId)
        assertEquals(BigDecimal("1000"), appliedPromotion.discountAmount)
        assertTrue(appliedPromotion.appliedAt.isBefore(LocalDateTime.now().plusSeconds(1)))
    }
    
    @Test
    fun `AppliedPromotionEntity isValid 유효한 엔티티 테스트`() {
        // Given
        val appliedPromotion = createTestAppliedPromotionEntity()
        
        // When
        val isValid = appliedPromotion.isValid()
        
        // Then
        assertTrue(isValid)
    }
    
    @Test
    fun `AppliedPromotionEntity hasDiscount 할인 금액이 있는 경우 테스트`() {
        // Given
        val appliedPromotion = createTestAppliedPromotionEntity(discountAmount = BigDecimal("1000"))
        
        // When
        val hasDiscount = appliedPromotion.hasDiscount()
        
        // Then
        assertTrue(hasDiscount)
    }
    
    @Test
    fun `AppliedPromotionEntity hasDiscount 할인 금액이 0인 경우 테스트`() {
        // Given
        val appliedPromotion = createTestAppliedPromotionEntity(discountAmount = BigDecimal.ZERO)
        
        // When
        val hasDiscount = appliedPromotion.hasDiscount()
        
        // Then
        assertFalse(hasDiscount)
    }
    
    @Test
    fun `AppliedPromotionEntity isNoDiscount 할인 금액이 0인 경우 테스트`() {
        // Given
        val appliedPromotion = createTestAppliedPromotionEntity(discountAmount = BigDecimal.ZERO)
        
        // When
        val isNoDiscount = appliedPromotion.isNoDiscount()
        
        // Then
        assertTrue(isNoDiscount)
    }
    
    @Test
    fun `AppliedPromotionEntity isNoDiscount 할인 금액이 있는 경우 테스트`() {
        // Given
        val appliedPromotion = createTestAppliedPromotionEntity(discountAmount = BigDecimal("1000"))
        
        // When
        val isNoDiscount = appliedPromotion.isNoDiscount()
        
        // Then
        assertFalse(isNoDiscount)
    }
    
    @Test
    fun `AppliedPromotionEntity createExisting 기존 엔티티 생성 테스트`() {
        // Given
        val now = LocalDateTime.now()
        val id = 1L
        val cartId = "existing-cart"
        val promotionId = "existing-promotion"
        val discountAmount = BigDecimal("2000")
        
        // When
        val appliedPromotion = AppliedPromotionEntity.createExisting(
            id = id,
            cartId = cartId,
            promotionId = promotionId,
            appliedAt = now,
            discountAmount = discountAmount
        )
        
        // Then
        assertEquals(id, appliedPromotion.id)
        assertEquals(cartId, appliedPromotion.cartId)
        assertEquals(promotionId, appliedPromotion.promotionId)
        assertEquals(discountAmount, appliedPromotion.discountAmount)
        assertEquals(now, appliedPromotion.appliedAt)
    }
    
    @Test
    fun `AppliedPromotionEntity toString 테스트`() {
        // Given
        val appliedPromotion = createTestAppliedPromotionEntity()
        
        // When
        val stringRepresentation = appliedPromotion.toString()
        
        // Then
        assertTrue(stringRepresentation.contains("test-cart-1"))
        assertTrue(stringRepresentation.contains("test-promotion-1"))
        assertTrue(stringRepresentation.contains("1000"))
    }
    
    @Test
    fun `AppliedPromotionEntity 음수 할인 금액 테스트`() {
        // Given
        val appliedPromotion = createTestAppliedPromotionEntity(discountAmount = BigDecimal("-1000"))
        
        // When
        val isValid = appliedPromotion.isValid()
        
        // Then
        assertFalse(isValid)
    }
    
    @Test
    fun `AppliedPromotionEntity 빈 문자열 테스트`() {
        // Given
        val appliedPromotion = AppliedPromotionEntity.create(
            cartId = "",
            promotionId = "",
            discountAmount = BigDecimal("1000")
        )
        
        // When
        val isValid = appliedPromotion.isValid()
        
        // Then
        assertFalse(isValid)
    }
}
