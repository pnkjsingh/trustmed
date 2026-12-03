import React, { useState } from 'react';
import api from '../api/axios';
import '../style/ContactUs.css';

function ContactUs() {
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    mob: '',
    subject: '',
    address: '',
    message: '',
  });

  const [responseMessage, setResponseMessage] = useState('');
  const [error, setError] = useState('');

  const handleChange = (e) => {
    setFormData(prev => ({
      ...prev,
      [e.target.name]: e.target.value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!formData.name || !formData.email || !formData.mob || !formData.message) {
      setError('Please fill in all required fields.');
      setResponseMessage('');
      return;
    }

    try {
      const res = await api.post('/contact/save', formData);
      setResponseMessage(res.data.message || 'Contact submitted successfully');
      setError('');
      setFormData({
        name: '', email: '', mob: '',
        subject: '', address: '', message: ''
      });
    } catch (err) {
      console.error('Axios Error:', err);
      const msg = err.response?.data?.message || err.message || 'Server error. Please try again later.';
      setError(msg);
      setResponseMessage('');
    }
  };

  return (
    <div className="contact-container">

      <header className="hero-header">
        <h1 className='home-title'>Welcome to Trustmade</h1>
        <p className='home-subtitle'>Secure. Efficient. Transparent Claims Investigation System.</p>
      </header>

      <form className="contact-form" onSubmit={handleSubmit}>
        <h2>Contact Us</h2>
        <input type="text" name="name" placeholder="Full Name *" value={formData.name} onChange={handleChange} required />
        <input type="email" name="email" placeholder="Email *" value={formData.email} onChange={handleChange} required />
        <input type="tel" name="mob" placeholder="Mobile Number *" value={formData.mob} onChange={handleChange} required />
        <input type="text" name="subject" placeholder="Subject" value={formData.subject} onChange={handleChange} />
        <input type="text" name="address" placeholder="Address" value={formData.address} onChange={handleChange} />
        <textarea name="message" placeholder="Message *" value={formData.message} onChange={handleChange} required />
        <button type="submit">Send</button>
      </form>

      {responseMessage && <p className="success-message">{responseMessage}</p>}
      {error && <p className="error-message">{error}</p>}

      <footer className="footer">
        <p>&copy; 2025 Trustmade. All rights reserved.</p>
      </footer>
    </div>
  );

}

export default ContactUs;
