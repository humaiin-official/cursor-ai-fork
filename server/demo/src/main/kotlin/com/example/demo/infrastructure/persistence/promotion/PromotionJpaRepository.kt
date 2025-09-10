package com.example.demo.infrastructure.persistence.promotion

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

/**
 * 프로모션 JPA Repository
 * 
 * 프로모션 엔티티에 대한 데이터베이스 접근을 위한 JPA Repository입니다.
 * 프로모션 조회, 필터링, 통계 등의 기능을 제공합니다.
 */
@Repository
interface PromotionJpaRepository : JpaRepository<PromotionEntity, Long> {
    
    /**
     * 프로모션 ID로 프로모션 조회
     */
    fun findByPromotionId(promotionId: String): PromotionEntity?
    
    /**
     * 활성화된 프로모션 조회
     */
    fun findByIsActiveTrue(): List<PromotionEntity>
    
    /**
     * 특정 타입의 프로모션 조회
     */
    fun findByType(type: String): List<PromotionEntity>
    
    /**
     * 활성화된 특정 타입의 프로모션 조회
     */
    fun findByTypeAndIsActiveTrue(type: String): List<PromotionEntity>
    
    /**
     * 현재 유효한 프로모션 조회 (활성화되고 유효 기간 내)
     */
    @Query("""
        SELECT p FROM PromotionEntity p 
        WHERE p.isActive = true 
        AND p.validFrom <= :currentTime 
        AND p.validTo >= :currentTime
        ORDER BY p.priority DESC
    """)
    fun findCurrentlyValidPromotions(@Param("currentTime") currentTime: LocalDateTime): List<PromotionEntity>
    
    /**
     * 특정 타입의 현재 유효한 프로모션 조회
     */
    @Query("""
        SELECT p FROM PromotionEntity p 
        WHERE p.isActive = true 
        AND p.type = :type
        AND p.validFrom <= :currentTime 
        AND p.validTo >= :currentTime
        ORDER BY p.priority DESC
    """)
    fun findCurrentlyValidPromotionsByType(
        @Param("type") type: String,
        @Param("currentTime") currentTime: LocalDateTime
    ): List<PromotionEntity>
    
    /**
     * 우선순위가 높은 프로모션 조회
     */
    @Query("""
        SELECT p FROM PromotionEntity p 
        WHERE p.isActive = true 
        AND p.validFrom <= :currentTime 
        AND p.validTo >= :currentTime
        AND p.priority >= :minPriority
        ORDER BY p.priority DESC
    """)
    fun findHighPriorityPromotions(
        @Param("minPriority") minPriority: Int,
        @Param("currentTime") currentTime: LocalDateTime
    ): List<PromotionEntity>
    
    /**
     * 프로모션 존재 여부 확인
     */
    fun existsByPromotionId(promotionId: String): Boolean
    
    /**
     * 프로모션 개수 조회
     */
    fun countByIsActive(isActive: Boolean): Long
    
    /**
     * 특정 타입의 프로모션 개수 조회
     */
    fun countByTypeAndIsActive(type: String, isActive: Boolean): Long
    
    /**
     * 프로모션 ID로 삭제
     */
    fun deleteByPromotionId(promotionId: String): Int
}
