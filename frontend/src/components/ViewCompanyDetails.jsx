import React, { useEffect, useState } from 'react';
// import { useParams } from 'react-router-dom';
import axios from 'axios';
import '../style/ClaimDetailsPage.css'; // Optional: create CSS for this
import { useParams, useNavigate } from 'react-router-dom';
import OperationsSidebar from './OperationsSidebar';

const ViewCompanyDetails = () => {
  const { id } = useParams();
  const [company, setCompany] = useState(null);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    axios.get(`http://localhost:8010/api/companies/${id}`)
      .then(response => {
        if (response.data.statusCode === 200) {
          setCompany(response.data.data);
        } else {
          setError("Failed to fetch company details.");
        }
      })
      .catch(() => setError("Error fetching company details."));
  }, [id]);

  // Optional: key-label mapping
  const fieldLabels = {
    companyName: 'Company Name',
    address: 'Address',
    contactEmail: 'Contact Email',
    contactNumber: 'Contact Number',
    website: 'Website',
    joiningDate: 'Joining Date',
  };

  if (error) return <div>{error}</div>;
  if (!company) return <div>Loading...</div>;

  return (
    <div className="claim-details-container">
      <OperationsSidebar />
      <div className="claim-details-content">
        <center><h2>Company Details - {company.companyName}</h2></center>
        <table className="claim-details-table">
          <tbody>
            {Object.entries(company)
             .filter(([key]) => key !== 'id') // 👈 filter out `id`
             .map(([key, value]) => (
              <tr key={key}>
                <td><strong>{fieldLabels[key] || key}</strong></td>
                <td>{value || 'N/A'}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <div style={{ textAlign: 'center', marginTop: '20px' }}>
          <button onClick={() => navigate(-1)}>🔙 Back</button>
        </div>
      </div>
    </div>
  );
};

export default ViewCompanyDetails;
