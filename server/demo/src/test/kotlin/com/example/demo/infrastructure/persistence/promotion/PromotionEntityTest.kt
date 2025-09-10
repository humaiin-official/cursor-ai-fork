package com.example.demo.infrastructure.persistence.promotion

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import java.time.LocalDateTime

class PromotionEntityTest {
    
    private fun createTestPromotionEntity(
        promotionId: String = "test-promotion-1",
        name: String = "Test Promotion",
        type: String = "PERCENTAGE_DISCOUNT",
        priority: Int = 3,
        isActive: Boolean = true,
        validFrom: LocalDateTime = LocalDateTime.now().minusDays(1),
        validTo: LocalDateTime = LocalDateTime.now().plusDays(1)
    ): PromotionEntity {
        return PromotionEntity.create(
            promotionId = promotionId,
            name = name,
            description = "Test Description",
            type = type,
            discountPolicy = """{"type":"PercentageDiscount","percentage":10}""",
            conditions = """[{"type":"MinimumOrderAmountCondition","minimumAmount":10000}]""",
            priority = priority,
            isActive = isActive,
            validFrom = validFrom,
            validTo = validTo
        )
    }
    
    @Test
    fun `PromotionEntity 생성 성공`() {
        // When
        val promotion = createTestPromotionEntity()
        
        // Then
        assertEquals("test-promotion-1", promotion.promotionId)
        assertEquals("Test Promotion", promotion.name)
        assertEquals("PERCENTAGE_DISCOUNT", promotion.type)
        assertEquals(3, promotion.priority)
        assertTrue(promotion.isActive)
    }
    
    @Test
    fun `PromotionEntity isCurrentlyValid 현재 유효한 프로모션 테스트`() {
        // Given
        val promotion = createTestPromotionEntity()
        
        // When
        val isValid = promotion.isCurrentlyValid()
        
        // Then
        assertTrue(isValid)
    }
    
    @Test
    fun `PromotionEntity isCurrentlyValid 비활성 프로모션 테스트`() {
        // Given
        val promotion = createTestPromotionEntity(isActive = false)
        
        // When
        val isValid = promotion.isCurrentlyValid()
        
        // Then
        assertFalse(isValid)
    }
    
    @Test
    fun `PromotionEntity isCurrentlyValid 만료된 프로모션 테스트`() {
        // Given
        val promotion = createTestPromotionEntity(
            validFrom = LocalDateTime.now().minusDays(2),
            validTo = LocalDateTime.now().minusDays(1)
        )
        
        // When
        val isValid = promotion.isCurrentlyValid()
        
        // Then
        assertFalse(isValid)
    }
    
    @Test
    fun `PromotionEntity isPromotionActive 활성화된 프로모션 테스트`() {
        // Given
        val promotion = createTestPromotionEntity(isActive = true)
        
        // When
        val isActive = promotion.isPromotionActive()
        
        // Then
        assertTrue(isActive)
    }
    
    @Test
    fun `PromotionEntity isPromotionActive 비활성화된 프로모션 테스트`() {
        // Given
        val promotion = createTestPromotionEntity(isActive = false)
        
        // When
        val isActive = promotion.isPromotionActive()
        
        // Then
        assertFalse(isActive)
    }
    
    @Test
    fun `PromotionEntity isValid 유효한 프로모션 테스트`() {
        // Given
        val promotion = createTestPromotionEntity()
        
        // When
        val isValid = promotion.isValid()
        
        // Then
        assertTrue(isValid)
    }
    
    @Test
    fun `PromotionEntity activate 프로모션 활성화 테스트`() {
        // Given
        val promotion = createTestPromotionEntity(isActive = false)
        
        // When
        val activatedPromotion = promotion.activate()
        
        // Then
        assertTrue(activatedPromotion.isActive)
        assertTrue(activatedPromotion.updatedAt.isAfter(promotion.updatedAt))
    }
    
    @Test
    fun `PromotionEntity deactivate 프로모션 비활성화 테스트`() {
        // Given
        val promotion = createTestPromotionEntity(isActive = true)
        
        // When
        val deactivatedPromotion = promotion.deactivate()
        
        // Then
        assertFalse(deactivatedPromotion.isActive)
        assertTrue(deactivatedPromotion.updatedAt.isAfter(promotion.updatedAt))
    }
    
    @Test
    fun `PromotionEntity update 프로모션 업데이트 테스트`() {
        // Given
        val promotion = createTestPromotionEntity()
        val newName = "Updated Promotion"
        val newDescription = "Updated Description"
        val newPriority = 5
        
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
    
    @Test
    fun `PromotionEntity createExisting 기존 프로모션 생성 테스트`() {
        // Given
        val now = LocalDateTime.now()
        val id = 1L
        val promotionId = "existing-promotion"
        val name = "Existing Promotion"
        
        // When
        val promotion = PromotionEntity.createExisting(
            id = id,
            promotionId = promotionId,
            name = name,
            description = "Existing Description",
            type = "FIXED_AMOUNT_DISCOUNT",
            discountPolicy = """{"type":"FixedAmountDiscount","amount":5000}""",
            conditions = """[]""",
            priority = 2,
            isActive = true,
            validFrom = now.minusDays(1),
            validTo = now.plusDays(1),
            createdAt = now.minusDays(1),
            updatedAt = now
        )
        
        // Then
        assertEquals(id, promotion.id)
        assertEquals(promotionId, promotion.promotionId)
        assertEquals(name, promotion.name)
        assertEquals("FIXED_AMOUNT_DISCOUNT", promotion.type)
        assertEquals(2, promotion.priority)
        assertTrue(promotion.isActive)
    }
    
    @Test
    fun `PromotionEntity toString 테스트`() {
        // Given
        val promotion = createTestPromotionEntity()
        
        // When
        val stringRepresentation = promotion.toString()
        
        // Then
        assertTrue(stringRepresentation.contains("test-promotion-1"))
        assertTrue(stringRepresentation.contains("Test Promotion"))
        assertTrue(stringRepresentation.contains("PERCENTAGE_DISCOUNT"))
    }
}
