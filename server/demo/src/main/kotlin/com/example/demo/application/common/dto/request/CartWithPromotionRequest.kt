package com.example.demo.application.common.dto.request

/**
 * 프로모션을 적용한 장바구니 계산 요청
 * 
 * @param userId 사용자 ID
 * @param items 장바구니 아이템 목록
 * @param promotionIds 적용할 프로모션 ID 목록 (선택사항)
 */
data class CartWithPromotionRequest(
    val userId: Long,
    val items: List<CartItemRequest>,
    val promotionIds: List<String> = emptyList()
)
