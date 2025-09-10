package com.example.demo.infrastructure.persistence.promotion

import com.example.demo.application.common.port.PromotionRepository
import com.example.demo.domain.promotion.model.Promotion
import com.example.demo.domain.promotion.model.PromotionId
import org.springframework.stereotype.Repository

/**
 * 프로모션 저장소 구현체
 */
@Repository
class PromotionRepositoryImpl(
    private val promotionJpaRepository: PromotionJpaRepository
) : PromotionRepository {
    
    override fun findActivePromotions(): List<Promotion> {
        return promotionJpaRepository.findAll()
            .filter { it.isActive }
            .map { it.toDomain() }
    }
    
    override fun findById(promotionId: String): Promotion? {
        return promotionJpaRepository.findByPromotionId(promotionId)?.toDomain()
    }
    
    override fun save(promotion: Promotion): Promotion {
        val entity = PromotionEntity.fromDomain(promotion)
        val savedEntity = promotionJpaRepository.save(entity)
        return savedEntity.toDomain()
    }
}
