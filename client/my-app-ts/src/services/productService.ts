// 상품 관련 API 서비스
const BASE_URL = 'http://localhost:8080';

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  stock: number;
  category: string;
  brand: string;
  imageUrl: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ApiResponse<T> {
  data: T;
  status: number;
  message: string;
}

export interface ApiError {
  error: string;
  status: number;
  timestamp: string;
  path?: string;
  details?: string;
}

// 모든 상품 목록 조회
export const getProducts = async (): Promise<Product[]> => {
  try {
    const response = await fetch(`${BASE_URL}/api/products`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      const errorData: ApiError = await response.json();
      throw new Error(errorData.error || '상품 목록을 불러오는데 실패했습니다.');
    }

    const products: Product[] = await response.json();
    return products;
  } catch (error) {
    console.error('상품 목록 조회 오류:', error);
    throw error;
  }
};

// 특정 상품 조회
export const getProduct = async (id: number): Promise<Product> => {
  try {
    const response = await fetch(`${BASE_URL}/api/products/${id}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      const errorData: ApiError = await response.json();
      throw new Error(errorData.error || '상품 정보를 불러오는데 실패했습니다.');
    }

    const product: Product = await response.json();
    return product;
  } catch (error) {
    console.error('상품 조회 오류:', error);
    throw error;
  }
};

// 상품 검색
export const searchProducts = async (params: {
  category?: string;
  keyword?: string;
}): Promise<Product[]> => {
  try {
    const searchParams = new URLSearchParams();
    if (params.category) searchParams.append('category', params.category);
    if (params.keyword) searchParams.append('keyword', params.keyword);

    const response = await fetch(`${BASE_URL}/api/products/search?${searchParams}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      const errorData: ApiError = await response.json();
      throw new Error(errorData.error || '상품 검색에 실패했습니다.');
    }

    const products: Product[] = await response.json();
    return products;
  } catch (error) {
    console.error('상품 검색 오류:', error);
    throw error;
  }
};
