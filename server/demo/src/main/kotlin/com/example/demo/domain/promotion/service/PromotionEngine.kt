package com.example.demo.domain.promotion.service

import com.example.demo.domain.promotion.model.Promotion
import com.example.demo.domain.promotion.valueobject.PromotionContext
import com.example.demo.domain.promotion.valueobject.Priority

/**
 * 프로모션 엔진
 * 
 * 프로모션 적용 가능 여부를 판단하고, 적용 가능한 프로모션을 선택하는 역할을 담당합니다.
 * 
 * @author Backend Developer
 * @since 1.0.0
 */
class PromotionEngine {
    
    /**
     * 프로모션이 적용 가능한지 판단
     * 
     * @param promotion 판단할 프로모션
     * @param context 프로모션 적용 컨텍스트
     * @return 적용 가능 여부
     */
    fun isApplicable(promotion: Promotion, context: PromotionContext): Boolean {
        return promotion.isApplicable(context)
    }
    
    /**
     * 적용 가능한 프로모션들을 선택
     * 
     * @param promotions 전체 프로모션 목록
     * @param context 프로모션 적용 컨텍스트
     * @return 적용 가능한 프로모션 목록
     */
    fun selectApplicablePromotions(
        promotions: List<Promotion>, 
        context: PromotionContext
    ): List<Promotion> {
        require(promotions.isNotEmpty()) { "Promotions list cannot be empty" }
        
        return promotions.filter { isApplicable(it, context) }
    }
    
    /**
     * 프로모션들을 우선순위로 정렬
     * 
     * @param promotions 정렬할 프로모션 목록
     * @return 우선순위가 높은 순으로 정렬된 프로모션 목록
     */
    fun sortByPriority(promotions: List<Promotion>): List<Promotion> {
        require(promotions.isNotEmpty()) { "Promotions list cannot be empty" }
        
        return promotions.sortedByDescending { it.priority.value }
    }
    
    /**
     * 적용 가능한 프로모션을 우선순위로 정렬하여 선택
     * 
     * @param promotions 전체 프로모션 목록
     * @param context 프로모션 적용 컨텍스트
     * @return 우선순위가 높은 순으로 정렬된 적용 가능한 프로모션 목록
     */
    fun selectAndSortApplicablePromotions(
        promotions: List<Promotion>, 
        context: PromotionContext
    ): List<Promotion> {
        val applicablePromotions = selectApplicablePromotions(promotions, context)
        return sortByPriority(applicablePromotions)
    }
}
