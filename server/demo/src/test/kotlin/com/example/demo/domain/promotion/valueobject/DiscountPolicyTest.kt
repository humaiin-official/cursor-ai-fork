package com.example.demo.domain.promotion.valueobject

import com.example.demo.domain.common.valueobject.Money
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import java.math.BigDecimal

class DiscountPolicyTest {
    
    @Test
    fun `PercentageDiscount 생성 및 계산 테스트`() {
        // Given
        val percentage = 20
        val originalAmount = Money.of(10000L)
        val expectedDiscount = Money.of(2000L)
        
        // When
        val discountPolicy = PercentageDiscount(percentage)
        val actualDiscount = discountPolicy.calculateDiscount(originalAmount)
        
        // Then
        assertEquals(expectedDiscount, actualDiscount)
        assertEquals("20% 할인", discountPolicy.getDescription())
    }
    
    @Test
    fun `PercentageDiscount 유효하지 않은 퍼센트 값으로 생성 시 예외 발생`() {
        // When & Then
        assertThrows<IllegalArgumentException> {
            PercentageDiscount(0)
        }
        
        assertThrows<IllegalArgumentException> {
            PercentageDiscount(101)
        }
        
        assertThrows<IllegalArgumentException> {
            PercentageDiscount(-1)
        }
    }
    
    @Test
    fun `FixedAmountDiscount 생성 및 계산 테스트`() {
        // Given
        val discountAmount = Money.of(3000L)
        val originalAmount = Money.of(10000L)
        
        // When
        val discountPolicy = FixedAmountDiscount(discountAmount)
        val actualDiscount = discountPolicy.calculateDiscount(originalAmount)
        
        // Then
        assertEquals(discountAmount, actualDiscount)
        assertEquals("3000원 할인", discountPolicy.getDescription())
    }
    
    @Test
    fun `FixedAmountDiscount 원본 금액보다 큰 할인 금액 처리`() {
        // Given
        val discountAmount = Money.of(15000L)
        val originalAmount = Money.of(10000L)
        
        // When
        val discountPolicy = FixedAmountDiscount(discountAmount)
        val actualDiscount = discountPolicy.calculateDiscount(originalAmount)
        
        // Then
        assertEquals(originalAmount, actualDiscount)
    }
    
    @Test
    fun `FixedAmountDiscount 유효하지 않은 금액으로 생성 시 예외 발생`() {
        // When & Then
        assertThrows<IllegalArgumentException> {
            FixedAmountDiscount(Money.of(0L))
        }
        
        assertThrows<IllegalArgumentException> {
            FixedAmountDiscount(Money.of(-1000L))
        }
    }
    
    @Test
    fun `BuyXGetYDiscount 생성 테스트`() {
        // Given
        val buyQuantity = 2
        val getQuantity = 1
        val discountPercentage = 50
        
        // When
        val discountPolicy = BuyXGetYDiscount(buyQuantity, getQuantity, discountPercentage)
        
        // Then
        assertEquals(buyQuantity, discountPolicy.buyQuantity)
        assertEquals(getQuantity, discountPolicy.getQuantity)
        assertEquals(discountPercentage, discountPolicy.discountPercentage)
        assertEquals("2개 구매시 1개 50% 할인", discountPolicy.getDescription())
    }
    
    @Test
    fun `BuyXGetYDiscount 유효하지 않은 값으로 생성 시 예외 발생`() {
        // When & Then
        assertThrows<IllegalArgumentException> {
            BuyXGetYDiscount(0, 1, 100)
        }
        
        assertThrows<IllegalArgumentException> {
            BuyXGetYDiscount(2, 0, 100)
        }
        
        assertThrows<IllegalArgumentException> {
            BuyXGetYDiscount(2, 1, 0)
        }
        
        assertThrows<IllegalArgumentException> {
            BuyXGetYDiscount(2, 1, 101)
        }
    }
    
    @Test
    fun `FreeShipping 테스트`() {
        // Given
        val originalAmount = Money.of(10000L)
        
        // When
        val discount = FreeShipping.calculateDiscount(originalAmount)
        
        // Then
        assertEquals(Money.zero(), discount)
        assertEquals("무료 배송", FreeShipping.getDescription())
    }
}
