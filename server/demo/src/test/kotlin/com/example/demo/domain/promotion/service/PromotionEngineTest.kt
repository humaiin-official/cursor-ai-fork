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

class PromotionEngineTest : DescribeSpec({
    
    describe("PromotionEngine") {
        
        context("프로모션 적용 가능 여부를 판단할 때") {
            
            it("조건을 만족하는 프로모션은 적용 가능해야 한다") {
                // Given
                val engine = PromotionEngine()
                val promotion = createTestPromotion()
                val context = createTestContext()
                
                // When
                val isApplicable = engine.isApplicable(promotion, context)
                
                // Then
                isApplicable.shouldBeTrue()
            }
            
            it("조건을 만족하지 않는 프로모션은 적용 불가능해야 한다") {
                // Given
                val engine = PromotionEngine()
                val promotion = createTestPromotionWithCondition()
                val context = createTestContext(cartTotal = Money.of(5000L)) // 조건 미만
                
                // When
                val isApplicable = engine.isApplicable(promotion, context)
                
                // Then
                isApplicable.shouldBeFalse()
            }
            
            it("비활성화된 프로모션은 적용 불가능해야 한다") {
                // Given
                val engine = PromotionEngine()
                val promotion = createTestPromotion(isActive = false)
                val context = createTestContext()
                
                // When
                val isApplicable = engine.isApplicable(promotion, context)
                
                // Then
                isApplicable.shouldBeFalse()
            }
            
            it("만료된 프로모션은 적용 불가능해야 한다") {
                // Given
                val engine = PromotionEngine()
                val promotion = createTestPromotion(
                    validFrom = LocalDateTime.now().minusDays(2),
                    validTo = LocalDateTime.now().minusDays(1)
                )
                val context = createTestContext()
                
                // When
                val isApplicable = engine.isApplicable(promotion, context)
                
                // Then
                isApplicable.shouldBeFalse()
            }
        }
        
        context("적용 가능한 프로모션을 선택할 때") {
            
            it("조건을 만족하는 프로모션만 반환해야 한다") {
                // Given
                val engine = PromotionEngine()
                val applicablePromotion = createTestPromotion() // 조건 없음
                val inapplicablePromotion = createTestPromotionWithCondition() // 최소 주문 금액 조건
                val promotions = listOf(applicablePromotion, inapplicablePromotion)
                val context = createTestContext(cartTotal = Money.of(5000L)) // 조건 미만
                
                // When
                val applicablePromotions = engine.selectApplicablePromotions(promotions, context)
                
                // Then
                applicablePromotions.shouldHaveSize(1)
                applicablePromotions.first() shouldBe applicablePromotion
            }
            
            it("적용 가능한 프로모션이 없으면 빈 리스트를 반환해야 한다") {
                // Given
                val engine = PromotionEngine()
                val promotions = listOf(createTestPromotionWithCondition())
                val context = createTestContext(cartTotal = Money.of(5000L)) // 조건 미만
                
                // When
                val applicablePromotions = engine.selectApplicablePromotions(promotions, context)
                
                // Then
                applicablePromotions.shouldBeEmpty()
            }
        }
        
        context("프로모션 우선순위로 정렬할 때") {
            
            it("우선순위가 높은 프로모션이 먼저 나와야 한다") {
                // Given
                val engine = PromotionEngine()
                val highPriorityPromotion = createTestPromotion(priority = Priority.HIGH)
                val lowPriorityPromotion = createTestPromotion(priority = Priority.LOW)
                val promotions = listOf(lowPriorityPromotion, highPriorityPromotion)
                val context = createTestContext()
                
                // When
                val sortedPromotions = engine.sortByPriority(promotions)
                
                // Then
                sortedPromotions.first() shouldBe highPriorityPromotion
                sortedPromotions.last() shouldBe lowPriorityPromotion
            }
        }
    }
})

// 테스트 헬퍼 함수들
private fun createTestPromotion(
    isActive: Boolean = true,
    priority: Priority = Priority.MEDIUM,
    validFrom: LocalDateTime = LocalDateTime.now().minusDays(1),
    validTo: LocalDateTime = LocalDateTime.now().plusDays(1)
): Promotion {
    return Promotion(
        id = PromotionId.generate(),
        name = "Test Promotion",
        description = "Test Description",
        type = PromotionType.PERCENTAGE_DISCOUNT,
        discountPolicy = PercentageDiscount(10),
        conditions = emptyList(),
        priority = priority,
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

private fun createTestContext(
    cartTotal: Money = Money.of(10000L)
): PromotionContext {
    return PromotionContext(
        cartTotal = cartTotal,
        cartItems = emptyList()
    )
}
