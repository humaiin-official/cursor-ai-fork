package com.example.demo.infrastructure.persistence.promotion

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

/**
 * 적용된 프로모션 JPA Repository
 * 
 * 적용된 프로모션 엔티티에 대한 데이터베이스 접근을 위한 JPA Repository입니다.
 * 장바구니별 적용된 프로모션 조회, 통계 등의 기능을 제공합니다.
 */
@Repository
interface AppliedPromotionJpaRepository : JpaRepository<AppliedPromotionEntity, Long> {
    
    /**
     * 장바구니 ID로 적용된 프로모션 조회
     */
    fun findByCartId(cartId: String): List<AppliedPromotionEntity>
    
    /**
     * 프로모션 ID로 적용된 프로모션 조회
     */
    fun findByPromotionId(promotionId: String): List<AppliedPromotionEntity>
    
    /**
     * 특정 장바구니에 특정 프로모션이 적용되었는지 확인
     */
    fun existsByCartIdAndPromotionId(cartId: String, promotionId: String): Boolean
    
    /**
     * 장바구니별 총 할인 금액 조회
     */
    @Query("""
        SELECT COALESCE(SUM(a.discountAmount), 0) 
        FROM AppliedPromotionEntity a 
        WHERE a.cartId = :cartId
    """)
    fun getTotalDiscountAmountByCartId(@Param("cartId") cartId: String): java.math.BigDecimal
    
    /**
     * 특정 기간 동안 적용된 프로모션 조회
     */
    @Query("""
        SELECT a FROM AppliedPromotionEntity a 
        WHERE a.appliedAt >= :startDate 
        AND a.appliedAt <= :endDate
        ORDER BY a.appliedAt DESC
    """)
    fun findByAppliedAtBetween(
        @Param("startDate") startDate: LocalDateTime,
        @Param("endDate") endDate: LocalDateTime
    ): List<AppliedPromotionEntity>
    
    /**
     * 특정 프로모션의 적용 횟수 조회
     */
    fun countByPromotionId(promotionId: String): Long
    
    /**
     * 특정 프로모션의 총 할인 금액 조회
     */
    @Query("""
        SELECT COALESCE(SUM(a.discountAmount), 0) 
        FROM AppliedPromotionEntity a 
        WHERE a.promotionId = :promotionId
    """)
    fun getTotalDiscountAmountByPromotionId(@Param("promotionId") promotionId: String): java.math.BigDecimal
    
    /**
     * 장바구니별 적용된 프로모션 개수 조회
     */
    fun countByCartId(cartId: String): Long
    
    /**
     * 장바구니 ID로 적용된 프로모션 삭제
     */
    fun deleteByCartId(cartId: String): Int
    
    /**
     * 프로모션 ID로 적용된 프로모션 삭제
     */
    fun deleteByPromotionId(promotionId: String): Int
    
    /**
     * 특정 장바구니의 특정 프로모션 삭제
     */
    fun deleteByCartIdAndPromotionId(cartId: String, promotionId: String): Int
}
