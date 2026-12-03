import React, { useState } from 'react';
import axios from 'axios';
import {
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend,
} from 'recharts';
import './ChartStyles.css';

const ClaimsWithinDateRangeChart = () => {
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');

  const fetchClaims = () => {
    if (!startDate || !endDate) {
      setError('Please select both start and end dates.');
      return;
    }

    setLoading(true);
    setError(null);

    axios.get(`http://localhost:8027/api/reports/claims/by-date?startDate=${startDate}&endDate=${endDate}`)
      .then(response => {
        setClaims(response.data);
        setLoading(false);
      })
      .catch(() => {
        setError("Failed to fetch claims by date range.");
        setLoading(false);
      });
  };

  return (
    <div className="chart-container">
      <h2>Claims Within Date Range (Chart)</h2>

      <div className="chart-controls">
        <label className="search-label">Start Date: </label>
        <input
          type="date"
          value={startDate}
          onChange={(e) => setStartDate(e.target.value)}
          className="date-input"
        />
        <label className="search-label">End Date: </label>
        <input
          type="date"
          value={endDate}
          onChange={(e) => setEndDate(e.target.value)}
          className="date-input"
        />
        <button onClick={fetchClaims} className="search-button">Search</button>
      </div>

      {loading && <p>Loading...</p>}
      {error && <p style={{ color: 'red' }}>{error}</p>}

      {!loading && !error && claims.length > 0 ? (
        <ResponsiveContainer width="100%" height={400}>
          <LineChart data={claims} margin={{ top: 20, right: 30, left: 0, bottom: 5 }}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="claimDate" />
            <YAxis />
            <Tooltip />
            <Legend />
            <Line type="monotone" dataKey="claimAmount" stroke="#8884d8" name="Claim Amount" />
          </LineChart>
        </ResponsiveContainer>
      ) : (
        !loading && claims.length === 0 && <p style={{ color: 'Red' }}>No claims found.</p>
      )}
    </div>
  );
};

export default ClaimsWithinDateRangeChart;
