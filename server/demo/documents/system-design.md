# 🏗️ 프로모션 시스템 설계 문서

## 📋 목차
1. [시스템 개요](#1-시스템-개요)
2. [아키텍처 설계](#2-아키텍처-설계)
3. [도메인 모델 설계](#3-도메인-모델-설계)
4. [API 설계](#4-api-설계)
5. [데이터베이스 설계](#5-데이터베이스-설계)
6. [비즈니스 로직 설계](#6-비즈니스-로직-설계)
7. [성능 및 확장성](#7-성능-및-확장성)
8. [구현 계획](#8-구현-계획)

---

## 1. 시스템 개요

### 1.1 목적
복수의 프로모션 정책을 자동으로 적용하여 장바구니의 최종 결제 금액을 정확하게 계산하는 시스템을 구축합니다.

### 1.2 핵심 기능
- **프로모션 정책 관리**: 다양한 할인 정책의 생성, 수정, 삭제
- **자동 할인 적용**: 장바구니 상품에 대한 자동 프로모션 적용
- **우선순위 처리**: 복수 프로모션의 우선순위 및 중복 규칙 처리
- **실시간 계산**: 장바구니 변경 시 실시간 최종 금액 계산

### 1.3 비즈니스 요구사항
- 100개 상품 장바구니도 500ms 이내 계산
- 신규 프로모션 등록 시 코드 수정 최소화
- 정책 기반 확장 가능한 구조

---

## 2. 아키텍처 설계

### 2.1 전체 아키텍처

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                       │
├─────────────────────────────────────────────────────────────┤
│  CartController  │  PromotionController  │  AdminController │
└─────────────────────────────────────────────────────────────┘
                                │
┌─────────────────────────────────────────────────────────────┐
│                   Application Layer                         │
├─────────────────────────────────────────────────────────────┤
│  CalculateCartUseCase  │  ApplyPromotionUseCase  │  ...     │
│  PromotionService      │  CartService            │  ...     │
└─────────────────────────────────────────────────────────────┘
                                │
┌─────────────────────────────────────────────────────────────┐
│                     Domain Layer                            │
├─────────────────────────────────────────────────────────────┤
│  Cart  │  Promotion  │  DiscountPolicy  │  Coupon  │  ...   │
│  PromotionEngine  │  DiscountCalculator  │  ...             │
└─────────────────────────────────────────────────────────────┘
                                │
┌─────────────────────────────────────────────────────────────┐
│                 Infrastructure Layer                        │
├─────────────────────────────────────────────────────────────┤
│  JPA Repositories  │  External APIs  │  Event Publishers    │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 Clean Architecture 적용

#### Domain Layer (핵심 비즈니스 로직)
- **Promotion**: 프로모션 도메인 모델
- **DiscountPolicy**: 할인 정책 도메인 모델
- **Coupon**: 쿠폰 도메인 모델
- **PromotionEngine**: 프로모션 적용 엔진
- **DiscountCalculator**: 할인 계산기

#### Application Layer (유스케이스)
- **ApplyPromotionUseCase**: 프로모션 적용 유스케이스
- **CalculateCartUseCase**: 장바구니 계산 유스케이스 (확장)
- **PromotionService**: 프로모션 서비스

#### Infrastructure Layer (외부 관심사)
- **PromotionRepository**: 프로모션 데이터 영속성
- **CouponRepository**: 쿠폰 데이터 영속성
- **PromotionEventPublisher**: 프로모션 이벤트 발행

---

## 3. 도메인 모델 설계

### 3.1 핵심 도메인 모델

#### Promotion (프로모션)
```kotlin
data class Promotion(
    val id: PromotionId,
    val name: String,
    val description: String,
    val type: PromotionType,
    val discountPolicy: DiscountPolicy,
    val conditions: List<PromotionCondition>,
    val priority: Priority,
    val isActive: Boolean,
    val validFrom: LocalDateTime,
    val validTo: LocalDateTime
)
```

#### DiscountPolicy (할인 정책)
```kotlin
sealed class DiscountPolicy {
    data class PercentageDiscount(val percentage: BigDecimal) : DiscountPolicy()
    data class FixedAmountDiscount(val amount: Money) : DiscountPolicy()
    data class BuyXGetYDiscount(val buyQuantity: Int, val getQuantity: Int) : DiscountPolicy()
    data class FreeShipping(val minAmount: Money) : DiscountPolicy()
}
```

#### PromotionCondition (프로모션 조건)
```kotlin
sealed class PromotionCondition {
    data class MinimumAmount(val amount: Money) : PromotionCondition()
    data class MinimumQuantity(val quantity: Int) : PromotionCondition()
    data class CategoryCondition(val category: String) : PromotionCondition()
    data class BrandCondition(val brand: String) : PromotionCondition()
    data class UserTypeCondition(val userType: UserType) : PromotionCondition()
    data class PaymentMethodCondition(val paymentMethod: String) : PromotionCondition()
}
```

### 3.2 프로모션 타입

```kotlin
enum class PromotionType {
    PRODUCT_DISCOUNT,      // 상품 단위 할인
    CATEGORY_DISCOUNT,     // 카테고리 단위 할인
    CART_DISCOUNT,         // 장바구니 단위 할인
    PAYMENT_DISCOUNT,      // 결제 수단/시기 할인
    COUPON_DISCOUNT,       // 쿠폰 할인
    NEW_CUSTOMER_DISCOUNT, // 신규 고객 할인
    EVENT_DISCOUNT         // 이벤트 할인
}
```

### 3.3 우선순위 및 중복 규칙

```kotlin
enum class Priority(val value: Int) {
    HIGHEST(1),    // 신규 고객, 이벤트 한정
    HIGH(2),       // 세트/쿠폰
    MEDIUM(3),     // 장바구니 할인
    LOW(4),        // 상품 개별 할인
    LOWEST(5)      // 배송비/적립금
}

data class PromotionRule(
    val canCombineWith: Set<PromotionType>,
    val maxUsageCount: Int,
    val exclusivityRules: Set<ExclusivityRule>
)
```

---

## 4. API 설계

### 4.1 장바구니 계산 API (확장)

#### Request
```kotlin
data class CalculateCartRequest(
    val userId: Long,
    val items: List<CartItemRequest>,
    val appliedCoupons: List<String> = emptyList(),
    val paymentMethod: String? = null,
    val appliedPromotions: List<String> = emptyList()
)
```

#### Response
```kotlin
data class CalculateCartResponse(
    val items: List<CartItemResponse>,
    val subtotal: BigDecimal,
    val appliedPromotions: List<AppliedPromotionResponse>,
    val totalDiscount: BigDecimal,
    val shippingFee: BigDecimal,
    val finalAmount: BigDecimal,
    val availablePromotions: List<AvailablePromotionResponse>
)

data class AppliedPromotionResponse(
    val promotionId: String,
    val promotionName: String,
    val discountAmount: BigDecimal,
    val discountType: String,
    val description: String
)

data class AvailablePromotionResponse(
    val promotionId: String,
    val promotionName: String,
    val discountAmount: BigDecimal,
    val discountType: String,
    val description: String,
    val canApply: Boolean,
    val reason: String?
)
```

### 4.2 프로모션 관리 API

#### 프로모션 생성
```kotlin
@PostMapping("/promotions")
fun createPromotion(@RequestBody request: CreatePromotionRequest): PromotionResponse
```

#### 프로모션 조회
```kotlin
@GetMapping("/promotions/{id}")
fun getPromotion(@PathVariable id: String): PromotionResponse

@GetMapping("/promotions")
fun getPromotions(@RequestParam filters: PromotionFilters): List<PromotionResponse>
```

#### 프로모션 적용
```kotlin
@PostMapping("/carts/{cartId}/promotions")
fun applyPromotion(
    @PathVariable cartId: String,
    @RequestBody request: ApplyPromotionRequest
): CalculateCartResponse
```

---

## 5. 데이터베이스 설계

### 5.1 테이블 구조

#### promotions 테이블
```sql
CREATE TABLE promotions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    type VARCHAR(50) NOT NULL,
    discount_policy JSON NOT NULL,
    conditions JSON NOT NULL,
    priority INT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    valid_from TIMESTAMP NOT NULL,
    valid_to TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### coupons 테이블
```sql
CREATE TABLE coupons (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) UNIQUE NOT NULL,
    promotion_id BIGINT NOT NULL,
    user_id BIGINT,
    is_used BOOLEAN DEFAULT FALSE,
    used_at TIMESTAMP NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (promotion_id) REFERENCES promotions(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

#### applied_promotions 테이블
```sql
CREATE TABLE applied_promotions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cart_id BIGINT NOT NULL,
    promotion_id BIGINT NOT NULL,
    discount_amount DECIMAL(10,2) NOT NULL,
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cart_id) REFERENCES carts(id),
    FOREIGN KEY (promotion_id) REFERENCES promotions(id)
);
```

### 5.2 인덱스 설계

```sql
-- 성능 최적화를 위한 인덱스
CREATE INDEX idx_promotions_type_active ON promotions(type, is_active);
CREATE INDEX idx_promotions_valid_period ON promotions(valid_from, valid_to);
CREATE INDEX idx_coupons_code ON coupons(code);
CREATE INDEX idx_coupons_user ON coupons(user_id, is_used);
CREATE INDEX idx_applied_promotions_cart ON applied_promotions(cart_id);
```

---

## 6. 비즈니스 로직 설계

### 6.1 프로모션 엔진 설계

#### PromotionEngine
```kotlin
@Component
class PromotionEngine(
    private val promotionRepository: PromotionRepository,
    private val discountCalculator: DiscountCalculator
) {
    
    fun applyPromotions(
        cart: Cart,
        user: User,
        paymentMethod: String?,
        appliedCoupons: List<Coupon>
    ): PromotionResult {
        // 1. 적용 가능한 프로모션 조회
        val availablePromotions = findAvailablePromotions(cart, user, paymentMethod)
        
        // 2. 우선순위별 정렬
        val sortedPromotions = sortByPriority(availablePromotions)
        
        // 3. 중복 규칙 적용
        val applicablePromotions = applyExclusivityRules(sortedPromotions, appliedCoupons)
        
        // 4. 할인 계산
        return calculateDiscounts(cart, applicablePromotions)
    }
    
    private fun findAvailablePromotions(
        cart: Cart,
        user: User,
        paymentMethod: String?
    ): List<Promotion> {
        return promotionRepository.findActivePromotions()
            .filter { promotion -> isPromotionApplicable(promotion, cart, user, paymentMethod) }
    }
    
    private fun isPromotionApplicable(
        promotion: Promotion,
        cart: Cart,
        user: User,
        paymentMethod: String?
    ): Boolean {
        return promotion.conditions.all { condition ->
            when (condition) {
                is MinimumAmount -> cart.meetsMinimumAmount(condition.amount)
                is MinimumQuantity -> cart.meetsMinimumQuantity(Quantity(condition.quantity))
                is CategoryCondition -> cart.hasCategory(condition.category)
                is BrandCondition -> cart.hasBrand(condition.brand)
                is UserTypeCondition -> user.membershipLevel == condition.userType
                is PaymentMethodCondition -> paymentMethod == condition.paymentMethod
            }
        }
    }
}
```

### 6.2 할인 계산기 설계

#### DiscountCalculator
```kotlin
@Component
class DiscountCalculator {
    
    fun calculateDiscount(
        cart: Cart,
        promotion: Promotion
    ): DiscountResult {
        return when (promotion.discountPolicy) {
            is PercentageDiscount -> calculatePercentageDiscount(cart, promotion)
            is FixedAmountDiscount -> calculateFixedAmountDiscount(cart, promotion)
            is BuyXGetYDiscount -> calculateBuyXGetYDiscount(cart, promotion)
            is FreeShipping -> calculateFreeShipping(cart, promotion)
        }
    }
    
    private fun calculatePercentageDiscount(
        cart: Cart,
        promotion: Promotion
    ): DiscountResult {
        val applicableItems = getApplicableItems(cart, promotion)
        val subtotal = applicableItems.sumOf { it.totalPrice.amount }
        val discountAmount = subtotal * promotion.discountPolicy.percentage / 100
        
        return DiscountResult(
            discountAmount = Money(discountAmount),
            appliedItems = applicableItems,
            description = "${promotion.discountPolicy.percentage}% 할인"
        )
    }
    
    private fun calculateFixedAmountDiscount(
        cart: Cart,
        promotion: Promotion
    ): DiscountResult {
        val applicableItems = getApplicableItems(cart, promotion)
        val subtotal = applicableItems.sumOf { it.totalPrice.amount }
        val discountAmount = minOf(subtotal, promotion.discountPolicy.amount.amount)
        
        return DiscountResult(
            discountAmount = Money(discountAmount),
            appliedItems = applicableItems,
            description = "${promotion.discountPolicy.amount.amount}원 할인"
        )
    }
}
```

### 6.3 우선순위 및 중복 규칙 처리

#### ExclusivityRuleEngine
```kotlin
@Component
class ExclusivityRuleEngine {
    
    fun applyExclusivityRules(
        promotions: List<Promotion>,
        appliedCoupons: List<Coupon>
    ): List<Promotion> {
        val result = mutableListOf<Promotion>()
        val usedTypes = mutableSetOf<PromotionType>()
        
        for (promotion in promotions.sortedBy { it.priority.value }) {
            if (canApplyPromotion(promotion, usedTypes, appliedCoupons)) {
                result.add(promotion)
                usedTypes.add(promotion.type)
            }
        }
        
        return result
    }
    
    private fun canApplyPromotion(
        promotion: Promotion,
        usedTypes: Set<PromotionType>,
        appliedCoupons: List<Coupon>
    ): Boolean {
        // 신규 고객 할인은 다른 모든 할인과 중복 불가
        if (promotion.type == PromotionType.NEW_CUSTOMER_DISCOUNT && usedTypes.isNotEmpty()) {
            return false
        }
        
        // 쿠폰은 1개만 사용 가능
        if (promotion.type == PromotionType.COUPON_DISCOUNT && appliedCoupons.isNotEmpty()) {
            return false
        }
        
        // 세트 할인은 카테고리 할인과 중복 불가
        if (promotion.type == PromotionType.CATEGORY_DISCOUNT && 
            usedTypes.contains(PromotionType.CART_DISCOUNT)) {
            return false
        }
        
        return true
    }
}
```

---

## 7. 성능 및 확장성

### 7.1 성능 최적화

#### 캐싱 전략
```kotlin
@Service
class CachedPromotionService(
    private val promotionRepository: PromotionRepository,
    private val cacheManager: CacheManager
) {
    
    @Cacheable("active-promotions")
    fun getActivePromotions(): List<Promotion> {
        return promotionRepository.findActivePromotions()
    }
    
    @CacheEvict("active-promotions", allEntries = true)
    fun invalidatePromotionCache() {
        // 캐시 무효화
    }
}
```

#### 비동기 처리
```kotlin
@Service
class AsyncPromotionService {
    
    @Async
    fun preloadPromotions() {
        // 프로모션 데이터 미리 로드
    }
    
    @Async
    fun publishPromotionEvent(event: PromotionEvent) {
        // 프로모션 이벤트 발행
    }
}
```

### 7.2 확장성 고려사항

#### 정책 기반 확장
```kotlin
interface PromotionPolicy {
    fun isApplicable(cart: Cart, user: User): Boolean
    fun calculateDiscount(cart: Cart): DiscountResult
}

@Component
class NewCustomerPolicy : PromotionPolicy {
    override fun isApplicable(cart: Cart, user: User): Boolean {
        return user.isNewCustomer && cart.totalAmount >= Money(50000)
    }
    
    override fun calculateDiscount(cart: Cart): DiscountResult {
        return DiscountResult(Money(15000), "신규 고객 할인")
    }
}
```

#### 이벤트 기반 아키텍처
```kotlin
@EventListener
class PromotionEventHandler {
    
    @EventListener
    fun handleCartUpdated(event: CartUpdatedEvent) {
        // 장바구니 업데이트 시 프로모션 재계산
    }
    
    @EventListener
    fun handlePromotionCreated(event: PromotionCreatedEvent) {
        // 새 프로모션 생성 시 캐시 무효화
    }
}
```

---

## 8. 구현 계획

### 8.1 Phase 1: 기본 프로모션 시스템 (2주)
- [ ] 도메인 모델 구현
- [ ] 기본 프로모션 엔진 구현
- [ ] 단순 할인 정책 구현 (퍼센트, 고정금액)
- [ ] 기본 API 구현

### 8.2 Phase 2: 고급 프로모션 기능 (2주)
- [ ] 복합 조건 프로모션 구현
- [ ] 우선순위 및 중복 규칙 처리
- [ ] 쿠폰 시스템 구현
- [ ] 관리자 API 구현

### 8.3 Phase 3: 최적화 및 확장 (1주)
- [ ] 성능 최적화 (캐싱, 인덱싱)
- [ ] 이벤트 기반 아키텍처 적용
- [ ] 모니터링 및 로깅 추가
- [ ] 테스트 커버리지 확보

### 8.4 Phase 4: 운영 및 모니터링 (1주)
- [ ] 프로모션 사용률 분석
- [ ] A/B 테스트 기능
- [ ] 알림 시스템 연동
- [ ] 문서화 완료

---

## 9. 테스트 전략

### 9.1 단위 테스트
- 도메인 모델 테스트
- 비즈니스 로직 테스트
- 프로모션 엔진 테스트

### 9.2 통합 테스트
- API 엔드포인트 테스트
- 데이터베이스 연동 테스트
- 외부 시스템 연동 테스트

### 9.3 성능 테스트
- 대용량 장바구니 처리 테스트
- 동시 사용자 처리 테스트
- 메모리 사용량 모니터링

---

## 10. 모니터링 및 로깅

### 10.1 메트릭 수집
- 프로모션 적용률
- 할인 금액 통계
- API 응답 시간
- 에러 발생률

### 10.2 로깅 전략
- 프로모션 적용 로그
- 할인 계산 과정 로그
- 성능 관련 로그
- 에러 및 예외 로그

---

## 11. 보안 고려사항

### 11.1 데이터 보안
- 프로모션 정책 암호화
- 사용자 정보 보호
- 결제 정보 보안

### 11.2 접근 제어
- 관리자 권한 관리
- API 접근 제한
- 감사 로그 기록

---

이 설계 문서는 PRD의 요구사항을 바탕으로 Clean Architecture 원칙을 적용하여 확장 가능하고 유지보수가 용이한 프로모션 시스템을 구축하기 위한 상세한 가이드입니다.
