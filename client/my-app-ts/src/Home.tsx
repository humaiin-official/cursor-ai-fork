import React from 'react';
import { Link } from 'react-router-dom';
import './Home.css';

const Home: React.FC = () => {
  return (
    <div className="home-container">
      <div className="home-content">
        <h1 className="home-title">Welcome to My App</h1>
        <p className="home-description">
          React TypeScript 애플리케이션에 오신 것을 환영합니다!
        </p>
        
        <div className="home-actions">
          <Link to="/hello" className="hello-link">
            <div className="link-content">
              <span className="link-icon">👋</span>
              <div className="link-text">
                <h3>Hello Page</h3>
                <p>API 호출 테스트 페이지로 이동</p>
              </div>
            </div>
          </Link>
        </div>
        
        <div className="home-features">
          <div className="feature">
            <span className="feature-icon">⚡</span>
            <h4>빠른 로딩</h4>
            <p>최적화된 React 컴포넌트</p>
          </div>
          <div className="feature">
            <span className="feature-icon">🔧</span>
            <h4>TypeScript</h4>
            <p>타입 안전성 보장</p>
          </div>
          <div className="feature">
            <span className="feature-icon">🌐</span>
            <h4>API 연동</h4>
            <p>RESTful API 호출 지원</p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Home;
