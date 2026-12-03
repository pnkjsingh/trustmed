import React, { useState } from 'react';
import axios from 'axios';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend,
} from 'recharts';
import './ChartStyles.css';

const ClaimsByAssignedPersonChart = () => {
  const [assignedTo, setAssignedTo] = useState('');
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const fetchClaimsByAssignedPerson = () => {
    if (!assignedTo.trim()) {
      setError('Please enter an assigned person name.');
      return;
    }

    setLoading(true);
    setError(null);

    axios.get(`http://localhost:8027/api/reports/claims/by-assigned-person?assignedTo=${encodeURIComponent(assignedTo)}`)
      .then(response => {
        setClaims(response.data);
        setLoading(false);
      })
      .catch(() => {
        setError("Failed to fetch claims by assigned person.");
        setLoading(false);
      });
  };

  return (
    <div className="chart-container">
      <h2>Claims by Assigned Person (Chart)</h2>

      <div className="chart-controls">
        <label className="search-label">Assigned To: </label>
        <input
          type="text"
          value={assignedTo}
          onChange={(e) => setAssignedTo(e.target.value)}
          className="search-input"
        />
        <button onClick={fetchClaimsByAssignedPerson} className="search-button">Search</button>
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
            <Bar dataKey="claimAmount" fill="#8884d8" name="Claim Amount" />
          </BarChart>
        </ResponsiveContainer>
      ) : (
        !loading && claims.length === 0 && <p style={{ color: 'Red' }}>No claims found.</p>
      )}
    </div>
  );
};

export default ClaimsByAssignedPersonChart;
