import React from 'react';
import { useNavigate } from 'react-router-dom';
import '../style/NotFound.css'; // Import the CSS

function NotFound() {
  const navigate = useNavigate();

  return (
    <div className="notfound-container">
      <h1 className="notfound-title">404</h1>
      <h2 className="notfound-subtitle">Oops! Page Not Found</h2>
      <p className="notfound-message">
        The page you're looking for doesn't exist or has been moved.
      </p>
      <button className="notfound-button" onClick={() => navigate('/')}>
        Go to Home
      </button>
    </div>
  );
}

export default NotFound;
