// src/components/CreateAccount.jsx
import React, { useState } from 'react';
import axios from 'axios';
import '../style/CreateAccount.css';

const CreateAccount = () => {
  const [formData, setFormData] = useState({
    userName: '',
    password: '',
    fullName: '',
    email: '',
    phoneNumber: '',
    // profilePicture: '',
    role: 'Investigator',
    active: 'Enable'
  });

  const [responseMsg, setResponseMsg] = useState('');
  const [isSuccess, setIsSuccess] = useState(null); // true/false for message color

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setResponseMsg('');
        try {
            const response = await axios.post('http://localhost:8015/user/create', formData);
            setIsSuccess(true);
            setResponseMsg(response.data.message);

            // ✅ Clear form only on success
            setFormData({
                userName: '',
                password: '',
                fullName: '',
                email: '',
                phoneNumber: '',
                // profilePicture: '',
                role: 'Investigator',
                active: 'Enable'
            });
        } catch (error) {
            setIsSuccess(false);
            setResponseMsg(error.response?.data?.message || 'Something went wrong.');

            // ❌ Do not clear form on error
        }
    };

// const handleSubmit = async (e) => {
//     e.preventDefault();
//     setResponseMsg('');
//     try {
//       const response = await axios.post('http://localhost:8015/user/create', formData);
//       setIsSuccess(true);
//       setResponseMsg(response.data.message);
//     } catch (error) {
//       setIsSuccess(false);
//       setResponseMsg(error.response?.data?.message || 'Something went wrong.');
//     }
//   };

  return (
    <div className="create-account-container">
      <h2>Create New Account</h2>
      <form onSubmit={handleSubmit} className="account-form">
        <label>Username:</label>
        <input type="text" name="userName" value={formData.userName} onChange={handleChange} required />

        <label>Password:</label>
        <input type="password" name="password" value={formData.password} onChange={handleChange} required />

        <label>Full Name:</label>
        <input type="text" name="fullName" value={formData.fullName} onChange={handleChange} />

        <label>Email:</label>
        <input type="email" name="email" value={formData.email} onChange={handleChange} required />

        <label>Phone Number:</label>
        <input type="tel" name="phoneNumber" pattern="[0-9]{10}" placeholder="Enter 10-digit number" value={formData.phoneNumber} onChange={handleChange} />

        {/* <label>Profile Picture URL:</label>
        <input type="text" name="profilePicture" placeholder="https://example.com/photo.jpg" value={formData.profilePicture} onChange={handleChange} /> */}

        <label>Role:</label>
        <select name="role" value={formData.role} onChange={handleChange}>
          <option value="Admin">Admin</option>
          <option value="Manager">Manager</option>
          <option value="Investigator">Investigator</option>
        </select>

        <label>Status:</label>
        <select name="active" value={formData.active} onChange={handleChange}>
          <option value="Enable">Enable</option>
          <option value="Disable">Disable</option>
        </select>

        <button type="submit">Create Account</button>

        {responseMsg && (
          <p className={`response-message ${isSuccess ? 'success' : 'error'}`}>
            {responseMsg}
          </p>
        )}
      </form>
    </div>
  );
};

export default CreateAccount;