import React, { useState, useEffect } from 'react';
import './Hello.css';

const Hello: React.FC = () => {
  const [data, setData] = useState<string | null>(null);
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  const fetchHelloData = async () => {
    setLoading(true);
    setError(null);
    
    try {
      const response = await fetch('http://localhost:8080/hello');
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      
      const result: string = await response.text();
      setData(result);
    } catch (err) {
      setError(err instanceof Error ? err.message : '알 수 없는 오류가 발생했습니다.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchHelloData();
  }, []);

  return (
    <div className="hello-container">
      <h1>Hello Page</h1>
      
      <div className="hello-content">
        {loading && (
          <div className="loading">
            <div className="spinner"></div>
            <p>데이터를 불러오는 중...</p>
          </div>
        )}
        
        {error && (
          <div className="error">
            <h3>오류가 발생했습니다:</h3>
            <p>{error}</p>
            <button onClick={fetchHelloData} className="retry-button">
              다시 시도
            </button>
          </div>
        )}
        
        {data && !loading && !error && (
          <div className="success">
            <h3>API 응답 결과:</h3>
            <div className="response-box">
              <p><strong>응답:</strong> {data}</p>
            </div>
            <button onClick={fetchHelloData} className="refresh-button">
              새로고침
            </button>
          </div>
        )}
      </div>
    </div>
  );
};

export default Hello;
