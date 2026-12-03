import React, { useState } from 'react';
import axios from 'axios';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend,
} from 'recharts';
import './ChartStyles.css';

const ClaimsByPolicyNumberChart = () => {
  const [policyNumber, setPolicyNumber] = useState('');
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const fetchClaimsByPolicyNumber = () => {
    if (!policyNumber) {
      setError('Please enter a policy number.');
      return;
    }

    setLoading(true);
    setError(null);

    axios.get(`http://localhost:8027/api/reports/claims/by-policy-number?policyNumber=${policyNumber}`)
      .then(response => {
        setClaims(response.data);
        setLoading(false);
      })
      .catch(() => {
        setError("Failed to fetch claims by policy number.");
        setLoading(false);
      });
  };

  return (
    <div className="chart-container">
      <h2>Claims by Policy Number (Chart)</h2>

      <div className="chart-controls">
        <label className="search-label">Policy Number: </label>
        <input
          type="text"
          value={policyNumber}
          onChange={(e) => setPolicyNumber(e.target.value)}
          className="search-input"
        />
        <button onClick={fetchClaimsByPolicyNumber} className="search-button">Search</button>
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
            <Bar dataKey="claimAmount" fill="#82ca9d" name="Claim Amount" />
          </BarChart>
        </ResponsiveContainer>
      ) : (
        !loading && claims.length === 0 && <p style={{ color: 'Red' }}>No claims found.</p>
      )}
    </div>
  );
};

export default ClaimsByPolicyNumberChart;
