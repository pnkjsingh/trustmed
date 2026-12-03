import React, { useState } from 'react';
import axios from 'axios';
import './ReportStyles.css';

const ClaimsWithinDateRange = () => {
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [currentPage, setCurrentPage] = useState(1);
  const recordsPerPage = 12;

  const fetchClaims = () => {
    if (!startDate || !endDate) return;

    setLoading(true);
    setError(null);

    axios.get(`http://localhost:8027/api/reports/claims/by-date?startDate=${startDate}&endDate=${endDate}`)
      .then(response => {
        setClaims(response.data);
        setCurrentPage(1); // Reset to first page
        setLoading(false);
      })
      .catch(() => {
        setError("Failed to fetch claims by date range.");
        setLoading(false);
      });
  };

  const handleExportCSV = () => {
    if (!claims.length) return;

    const headers = [
      'Claim Number',
      'Policy Number',
      'Claim Date',
      'Claim Type',
      'Claim Amount',
      'Assigned To'
    ];

    const rows = claims.map(claim => [
      claim.claimNumber,
      claim.policyNumber,
      claim.claimDate,
      claim.claimType,
      claim.claimAmount,
      claim.assignedTo
    ]);

    const csvContent = [headers.join(','), ...rows.map(row => row.join(','))].join('\n');
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'claims_by_date_range.csv';
    link.click();
    URL.revokeObjectURL(url);
  };

  const indexOfLast = currentPage * recordsPerPage;
  const indexOfFirst = indexOfLast - recordsPerPage;
  const currentClaims = claims.slice(indexOfFirst, indexOfLast);
  const totalPages = Math.ceil(claims.length / recordsPerPage);

  return (
    <div className="report-container">
      <h2>Claims Within Date Range</h2>

      <div style={{ marginBottom: '1rem' }}>
        <label className="search-label">Start Date: </label>
        <input
          type="date"
          value={startDate}
          onChange={(e) => setStartDate(e.target.value)}
          className="date-input"
        />
        <label style={{ marginLeft: '2rem' }} className="search-label">End Date: </label>
        <input
          type="date"
          value={endDate}
          onChange={(e) => setEndDate(e.target.value)}
          className="date-input"
        />
        <button onClick={fetchClaims} className="search-button">Search</button>
      </div>

      {claims.length > 0 && (
        <button className="export-button" onClick={handleExportCSV}>
          Export CSV
        </button>
      )}

      {loading && <p>Loading...</p>}
      {error && <p style={{ color: 'red' }}>{error}</p>}
      {!loading && !error && currentClaims.length > 0 ? (
        <>
          <table className="report-table">
            <thead>
              <tr>
                <th>Claim Number</th>
                <th>Policy Number</th>
                <th>Claim Date</th>
                <th>Claim Type</th>
                <th>Claim Amount</th>
                <th>Assigned To</th>
              </tr>
            </thead>
            <tbody>
              {currentClaims.map((claim, index) => (
                <tr key={index}>
                  <td>{claim.claimNumber}</td>
                  <td>{claim.policyNumber}</td>
                  <td>{claim.claimDate}</td>
                  <td>{claim.claimType}</td>
                  <td>{claim.claimAmount}</td>
                  <td>{claim.assignedTo}</td>
                </tr>
              ))}
            </tbody>
          </table>

          <div className="pagination">
            <button onClick={() => setCurrentPage(prev => prev - 1)} disabled={currentPage === 1}>
              Prev
            </button>
            <span style={{ margin: '0 10px' }}>Page {currentPage} of {totalPages}</span>
            <button onClick={() => setCurrentPage(prev => prev + 1)} disabled={currentPage === totalPages}>
              Next
            </button>
          </div>
        </>
      ) : (
        !loading && claims.length === 0 && <p style={{ color: 'Red' }}>No claims found.</p>
      )}
    </div>
  );
};

export default ClaimsWithinDateRange;
