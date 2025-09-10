package com.example.demo.domain.promotion.valueobject

enum class PromotionType {
    PERCENTAGE_DISCOUNT,    // 퍼센트 할인
    FIXED_AMOUNT_DISCOUNT,  // 고정 금액 할인
    BUY_X_GET_Y,           // X개 구매시 Y개 무료
    FREE_SHIPPING,         // 무료 배송
    CATEGORY_DISCOUNT,     // 카테고리 할인
    BRAND_DISCOUNT,        // 브랜드 할인
    USER_TYPE_DISCOUNT,    // 사용자 타입 할인
    PAYMENT_METHOD_DISCOUNT // 결제 수단 할인
}
