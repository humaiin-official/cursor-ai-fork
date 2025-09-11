import React from 'react';
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import logo from './logo.svg';
import Hello from './Hello';
import './App.css';

function App() {
  return (
    <Router>
      <div className="App">
        <header className="App-header">
          <img src={logo} className="App-logo" alt="logo" />
          <nav className="App-nav">
            <Link to="/" className="App-link">Home</Link>
            <Link to="/hello" className="App-link">Hello</Link>
          </nav>
        </header>
        
        <main className="App-main">
          <Routes>
            <Route path="/" element={
              <div className="home-content">
                <h2>Welcome to React App</h2>
                <p>
                  Edit <code>src/App.tsx</code> and save to reload.
                </p>
                <a
                  className="App-link"
                  href="https://reactjs.org"
                  target="_blank"
                  rel="noopener noreferrer"
                >
                  Learn React
                </a>
              </div>
            } />
            <Route path="/hello" element={<Hello />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;
