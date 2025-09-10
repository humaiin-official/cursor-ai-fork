package com.example.demo.infrastructure.persistence.promotion

import com.example.demo.domain.promotion.model.Promotion
import com.example.demo.domain.promotion.model.PromotionId
import com.example.demo.domain.promotion.valueobject.*
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * 프로모션 JPA 엔티티
 * 
 * 프로모션 도메인 모델을 데이터베이스에 매핑하기 위한 JPA 엔티티입니다.
 * 프로모션의 기본 정보, 할인 정책, 조건, 우선순위 등의 정보를 저장합니다.
 */
@Entity
@Table(
    name = "promotions",
    indexes = [
        Index(name = "idx_promotion_type", columnList = "type"),
        Index(name = "idx_promotion_active", columnList = "is_active"),
        Index(name = "idx_promotion_valid_period", columnList = "valid_from, valid_to"),
        Index(name = "idx_promotion_priority", columnList = "priority")
    ]
)
data class PromotionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @Column(name = "promotion_id", nullable = false, unique = true, length = 255)
    val promotionId: String,
    
    @Column(nullable = false, length = 255)
    val name: String,
    
    @Column(columnDefinition = "TEXT")
    val description: String? = null,
    
    @Column(nullable = false, length = 50)
    val type: String,
    
    @Column(name = "discount_policy", nullable = false, columnDefinition = "JSON")
    val discountPolicy: String, // JSON 문자열로 저장
    
    @Column(nullable = false, columnDefinition = "JSON")
    val conditions: String, // JSON 문자열로 저장
    
    @Column(nullable = false)
    val priority: Int,
    
    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,
    
    @Column(name = "valid_from", nullable = false)
    val validFrom: LocalDateTime,
    
    @Column(name = "valid_to", nullable = false)
    val validTo: LocalDateTime,
    
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    
    /**
     * 엔티티 생성 시점에 updatedAt 설정
     */
    @PrePersist
    fun prePersist() {
        val now = LocalDateTime.now()
        // createdAt과 updatedAt은 생성자에서 이미 설정됨
    }
    
    /**
     * 엔티티 업데이트 시점에 updatedAt 갱신
     */
    @PreUpdate
    fun preUpdate() {
        // updatedAt은 생성자에서 이미 설정됨
    }
    
    /**
     * 프로모션이 현재 유효한지 확인
     */
    fun isCurrentlyValid(): Boolean {
        val now = LocalDateTime.now()
        return isActive && now.isAfter(validFrom) && now.isBefore(validTo)
    }
    
    /**
     * 프로모션이 활성화되어 있는지 확인
     */
    fun isPromotionActive(): Boolean = isActive
    
    /**
     * 프로모션이 유효한지 확인
     */
    fun isValid(): Boolean {
        return promotionId.isNotBlank() &&
               name.isNotBlank() &&
               type.isNotBlank() &&
               discountPolicy.isNotBlank() &&
               conditions.isNotBlank() &&
               priority > 0 &&
               validFrom.isBefore(validTo) &&
               createdAt != null &&
               updatedAt != null &&
               updatedAt.isAfter(createdAt) || updatedAt.isEqual(createdAt)
    }
    
    /**
     * 프로모션을 활성화
     */
    fun activate(): PromotionEntity {
        return copy(isActive = true, updatedAt = LocalDateTime.now())
    }
    
    /**
     * 프로모션을 비활성화
     */
    fun deactivate(): PromotionEntity {
        return copy(isActive = false, updatedAt = LocalDateTime.now())
    }
    
    /**
     * 프로모션 정보 업데이트
     */
    fun update(
        name: String? = null,
        description: String? = null,
        discountPolicy: String? = null,
        conditions: String? = null,
        priority: Int? = null,
        validFrom: LocalDateTime? = null,
        validTo: LocalDateTime? = null
    ): PromotionEntity {
        return copy(
            name = name ?: this.name,
            description = description ?: this.description,
            discountPolicy = discountPolicy ?: this.discountPolicy,
            conditions = conditions ?: this.conditions,
            priority = priority ?: this.priority,
            validFrom = validFrom ?: this.validFrom,
            validTo = validTo ?: this.validTo,
            updatedAt = LocalDateTime.now()
        )
    }
    
    /**
     * 도메인 모델로 변환
     */
    fun toDomain(): Promotion {
        val objectMapper = ObjectMapper().registerModule(KotlinModule.Builder().build())
        
        return Promotion(
            id = PromotionId.of(promotionId),
            name = name,
            description = description ?: "",
            type = PromotionType.valueOf(type),
            discountPolicy = objectMapper.readValue(discountPolicy),
            conditions = objectMapper.readValue(conditions),
            priority = Priority.values().find { it.value == priority } ?: Priority.MEDIUM,
            isActive = isActive,
            validFrom = validFrom,
            validTo = validTo
        )
    }
    
    /**
     * 엔티티를 문자열로 변환
     */
    override fun toString(): String {
        return "PromotionEntity(id=$id, promotionId=$promotionId, name=$name, type=$type, priority=$priority, isActive=$isActive)"
    }
    
    companion object {
        private val objectMapper = ObjectMapper().registerModule(KotlinModule.Builder().build())
        
        /**
         * 도메인 모델에서 엔티티 생성
         */
        fun fromDomain(promotion: Promotion): PromotionEntity {
            return PromotionEntity(
                id = null,
                promotionId = promotion.id.value,
                name = promotion.name,
                description = promotion.description,
                type = promotion.type.name,
                discountPolicy = objectMapper.writeValueAsString(promotion.discountPolicy),
                conditions = objectMapper.writeValueAsString(promotion.conditions),
                priority = promotion.priority.value,
                isActive = promotion.isActive,
                validFrom = promotion.validFrom,
                validTo = promotion.validTo,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
        }
        
        /**
         * 새로운 프로모션 엔티티 생성
         */
        fun create(
            promotionId: String,
            name: String,
            description: String? = null,
            type: String,
            discountPolicy: String,
            conditions: String,
            priority: Int,
            isActive: Boolean = true,
            validFrom: LocalDateTime,
            validTo: LocalDateTime
        ): PromotionEntity {
            val now = LocalDateTime.now()
            return PromotionEntity(
                promotionId = promotionId,
                name = name,
                description = description,
                type = type,
                discountPolicy = discountPolicy,
                conditions = conditions,
                priority = priority,
                isActive = isActive,
                validFrom = validFrom,
                validTo = validTo,
                createdAt = now,
                updatedAt = now
            )
        }
        
        /**
         * 기존 프로모션 엔티티 생성
         */
        fun createExisting(
            id: Long,
            promotionId: String,
            name: String,
            description: String?,
            type: String,
            discountPolicy: String,
            conditions: String,
            priority: Int,
            isActive: Boolean,
            validFrom: LocalDateTime,
            validTo: LocalDateTime,
            createdAt: LocalDateTime,
            updatedAt: LocalDateTime
        ): PromotionEntity {
            return PromotionEntity(
                id = id,
                promotionId = promotionId,
                name = name,
                description = description,
                type = type,
                discountPolicy = discountPolicy,
                conditions = conditions,
                priority = priority,
                isActive = isActive,
                validFrom = validFrom,
                validTo = validTo,
                createdAt = createdAt,
                updatedAt = updatedAt
            )
        }
    }
}
