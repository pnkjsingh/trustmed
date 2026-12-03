import React from 'react';
import { Link } from 'react-router-dom';
import '../style/Navbar.css'; // CSS import here

function Navbar() {
  return (
    <nav className="navbar">
      <div className="navbar-logo">Trustmed</div>
      <ul className="navbar-links">
        <li><Link to="/">Home</Link></li>
        <li><Link to="/services">Service</Link></li>
        <li><Link to="/about">About Us</Link></li>
        <li><Link to="/contact">Contact Us</Link></li>
        <li><Link to="/login">Login</Link></li>
      </ul>
    </nav>
  );
}

export default Navbar;
