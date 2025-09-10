-- 프로모션 시스템 데이터베이스 스키마

-- 프로모션 테이블
CREATE TABLE promotions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    promotion_id VARCHAR(255) NOT NULL UNIQUE,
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

-- 적용된 프로모션 테이블 (장바구니에 적용된 프로모션 추적)
CREATE TABLE applied_promotions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cart_id VARCHAR(255) NOT NULL,
    promotion_id VARCHAR(255) NOT NULL,
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    discount_amount DECIMAL(19,2) NOT NULL,
    FOREIGN KEY (promotion_id) REFERENCES promotions(promotion_id)
);

-- 인덱스 생성
CREATE INDEX idx_promotions_type ON promotions(type);
CREATE INDEX idx_promotions_active ON promotions(is_active);
CREATE INDEX idx_promotions_valid_period ON promotions(valid_from, valid_to);
CREATE INDEX idx_promotions_priority ON promotions(priority);
CREATE INDEX idx_applied_promotions_cart_id ON applied_promotions(cart_id);
CREATE INDEX idx_applied_promotions_promotion_id ON applied_promotions(promotion_id);
