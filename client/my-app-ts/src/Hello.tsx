import React, { useState, useEffect } from 'react';
import './Hello.css';

const Hello: React.FC = () => {
  const [message, setMessage] = useState<string>('');
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string>('');

  useEffect(() => {
    const fetchHello = async () => {
      try {
        setLoading(true);
        setError('');
        
        const response = await fetch('http://localhost:8080/hello');
        
        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const data = await response.text();
        setMessage(data);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'API 호출 중 오류가 발생했습니다.');
      } finally {
        setLoading(false);
      }
    };

    fetchHello();
  }, []);

  const handleRetry = () => {
    setLoading(true);
    setError('');
    setMessage('');
    
    const fetchHello = async () => {
      try {
        const response = await fetch('http://localhost:8080/hello');
        
        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const data = await response.text();
        setMessage(data);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'API 호출 중 오류가 발생했습니다.');
      } finally {
        setLoading(false);
      }
    };

    fetchHello();
  };

  return (
    <div className="hello-container">
      <h1 className="hello-title">Hello Page</h1>
      
      <div className="hello-content">
        {loading && (
          <div className="loading">
            <div className="spinner"></div>
            <p>API를 호출하는 중...</p>
          </div>
        )}
        
        {error && (
          <div className="error">
            <p>❌ 오류: {error}</p>
            <button onClick={handleRetry} className="retry-button">
              다시 시도
            </button>
          </div>
        )}
        
        {message && !loading && !error && (
          <div className="success">
            <p>✅ API 응답:</p>
            <div className="message-box">
              {message}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default Hello;
