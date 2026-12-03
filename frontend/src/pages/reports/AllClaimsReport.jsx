import React, { useEffect, useState } from 'react';
import axios from 'axios';
import './ReportStyles.css';
import { saveAs } from 'file-saver';

const AllClaimsReport = () => {
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const recordsPerPage = 12;

  useEffect(() => {
    axios.get('http://localhost:8027/api/reports/claims')
      .then(response => {
        setClaims(response.data);
        setLoading(false);
      })
      .catch(error => {
        setError("Failed to fetch claims.");
        setLoading(false);
      });
  }, []);

  const indexOfLastRecord = currentPage * recordsPerPage;
  const indexOfFirstRecord = indexOfLastRecord - recordsPerPage;
  const currentClaims = claims.slice(indexOfFirstRecord, indexOfLastRecord);
  const totalPages = Math.ceil(claims.length / recordsPerPage);

  const exportToCSV = () => {
    const csvHeader = "Claim Number,Policy Number,Claim Type,Claim Amount,Assigned To\n";
    const csvRows = claims.map(claim => 
      `${claim.claimNumber},${claim.policyNumber},${claim.claimType},${claim.claimAmount},${claim.assignedTo}`
    );
    const csvData = new Blob([csvHeader + csvRows.join("\n")], { type: 'text/csv;charset=utf-8;' });
    saveAs(csvData, 'AllClaimsReport.csv');
  };

  return (
    <div className="report-container">
      <h2>All Claims Report</h2>

      <button className="export-button" onClick={exportToCSV}>Export as CSV</button>

      {loading && <p className="spinner">Loading...</p>}
      {error && <p style={{ color: 'red' }}>{error}</p>}

      {!loading && !error && currentClaims.length > 0 ? (
        <>
          <table className="report-table">
            <thead>
              <tr>
                <th>Claim Number</th>
                <th>Policy Number</th>
                <th>Claim Type</th>
                <th>Amount</th>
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
            <button
              onClick={() => setCurrentPage(prev => prev - 1)}
              disabled={currentPage === 1}
            >
              Prev
            </button>
            <span> Page {currentPage} of {totalPages} </span>
            <button
              onClick={() => setCurrentPage(prev => prev + 1)}
              disabled={currentPage === totalPages}
            >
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

export default AllClaimsReport;
