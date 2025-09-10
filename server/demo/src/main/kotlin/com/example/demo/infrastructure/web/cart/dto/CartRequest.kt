package com.example.demo.infrastructure.web.cart.dto

/**
 * 장바구니 웹 요청 DTO
 */
data class CartRequest(
    val userId: Long,
    val items: List<CartItemWebRequest>
)

/**
 * 프로모션을 적용한 장바구니 웹 요청 DTO
 */
data class CartWithPromotionWebRequest(
    val userId: Long,
    val items: List<CartItemWebRequest>,
    val promotionIds: List<String> = emptyList()
)

/**
 * 장바구니 아이템 웹 요청 DTO
 */
data class CartItemWebRequest(
    val productId: Long,
    val quantity: Int
)
