package com.example.demo.domain.promotion.valueobject

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class PriorityTest {
    
    @Test
    fun `Priority 값 확인`() {
        // Then
        assertEquals(1, Priority.LOWEST.value)
        assertEquals(2, Priority.LOW.value)
        assertEquals(3, Priority.MEDIUM.value)
        assertEquals(4, Priority.HIGH.value)
        assertEquals(5, Priority.HIGHEST.value)
    }
    
    @Test
    fun `유효한 값으로 Priority 생성 성공`() {
        // When & Then
        assertEquals(Priority.LOWEST, Priority.fromValue(1))
        assertEquals(Priority.LOW, Priority.fromValue(2))
        assertEquals(Priority.MEDIUM, Priority.fromValue(3))
        assertEquals(Priority.HIGH, Priority.fromValue(4))
        assertEquals(Priority.HIGHEST, Priority.fromValue(5))
    }
    
    @Test
    fun `유효하지 않은 값으로 Priority 생성 시 예외 발생`() {
        // When & Then
        assertThrows<IllegalArgumentException> {
            Priority.fromValue(0)
        }
        
        assertThrows<IllegalArgumentException> {
            Priority.fromValue(6)
        }
        
        assertThrows<IllegalArgumentException> {
            Priority.fromValue(-1)
        }
    }
}
