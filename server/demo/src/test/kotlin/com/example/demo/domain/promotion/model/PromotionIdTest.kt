package com.example.demo.domain.promotion.model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class PromotionIdTest {
    
    @Test
    fun `PromotionId 생성 성공`() {
        // Given
        val value = "test-promotion-id"
        
        // When
        val promotionId = PromotionId.of(value)
        
        // Then
        assertEquals(value, promotionId.value)
    }
    
    @Test
    fun `빈 문자열로 PromotionId 생성 시 예외 발생`() {
        // When & Then
        assertThrows<IllegalArgumentException> {
            PromotionId.of("")
        }
    }
    
    @Test
    fun `공백 문자열로 PromotionId 생성 시 예외 발생`() {
        // When & Then
        assertThrows<IllegalArgumentException> {
            PromotionId.of("   ")
        }
    }
    
    @Test
    fun `PromotionId generate 호출 시 유니크한 ID 생성`() {
        // When
        val id1 = PromotionId.generate()
        val id2 = PromotionId.generate()
        
        // Then
        assertNotEquals(id1.value, id2.value)
    }
    
    @Test
    fun `동일한 값으로 생성된 PromotionId는 같다`() {
        // Given
        val value = "same-id"
        
        // When
        val id1 = PromotionId.of(value)
        val id2 = PromotionId.of(value)
        
        // Then
        assertEquals(id1, id2)
    }
}
