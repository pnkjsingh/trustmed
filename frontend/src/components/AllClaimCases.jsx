import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import '../style/AllClaimCases.css';

const AllClaimCases = () => {
  const [selectedClaim, setSelectedClaim] = useState(null);
  const [claims, setClaims] = useState([]);
  const [page, setPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [error, setError] = useState('');
  const [sortConfig, setSortConfig] = useState({ key: '', direction: 'asc' });
  // inside the component
  const navigate = useNavigate();

  const handleViewClaim = (claimNumber) => {
    navigate(`/claim/${claimNumber}`);
  };

  useEffect(() => {
    fetchClaims(page);
  }, [page]);

  const fetchClaims = async (pageNum) => {
    try {
      const response = await axios.get(`http://localhost:8010/api/claims/getAll?page=${pageNum}`);
      const resData = response.data;

      if (resData.statusCode === 200 && resData.data) {
        setClaims(resData.data.claimDTOs || []);
        setTotalPages(resData.data.pagination?.totalPages || 1);
        setError('');
      } else {
        setClaims([]);
        setError('Unexpected response format.');
      }
    } catch (err) {
      console.error("Error fetching claims:", err);
      setError('Failed to load claims. Please try again.');
      setClaims([]);
      setTotalPages(1);
    }
  };

  const handleSort = (key) => {
    let direction = 'asc';
    if (sortConfig.key === key && sortConfig.direction === 'asc') {
      direction = 'desc';
    }
    setSortConfig({ key, direction });
  };

  const sortedClaims = [...claims].sort((a, b) => {
    const { key, direction } = sortConfig;
    if (!key) return 0;

    const aValue = a[key]?.toString().toLowerCase() || '';
    const bValue = b[key]?.toString().toLowerCase() || '';

    if (aValue < bValue) return direction === 'asc' ? -1 : 1;
    if (aValue > bValue) return direction === 'asc' ? 1 : -1;
    return 0;
  });

  const handlePrevious = () => {
    if (page > 1) setPage(page - 1);
  };

  const handleNext = () => {
    if (page < totalPages) setPage(page + 1);
  };

  const getSortIndicator = (column) => {
    if (sortConfig.key === column) {
      return sortConfig.direction === 'asc' ? '▲' : '▼';
    }
    return '';
  };

    const handleDelete = (claimNumber) => {
      const confirmed = window.confirm(`Do you really want to delete user '${claimNumber}'?`);
      if (!confirmed) return;
  
      axios.delete(`http://localhost:8010/api/claims/delete/${claimNumber}`)
        .then(response => {
          if (response.data.statusCode === 200) {
            setClaims(prevClaims => prevClaims.filter(claim => claim.claimNumber !== claimNumber));
            setMessage(`✅ ${response.data.message}`);
          } else {
            setMessage(`❌ Failed: ${response.data.message}`);
          }
        })
        .catch(error => {
          setMessage('❌ Error occurred during deletion.');
          console.error(error);
        });
    };

  return (
    <div className="claims-container">
      <h2>All Claim Cases</h2>
      {error && <p className="error">{error}</p>}
      <table>
        <thead>
          <tr>
            <th onClick={() => handleSort('insuredName')}>
              Insured Name {getSortIndicator('insuredName')}
            </th>
            <th onClick={() => handleSort('policyNumber')}>
              Policy Number {getSortIndicator('policyNumber')}
            </th>
            <th onClick={() => handleSort('claimNumber')}>
              Claim Number {getSortIndicator('claimNumber')}
            </th>
            <th>ID Name</th>
            <th>ID Number</th>
            <th>Policy Date</th>
            <th>Claim Date</th>
            <th onClick={() => handleSort('claimType')}>
              Claim Type {getSortIndicator('claimType')}
            </th>
            <th onClick={() => handleSort('assignedTo')}>
              Assigned To {getSortIndicator('assignedTo')}
            </th>
            <th>View</th>
            <th>Delete</th>
          </tr>
        </thead>
        <tbody>
          {sortedClaims.map((claim, index) => (
            <tr key={index}>
              <td>{claim.insuredName}</td>
              <td>{claim.policyNumber}</td>
              <td>{claim.claimNumber}</td>
              <td>{claim.idName}</td>
              <td>{claim.idNumber}</td>
              <td>{claim.policyDate}</td>
              <td>{claim.claimDate}</td>
              <td>{claim.claimType}</td>
              <td>{claim.assignedTo}</td>
              {/* <td>
                <button onClick={() => handleViewClaim(claim.claimNumber)}>🔍</button>
              </td> */}
              <td>
                <button onClick={() => handleViewClaim(claim.claimNumber)} title="View Claim">
                  🔍
                </button>
              </td>
              <td>
                <button className="delete-btn" onClick={() => handleDelete(claim.claimNumber)} title="Delete"> 🗑️ </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <div className="pagination">
        <button onClick={handlePrevious} disabled={page === 1}>Previous</button>
        <span>Page {page} of {totalPages}</span>
        <button onClick={handleNext} disabled={page === totalPages}>Next</button>
      </div>
    </div>
  );
};

export default AllClaimCases;
