import React, { useState } from 'react';
import axios from 'axios';
import './ReportStyles.css';

const ClaimsByAssignedPerson = () => {
  const [assignedTo, setAssignedTo] = useState('');
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const [currentPage, setCurrentPage] = useState(1);
  const recordsPerPage = 12;

  const fetchClaimsByAssignedPerson = () => {
    if (!assignedTo) return;

    setLoading(true);
    setError(null);

    axios
      .get(`http://localhost:8027/api/reports/claims/by-assigned-person?assignedTo=${assignedTo}`)
      .then(response => {
        setClaims(response.data);
        setCurrentPage(1); // reset page on new search
        setLoading(false);
      })
      .catch(() => {
        setError('Failed to fetch claims by assigned person.');
        setLoading(false);
      });
  };

  const handleExportCSV = () => {
    if (!claims.length) return;

    const headers = ['Claim Number', 'Policy Number', 'Claim Type', 'Claim Amount', 'Assigned To'];
    const rows = claims.map(claim => [
      claim.claimNumber,
      claim.policyNumber,
      claim.claimType,
      claim.claimAmount,
      claim.assignedTo
    ]);

    const csvContent = [headers.join(','), ...rows.map(row => row.join(','))].join('\n');

    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'claims_by_assigned_person.csv';
    a.click();
    URL.revokeObjectURL(url);
  };

  // Pagination logic
  const indexOfLast = currentPage * recordsPerPage;
  const indexOfFirst = indexOfLast - recordsPerPage;
  const currentClaims = claims.slice(indexOfFirst, indexOfLast);
  const totalPages = Math.ceil(claims.length / recordsPerPage);

  return (
    <div className="report-container">
      <h2>Claims by Assigned Person</h2>

      <div style={{ marginBottom: '1rem' }}>
        <label className="search-label">Assigned To: </label>
        <input
          type="text"
          value={assignedTo}
          onChange={(e) => setAssignedTo(e.target.value)}
          className="search-input"
        />
        <button onClick={fetchClaimsByAssignedPerson} className="search-button">
          Search
        </button>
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

export default ClaimsByAssignedPerson;
