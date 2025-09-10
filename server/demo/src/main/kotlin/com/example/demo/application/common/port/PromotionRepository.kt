package com.example.demo.application.common.port

import com.example.demo.domain.promotion.model.Promotion

/**
 * 프로모션 저장소 인터페이스
 */
interface PromotionRepository {
    
    /**
     * 활성화된 프로모션 목록을 조회
     */
    fun findActivePromotions(): List<Promotion>
    
    /**
     * ID로 프로모션 조회
     */
    fun findById(promotionId: String): Promotion?
    
    /**
     * 프로모션 저장
     */
    fun save(promotion: Promotion): Promotion
}
