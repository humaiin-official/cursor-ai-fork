package com.example.demo.domain.promotion.service

import com.example.demo.domain.common.valueobject.Money
import com.example.demo.domain.promotion.model.Promotion
import com.example.demo.domain.promotion.valueobject.PromotionContext

/**
 * 프로모션 적용자
 * 
 * 프로모션을 실제로 적용하고 할인 금액을 계산하는 역할을 담당합니다.
 * 
 * @author Backend Developer
 * @since 1.0.0
 */
class PromotionApplicator {
    
    /**
     * 프로모션을 적용
     * 
     * @param promotion 적용할 프로모션
     * @param originalAmount 원본 금액
     * @param context 프로모션 적용 컨텍스트
     * @return 할인 결과 (성공/실패)
     */
    fun applyPromotion(
        promotion: Promotion, 
        originalAmount: Money, 
        context: PromotionContext
    ): Result<DiscountResult> {
        require(originalAmount.amount >= java.math.BigDecimal.ZERO) { 
            "Original amount cannot be negative: ${originalAmount.amount}" 
        }
        
        return try {
            if (!promotion.isApplicable(context)) {
                return Result.failure(IllegalArgumentException("Promotion is not applicable"))
            }
            
            val discountAmount = promotion.calculateDiscount(originalAmount, context)
            val finalAmount = originalAmount - discountAmount
            
            val result = DiscountResult(
                promotion = promotion,
                originalAmount = originalAmount,
                discountAmount = discountAmount,
                finalAmount = finalAmount
            )
            
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 여러 프로모션 중 가장 할인 금액이 큰 프로모션을 적용
     * 
     * @param promotions 적용 가능한 프로모션 목록
     * @param originalAmount 원본 금액
     * @param context 프로모션 적용 컨텍스트
     * @return 최적의 할인 결과 (성공/실패)
     */
    fun applyBestPromotion(
        promotions: List<Promotion>, 
        originalAmount: Money, 
        context: PromotionContext
    ): Result<DiscountResult> {
        require(promotions.isNotEmpty()) { "Promotions list cannot be empty" }
        require(originalAmount.amount >= java.math.BigDecimal.ZERO) { 
            "Original amount cannot be negative: ${originalAmount.amount}" 
        }
        
        val applicableResults = promotions.mapNotNull { promotion ->
            applyPromotion(promotion, originalAmount, context).getOrNull()
        }
        
        if (applicableResults.isEmpty()) {
            return Result.failure(IllegalArgumentException("No applicable promotions found"))
        }
        
        val bestResult = applicableResults.maxByOrNull { it.discountAmount.amount }!!
        return Result.success(bestResult)
    }
    
    /**
     * 할인 결과 생성
     * 
     * @param promotion 적용된 프로모션
     * @param originalAmount 원본 금액
     * @param discountAmount 할인 금액
     * @return 할인 결과
     */
    fun createDiscountResult(
        promotion: Promotion, 
        originalAmount: Money, 
        discountAmount: Money
    ): DiscountResult {
        require(originalAmount.amount >= java.math.BigDecimal.ZERO) { 
            "Original amount cannot be negative: ${originalAmount.amount}" 
        }
        require(discountAmount.amount >= java.math.BigDecimal.ZERO) { 
            "Discount amount cannot be negative: ${discountAmount.amount}" 
        }
        
        return DiscountResult(
            promotion = promotion,
            originalAmount = originalAmount,
            discountAmount = discountAmount,
            finalAmount = originalAmount - discountAmount
        )
    }
}

/**
 * 할인 결과
 * 
 * @param promotion 적용된 프로모션
 * @param originalAmount 원본 금액
 * @param discountAmount 할인 금액
 * @param finalAmount 최종 금액 (원본 금액 - 할인 금액)
 */
data class DiscountResult(
    val promotion: Promotion,
    val originalAmount: Money,
    val discountAmount: Money,
    val finalAmount: Money
) {
    init {
        require(originalAmount.amount >= java.math.BigDecimal.ZERO) { 
            "Original amount cannot be negative: ${originalAmount.amount}" 
        }
        require(discountAmount.amount >= java.math.BigDecimal.ZERO) { 
            "Discount amount cannot be negative: ${discountAmount.amount}" 
        }
        require(finalAmount.amount >= java.math.BigDecimal.ZERO) { 
            "Final amount cannot be negative: ${finalAmount.amount}" 
        }
    }
}
