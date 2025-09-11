import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import './Navbar.css';

const Navbar: React.FC = () => {
  const location = useLocation();

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-brand">
          <span className="brand-icon">🚀</span>
          <span className="brand-text">My App</span>
        </Link>
        
        <div className="navbar-menu">
          <Link 
            to="/" 
            className={`navbar-link ${location.pathname === '/' ? 'active' : ''}`}
          >
            <span className="link-icon">🏠</span>
            <span className="link-text">홈</span>
          </Link>
          
          <Link 
            to="/hello" 
            className={`navbar-link ${location.pathname === '/hello' ? 'active' : ''}`}
          >
            <span className="link-icon">👋</span>
            <span className="link-text">Hello</span>
          </Link>
          
          <Link 
            to="/products" 
            className={`navbar-link ${location.pathname === '/products' ? 'active' : ''}`}
          >
            <span className="link-icon">🛍️</span>
            <span className="link-text">상품목록</span>
          </Link>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
