// src/components/AllCompanyDetails.jsx
import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import '../style/AllAccounts.css';

const AllCompanyDetails = () => {
  const [companies, setCompanies] = useState([]);
  const [page, setPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [sortConfig, setSortConfig] = useState({ key: '', direction: 'asc' });

  const navigate = useNavigate();

  const handleViewCompany = (id) => {
    navigate(`/company/${id}`);
  };

  useEffect(() => {
    fetchCompanies(page);
  }, [page]);

  const fetchCompanies = async (pageNum) => {
    try {
      const response = await axios.get(`http://localhost:8010/api/companies?page=${pageNum}`);
      const resData = response.data;

      if (resData.statusCode === 200 && resData.data) {
        setCompanies(resData.data.companyData || []);
        setTotalPages(resData.data.pagination?.totalPages || 1);
        setError('');
        setMessage('');
      } else {
        setCompanies([]);
        setError('Unexpected response format.');
      }
    } catch (err) {
      console.error("Error fetching companies:", err);
      setError('Failed to load companies. Please try again.');
      setCompanies([]);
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

  const sortedCompanies = [...companies].sort((a, b) => {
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

  const handleDelete = (id) => {
    const confirmed = window.confirm(`Do you really want to delete company with ID '${companyId}'?`);
    if (!confirmed) return;

    axios.delete(`http://localhost:8010/api/companies/${id}`)
      .then(response => {
        if (response.status === 200) {
          setCompanies(prev => prev.filter(company => company.id !== id));
          setMessage('✅ Company deleted successfully.');
        } else {
          setMessage('❌ Failed to delete the company.');
        }
      })
      .catch(error => {
        setMessage('❌ Error occurred during deletion.');
        console.error(error);
      });
  };

  return (
    <div className="claims-container">
      <h2>All Company Details</h2>
      {error && <p className="error">{error}</p>}
      {message && <p className="success">{message}</p>}

      <table>
        <thead>
          <tr>
            <th onClick={() => handleSort('companyName')}>Company Name {getSortIndicator('companyName')}</th>
            <th onClick={() => handleSort('address')}>Address {getSortIndicator('address')}</th>
            <th onClick={() => handleSort('contactEmail')}>Contact Email {getSortIndicator('contactEmail')}</th>
            <th onClick={() => handleSort('contactNumber')}>Contact Number {getSortIndicator('contactNumber')}</th>
            <th onClick={() => handleSort('website')}>Website {getSortIndicator('website')}</th>
            <th onClick={() => handleSort('joiningDate')}>Joining Date {getSortIndicator('joiningDate')}</th>
            <th>View</th>
            <th>Delete</th>
          </tr>
        </thead>
        <tbody>
          {sortedCompanies.map((company, index) => (
            <tr key={index}>
              <td>{company.companyName}</td>
              <td>{company.address}</td>
              <td>{company.contactEmail}</td>
              <td>{company.contactNumber}</td>
              <td>{company.website}</td>
              <td>{company.joiningDate || 'N/A'}</td>
              <td>
                {/* <button
                  className="view-btn"
                  onClick={() => navigate(`/company/${company.id}`)}
                  title="View"
                >
                  🔍
                </button> */}
                <button onClick={() => handleViewCompany(company.id)} title="View">
                  🔍
                </button>

              </td>
              <td>
                <button
                  className="delete-btn"
                  onClick={() => handleDelete(company.id)}
                  title="Delete"
                >
                  🗑️
                </button>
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

export default AllCompanyDetails;
