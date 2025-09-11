import React from 'react';
import { Product } from './services/productService';
import './ProductCard.css';

interface ProductCardProps {
  product: Product;
  onProductClick?: (product: Product) => void;
}

const ProductCard: React.FC<ProductCardProps> = ({ product, onProductClick }) => {
  const formatPrice = (price: number): string => {
    return new Intl.NumberFormat('ko-KR', {
      style: 'currency',
      currency: 'KRW',
    }).format(price);
  };

  const handleClick = () => {
    if (onProductClick) {
      onProductClick(product);
    }
  };

  return (
    <div className="product-card" onClick={handleClick}>
      <div className="product-image">
        {product.imageUrl ? (
          <img src={product.imageUrl} alt={product.name} />
        ) : (
          <div className="no-image">이미지 없음</div>
        )}
        {!product.isActive && (
          <div className="inactive-badge">판매 중단</div>
        )}
      </div>
      <div className="product-info">
        <h3 className="product-name">{product.name}</h3>
        <p className="product-description">{product.description}</p>
        <div className="product-details">
          <span className="product-brand">{product.brand}</span>
          <span className="product-category">{product.category}</span>
        </div>
        <div className="product-price">
          <span className="price">{formatPrice(product.price)}</span>
          <span className="stock">재고: {product.stock}개</span>
        </div>
      </div>
    </div>
  );
};

export default ProductCard;
