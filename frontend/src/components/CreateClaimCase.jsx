// import React, { useState } from 'react';
import axios from 'axios';
import React, { useState, useEffect } from 'react';
import '../style/CreateClaimCase.css';

const CreateClaimCase = () => {
  const [formData, setFormData] = useState({
    policyNumber: '',
    insuredName: '',
    insuranceCompany: '',
    claimNumber: '',
    claimAmount: '',
    premiumAmount: '',
    claimType: '',
    claimDate: '',
    policyDate: '',
    assignedTo: ''
  });

  const [userNames, setUserNames] = useState([]);
  useEffect(() => {
    axios.get('http://localhost:8015/user/getAll/fullNames')
      .then(response => {
        if (response.data.statusCode === 200 && Array.isArray(response.data.data)) {
          setUserNames(response.data.data);
        }
      })
      .catch(() => {
        console.error("Failed to load assigned users.");
      });
  }, []);

  const [message, setMessage] = useState('');
  const [status, setStatus] = useState('');

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();

    axios.post('http://localhost:8010/api/claims/create', formData)
      .then(response => {
        if (response.data.statusCode === 201) {
          setMessage(response.data.message);
          setStatus('success');
          setFormData({
            policyNumber: '',
            insuredName: '',
            insuranceCompany: '',
            claimNumber: '',
            claimAmount: '',
            premiumAmount: '',
            claimType: '',
            idName: '',
            idNumber: '',
            claimDate: '',
            policyDate: '',
            assignedTo: ''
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
      <h2>Create Claim Case</h2>
      {message && <div className={`message ${status}`}>{message}</div>}

      <form onSubmit={handleSubmit} className="claim-form">
        <div className="form-group">
          <label>Policy Number</label>
          <input
            type="text"
            name="policyNumber"
            value={formData.policyNumber}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Insured Name</label>
          <input
            type="text"
            name="insuredName"
            value={formData.insuredName}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Insurance Company</label>
          <input type="text" name="insuranceCompany" value={formData.insuranceCompany} onChange={handleChange} required />
        </div>

        <div className="form-group">
          <label>Claim Number</label>
          <input type="text" name="claimNumber" value={formData.claimNumber} onChange={handleChange} required />
        </div>

        <div className="form-group">
          <label>Claim Amount</label>
          <input type="number" name="claimAmount" value={formData.claimAmount} onChange={handleChange} required />
        </div>

        <div className="form-group">
          <label>Premium Amount</label>
          <input type="number" name="premiumAmount" value={formData.premiumAmount} onChange={handleChange} required />
        </div>

        <div className="form-group">
          <label>Id Name</label>
          <select name="idName" value={formData.idName} onChange={handleChange} required className="assigned-dropdown">
            <option value="">Select Type</option>
            <option value="Aadhar Card">Aadhar Card</option>
            <option value="Pan Card">Pan Card</option>
            <option value="Voter Id">Voter Id</option>
            <option value="Driving Licence">Driving Licence</option>
          </select>
        </div>
 
        <div className="form-group">
          <label>Id Number</label>
          <input type="text" name="idNumber" value={formData.idNumber} onChange={handleChange} required />
        </div>
    
        <div className="form-group">
          <label>Claim Date</label>
          <input type="date" name="claimDate" value={formData.claimDate} onChange={handleChange} required />
        </div>

        <div className="form-group">
          <label>Policy Date</label>
          <input type="date" name="policyDate" value={formData.policyDate} onChange={handleChange} required />
        </div>

        <div className="form-group">
          <label>Claim Type</label>
          <select name="claimType" value={formData.claimType} onChange={handleChange} required className="assigned-dropdown">
            <option value="">Select Type</option>
            <option value="Cashless">Cashless</option>
            <option value="Reimbursement">Reimbursement</option>
          </select>
        </div>
        <div className="form-group">
          <label>Assigned To</label>
          <select name="assignedTo" value={formData.assignedTo} onChange={handleChange} required className="assigned-dropdown">
            <option value="">-- Select --</option>
            {userNames.map((name, index) => (
              <option key={index} value={name}>{name}</option>
            ))}
          </select>
        </div>
        <div className="form-button">
          <button type="submit">Create Claim</button>
        </div>
      </form>
    </div>
  );
};
export default CreateClaimCase;