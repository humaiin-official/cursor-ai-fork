package com.example.demo.infrastructure.persistence.promotion

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * 적용된 프로모션 JPA 엔티티
 * 
 * 장바구니에 적용된 프로모션을 추적하기 위한 JPA 엔티티입니다.
 * 어떤 장바구니에 어떤 프로모션이 적용되었는지와 할인 금액을 저장합니다.
 */
@Entity
@Table(
    name = "applied_promotions",
    indexes = [
        Index(name = "idx_applied_promotions_cart_id", columnList = "cart_id"),
        Index(name = "idx_applied_promotions_promotion_id", columnList = "promotion_id"),
        Index(name = "idx_applied_promotions_applied_at", columnList = "applied_at")
    ]
)
data class AppliedPromotionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @Column(name = "cart_id", nullable = false, length = 255)
    val cartId: String,
    
    @Column(name = "promotion_id", nullable = false, length = 255)
    val promotionId: String,
    
    @Column(name = "applied_at", nullable = false)
    val appliedAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(name = "discount_amount", nullable = false, precision = 19, scale = 2)
    val discountAmount: BigDecimal
) {
    
    /**
     * 엔티티 생성 시점에 appliedAt 설정
     */
    @PrePersist
    fun prePersist() {
        // appliedAt은 생성자에서 이미 설정됨
    }
    
    /**
     * 적용된 프로모션이 유효한지 확인
     */
    fun isValid(): Boolean {
        return cartId.isNotBlank() &&
               promotionId.isNotBlank() &&
               discountAmount >= BigDecimal.ZERO &&
               appliedAt != null
    }
    
    /**
     * 할인 금액이 0보다 큰지 확인
     */
    fun hasDiscount(): Boolean = discountAmount > BigDecimal.ZERO
    
    /**
     * 할인 금액이 0인지 확인
     */
    fun isNoDiscount(): Boolean = discountAmount == BigDecimal.ZERO
    
    /**
     * 엔티티를 문자열로 변환
     */
    override fun toString(): String {
        return "AppliedPromotionEntity(id=$id, cartId=$cartId, promotionId=$promotionId, discountAmount=$discountAmount, appliedAt=$appliedAt)"
    }
    
    companion object {
        /**
         * 새로운 적용된 프로모션 엔티티 생성
         */
        fun create(
            cartId: String,
            promotionId: String,
            discountAmount: BigDecimal
        ): AppliedPromotionEntity {
            return AppliedPromotionEntity(
                cartId = cartId,
                promotionId = promotionId,
                discountAmount = discountAmount,
                appliedAt = LocalDateTime.now()
            )
        }
        
        /**
         * 기존 적용된 프로모션 엔티티 생성
         */
        fun createExisting(
            id: Long,
            cartId: String,
            promotionId: String,
            appliedAt: LocalDateTime,
            discountAmount: BigDecimal
        ): AppliedPromotionEntity {
            return AppliedPromotionEntity(
                id = id,
                cartId = cartId,
                promotionId = promotionId,
                appliedAt = appliedAt,
                discountAmount = discountAmount
            )
        }
    }
}
