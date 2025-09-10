package com.example.demo.application.common.dto.response

import java.math.BigDecimal

/**
 * 프로모션을 적용한 장바구니 계산 응답
 * 
 * @param items 장바구니 아이템 목록
 * @param subtotal 소계 (할인 전 금액)
 * @param totalDiscount 총 할인 금액
 * @param finalAmount 최종 금액 (소계 - 총 할인)
 * @param appliedPromotions 적용된 프로모션 목록
 */
data class CartWithPromotionResponse(
    val items: List<CartItemResponse>,
    val subtotal: BigDecimal,
    val totalDiscount: BigDecimal,
    val finalAmount: BigDecimal,
    val appliedPromotions: List<AppliedPromotionDetailResponse>
)

/**
 * 적용된 프로모션 상세 응답
 * 
 * @param promotionId 프로모션 ID
 * @param promotionName 프로모션 이름
 * @param discountAmount 할인 금액
 * @param description 프로모션 설명
 */
data class AppliedPromotionDetailResponse(
    val promotionId: String,
    val promotionName: String,
    val discountAmount: BigDecimal,
    val description: String
)
