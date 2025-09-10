package com.example.demo.domain.promotion.service

import com.example.demo.domain.common.valueobject.Money
import com.example.demo.domain.promotion.model.Promotion
import com.example.demo.domain.promotion.model.PromotionId
import com.example.demo.domain.promotion.valueobject.*
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.assertions.throwables.shouldThrow
import java.time.LocalDateTime

class PromotionApplicatorTest : DescribeSpec({
    
    describe("PromotionApplicator") {
        
        context("프로모션을 적용할 때") {
            
            it("적용 가능한 프로모션은 성공적으로 적용되어야 한다") {
                // Given
                val applicator = PromotionApplicator()
                val promotion = createTestPromotion()
                val context = createTestContext()
                val originalAmount = Money.of(10000L)
                
                // When
                val result = applicator.applyPromotion(promotion, originalAmount, context)
                
                // Then
                result.isSuccess.shouldBeTrue()
                result.getOrThrow().discountAmount shouldBe Money.of(1000L) // 10% 할인
                result.getOrThrow().finalAmount shouldBe Money.of(9000L)
            }
            
            it("적용 불가능한 프로모션은 실패해야 한다") {
                // Given
                val applicator = PromotionApplicator()
                val promotion = createTestPromotionWithCondition()
                val context = createTestContext(cartTotal = Money.of(5000L)) // 조건 미만
                val originalAmount = Money.of(10000L)
                
                // When
                val result = applicator.applyPromotion(promotion, originalAmount, context)
                
                // Then
                result.isFailure.shouldBeTrue()
            }
            
            it("고정 금액 할인 프로모션을 적용할 수 있어야 한다") {
                // Given
                val applicator = PromotionApplicator()
                val promotion = createFixedAmountPromotion()
                val context = createTestContext()
                val originalAmount = Money.of(10000L)
                
                // When
                val result = applicator.applyPromotion(promotion, originalAmount, context)
                
                // Then
                result.isSuccess.shouldBeTrue()
                result.getOrThrow().discountAmount shouldBe Money.of(3000L)
                result.getOrThrow().finalAmount shouldBe Money.of(7000L)
            }
        }
        
        context("여러 프로모션을 적용할 때") {
            
            it("가장 할인 금액이 큰 프로모션을 선택해야 한다") {
                // Given
                val applicator = PromotionApplicator()
                val highDiscountPromotion = createTestPromotion(discountPercentage = 20) // 20% 할인
                val lowDiscountPromotion = createTestPromotion(discountPercentage = 10)  // 10% 할인
                val promotions = listOf(lowDiscountPromotion, highDiscountPromotion)
                val context = createTestContext()
                val originalAmount = Money.of(10000L)
                
                // When
                val result = applicator.applyBestPromotion(promotions, originalAmount, context)
                
                // Then
                result.isSuccess.shouldBeTrue()
                result.getOrThrow().discountAmount shouldBe Money.of(2000L) // 20% 할인
                result.getOrThrow().finalAmount shouldBe Money.of(8000L)
            }
            
            it("적용 가능한 프로모션이 없으면 실패해야 한다") {
                // Given
                val applicator = PromotionApplicator()
                val promotions = listOf(createTestPromotionWithCondition())
                val context = createTestContext(cartTotal = Money.of(5000L)) // 조건 미만
                val originalAmount = Money.of(10000L)
                
                // When
                val result = applicator.applyBestPromotion(promotions, originalAmount, context)
                
                // Then
                result.isFailure.shouldBeTrue()
            }
        }
        
        context("할인 결과를 생성할 때") {
            
            it("올바른 할인 결과를 생성해야 한다") {
                // Given
                val applicator = PromotionApplicator()
                val promotion = createTestPromotion()
                val originalAmount = Money.of(10000L)
                val discountAmount = Money.of(1000L)
                
                // When
                val result = applicator.createDiscountResult(promotion, originalAmount, discountAmount)
                
                // Then
                result.promotion shouldBe promotion
                result.originalAmount shouldBe originalAmount
                result.discountAmount shouldBe discountAmount
                result.finalAmount shouldBe Money.of(9000L)
            }
        }
    }
})

// 테스트 헬퍼 함수들
private fun createTestPromotion(
    discountPercentage: Int = 10,
    isActive: Boolean = true,
    validFrom: LocalDateTime = LocalDateTime.now().minusDays(1),
    validTo: LocalDateTime = LocalDateTime.now().plusDays(1)
): Promotion {
    return Promotion(
        id = PromotionId.generate(),
        name = "Test Promotion",
        description = "Test Description",
        type = PromotionType.PERCENTAGE_DISCOUNT,
        discountPolicy = PercentageDiscount(discountPercentage),
        conditions = emptyList(),
        priority = Priority.MEDIUM,
        isActive = isActive,
        validFrom = validFrom,
        validTo = validTo
    )
}

private fun createTestPromotionWithCondition(): Promotion {
    return Promotion(
        id = PromotionId.generate(),
        name = "Test Promotion with Condition",
        description = "Test Description",
        type = PromotionType.PERCENTAGE_DISCOUNT,
        discountPolicy = PercentageDiscount(10),
        conditions = listOf(
            MinimumOrderAmountCondition(Money.of(10000L))
        ),
        priority = Priority.MEDIUM,
        isActive = true,
        validFrom = LocalDateTime.now().minusDays(1),
        validTo = LocalDateTime.now().plusDays(1)
    )
}

private fun createFixedAmountPromotion(): Promotion {
    return Promotion(
        id = PromotionId.generate(),
        name = "Fixed Amount Promotion",
        description = "Test Description",
        type = PromotionType.FIXED_AMOUNT_DISCOUNT,
        discountPolicy = FixedAmountDiscount(Money.of(3000L)),
        conditions = emptyList(),
        priority = Priority.MEDIUM,
        isActive = true,
        validFrom = LocalDateTime.now().minusDays(1),
        validTo = LocalDateTime.now().plusDays(1)
    )
}

private fun createTestContext(
    cartTotal: Money = Money.of(10000L)
): PromotionContext {
    return PromotionContext(
        cartTotal = cartTotal,
        cartItems = emptyList()
    )
}
