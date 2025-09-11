import React, { useState, useEffect } from 'react';
import ProductCard from './ProductCard';
import { Product, getProducts, searchProducts } from './services/productService';
import './ProductList.css';

const ProductList: React.FC = () => {
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [searchKeyword, setSearchKeyword] = useState<string>('');
  const [selectedCategory, setSelectedCategory] = useState<string>('');
  const [categories, setCategories] = useState<string[]>([]);

  // 상품 목록 로드
  const loadProducts = async () => {
    try {
      setLoading(true);
      setError(null);
      const productList = await getProducts();
      setProducts(productList);
      
      // 카테고리 목록 추출
      const uniqueCategories = Array.from(new Set(productList.map(p => p.category).filter(Boolean)));
      setCategories(uniqueCategories);
    } catch (err) {
      setError(err instanceof Error ? err.message : '상품 목록을 불러오는데 실패했습니다.');
    } finally {
      setLoading(false);
    }
  };

  // 검색 실행
  const handleSearch = async () => {
    if (!searchKeyword.trim() && !selectedCategory) {
      loadProducts();
      return;
    }

    try {
      setLoading(true);
      setError(null);
      const searchResults = await searchProducts({
        keyword: searchKeyword.trim() || undefined,
        category: selectedCategory || undefined,
      });
      setProducts(searchResults);
    } catch (err) {
      setError(err instanceof Error ? err.message : '검색에 실패했습니다.');
    } finally {
      setLoading(false);
    }
  };

  // 상품 클릭 핸들러
  const handleProductClick = (product: Product) => {
    console.log('상품 클릭:', product);
    // TODO: 상품 상세 페이지로 이동 또는 모달 표시
  };

  // 초기 로드
  useEffect(() => {
    loadProducts();
  }, []);

  // 검색어 변경 시 자동 검색 (디바운스)
  useEffect(() => {
    const timer = setTimeout(() => {
      if (searchKeyword.trim() || selectedCategory) {
        handleSearch();
      }
    }, 500);

    return () => clearTimeout(timer);
  }, [searchKeyword, selectedCategory]);

  return (
    <div className="product-list-container">
      <div className="product-list-header">
        <h1>상품 목록</h1>
        
        {/* 검색 및 필터 */}
        <div className="search-filters">
          <div className="search-input-group">
            <input
              type="text"
              placeholder="상품명으로 검색..."
              value={searchKeyword}
              onChange={(e) => setSearchKeyword(e.target.value)}
              className="search-input"
            />
            <button onClick={handleSearch} className="search-button">
              검색
            </button>
          </div>
          
          <select
            value={selectedCategory}
            onChange={(e) => setSelectedCategory(e.target.value)}
            className="category-select"
          >
            <option value="">전체 카테고리</option>
            {categories.map((category) => (
              <option key={category} value={category}>
                {category}
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* 로딩 상태 */}
      {loading && (
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p>상품을 불러오는 중...</p>
        </div>
      )}

      {/* 오류 상태 */}
      {error && (
        <div className="error-container">
          <p className="error-message">{error}</p>
          <button onClick={loadProducts} className="retry-button">
            다시 시도
          </button>
        </div>
      )}

      {/* 상품 목록 */}
      {!loading && !error && (
        <>
          {products.length === 0 ? (
            <div className="no-products">
              <p>검색 결과가 없습니다.</p>
            </div>
          ) : (
            <>
              <div className="product-count">
                총 {products.length}개의 상품이 있습니다.
              </div>
              <div className="product-grid">
                {products.map((product) => (
                  <ProductCard
                    key={product.id}
                    product={product}
                    onProductClick={handleProductClick}
                  />
                ))}
              </div>
            </>
          )}
        </>
      )}
    </div>
  );
};

export default ProductList;
