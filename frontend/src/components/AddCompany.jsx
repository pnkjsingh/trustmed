// src/components/AddCompany.jsx
import React, { useState } from 'react';
import axios from 'axios';
import '../style/CreateClaimCase.css';

const AddCompany = () => {
  const [formData, setFormData] = useState({
    companyName: '',
    contactEmail: '',
    address: '',
    contactNumber: '',
    website: '',
    joiningDate: '',
  });

  const [message, setMessage] = useState('');
  const [status, setStatus] = useState('');

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();

    axios.post('http://localhost:8010/api/companies', formData)
      .then(response => {
        if (response.data.statusCode === 201) {
          setMessage(response.data.message);
          setStatus('success');
          setFormData({
            companyName: '',
            contactEmail: '',
            address: '',
            contactNumber: '',
            website: '',
            joiningDate: '',
          });
        } else {
          setMessage('Unexpected response.');
          setStatus('error');
        }
      })
      .catch(error => {
        if (error.response && error.response.status === 409) {
          setMessage(error.response.data.message);
        } else {
          setMessage('Server error or invalid data.');
        }
        setStatus('error');
      });
  };

  return (
    <div className="create-claim-container">
      <h2>Add Company</h2>
      {message && <div className={`message ${status}`}>{message}</div>}

      <form onSubmit={handleSubmit} className="claim-form">
        <div className="form-group">
          <label>Company Name</label>
          <input
            type="text"
            name="companyName"
            value={formData.companyName}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Contact Email</label>
          <input
            type="text"
            name="contactEmail"
            value={formData.contactEmail}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Address</label>
          <input
            type="text"
            name="address"
            value={formData.address}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>contact Number</label>
          <input
            type="text"
            name="contactNumber"
            value={formData.contactNumber}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Website</label>
          <input
            type="text"
            name="website"
            value={formData.website}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Joining Date </label>
          <input
            type="date"
            name="joiningDate"
            value={formData.joiningDate}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-button">
          <button type="submit">Add Compant</button>
        </div>
      </form>
    </div>
  );
};

export default AddCompany;
