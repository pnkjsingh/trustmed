import React, { useState } from 'react';
import axios from 'axios';
import {
  BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid, Legend,
} from 'recharts';
import './ChartStyles.css';

const ClaimsByInsuranceCompanyChart = () => {
  const [company, setCompany] = useState('');
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const fetchClaims = () => {
    if (!company.trim()) {
      setError('Please enter an insurance company name.');
      return;
    }

    setLoading(true);
    setError(null);
    axios
      .get(`http://localhost:8027/api/reports/claims/by-insurance?company=${encodeURIComponent(company)}`)
      .then((response) => {
        setClaims(response.data);
        setLoading(false);
      })
      .catch(() => {
        setError('Failed to fetch claims by insurance company.');
        setLoading(false);
      });
  };

  return (
    <div className="chart-container">
      <h2>Claims by Insurance Company (Chart)</h2>
      
      <div className="chart-controls">
        <input
          type="text"
          placeholder="Enter insurance company"
          value={company}
          onChange={(e) => setCompany(e.target.value)}
          className="search-select"
        />
        <button onClick={fetchClaims} className="search-button">
          Search
        </button>
      </div>

      {loading && <p>Loading...</p>}
      {error && <p style={{ color: 'red' }}>{error}</p>}

      {!loading && !error && claims.length > 0 ? (
        <ResponsiveContainer width="100%" height={400}>
          <BarChart data={claims} margin={{ top: 20, right: 30, left: 0, bottom: 5 }}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="claimNumber" />
            <YAxis />
            <Tooltip />
            <Legend />
            <Bar dataKey="claimAmount" fill="#007bff" name="Claim Amount" />
          </BarChart>
        </ResponsiveContainer>
      ) : (
        !loading && claims.length === 0 && <p style={{ color: 'Red' }}>No claims found.</p>
      )}
    </div>
  );
};

export default ClaimsByInsuranceCompanyChart;
