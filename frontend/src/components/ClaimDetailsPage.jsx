// src/components/ClaimDetailsPage.jsx
import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import OperationsSidebar from './OperationsSidebar';
import '../style/ClaimDetailsPage.css'; // ✅ Import CSS

const ClaimDetailsPage = () => {
    const { claimNumber } = useParams();
    const [claim, setClaim] = useState(null);
    const [error, setError] = useState('');
    const navigate = useNavigate();

    useEffect(() => {
        axios.get(`http://localhost:8010/api/claims/get/${claimNumber}`)
        .then(response => {
            if (response.data.statusCode === 200) {
                setClaim(response.data.data);
            } else {
                setError("Failed to fetch claim details.");
            }
        })
        .catch(() => setError("Error fetching claim details."));
    }, [claimNumber]);

    const handleInsuredClick = () => {
        navigate(`/insured-questionnaire/${claimNumber}`);
    };

    const handleFamilyDrClick = () => {
        navigate(`/family-dr/${claimNumber}`);
    };

    const handleTreatingDrClick = () => {
        navigate(`/treating-dr/${claimNumber}`);
    };

    // ✅ Map of internal keys to display-friendly labels
    const fieldLabels = {
        claimNumber: 'Claim Number',
        insuredName: 'Insured Name',
        policyNumber: 'Policy Number',
        idName: 'ID Name',
        idNumber: 'ID Number',
        policyDate: 'Policy Date',
        claimDate: 'Claim Date',
        claimType: 'Claim Type',
        assignedTo: 'Assigned To',
        insuranceCompany: 'Insurance Company',
        premiumAmount: 'Premium Amount',
        claimAmount: 'Claim Amount',
        // Add more as needed...
    };

    if (error) return <div>{error}</div>;
    if (!claim) return <div>Loading...</div>;

    return (
        <div className="claim-details-container">
            <OperationsSidebar />

            <div className="claim-details-content">
                <center><h2>Claim Details - {claim.claimNumber}</h2></center>
                <table className="claim-details-table">
                    <tbody>
                        {Object.entries(claim)
                            .filter(([key]) => key !== 'insuranceId') // 👈 Exclude insuranceId
                            .map(([key, value]) => (
                            <tr key={key}>
                                <td><strong>{fieldLabels[key] || key}</strong></td>
                                <td>{value?.toString() || 'N/A'}</td>
                            </tr>
                        ))}
                    </tbody>
                </table>
                <button className="insured-button" onClick={handleInsuredClick}>
                    Insured Questionnaire
                </button>
                <button className="family-dr-button" onClick={handleFamilyDrClick}>
                    Family Doctor
                </button>
                <button className="treating-dr-button" onClick={handleTreatingDrClick}>
                    Treating Doctor
                </button>
            </div>
        </div>
    );
};

export default ClaimDetailsPage;
