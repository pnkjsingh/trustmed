import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import OperationsSidebar from './OperationsSidebar';
import '../style/FamilyDoctorForm.css';

const FamilyDoctorForm = () => {
  const { claimNumber } = useParams();
  const [formData, setFormData] = useState(null);
  const [id, setId] = useState(null);
  const [error, setError] = useState('');
  const [successMessage, setSuccessMessage] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    axios.get(`http://localhost:8020/family/doctor/questionnaire/get/${claimNumber}`)
      .then(response => {
        if (response.data.statusCode === 200) {
          const data = response.data.data;
          setId(data.id);
          setFormData(data);
        } else {
          setError("Failed to fetch family doctor data.");
        }
      })
      .catch(() => setError("Error fetching family doctor data."));
  }, [claimNumber]);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }));
  };

  const handleUpdate = () => {
    axios.put(`http://localhost:8020/family/doctor/questionnaire/update/${id}`, formData)
      .then(response => {
        if (response.data.statusCode === 200) {
          setSuccessMessage("Family doctor Questionnaire updated successfully!");
          window.scrollTo({ top: 0, behavior: 'smooth' });
          setTimeout(() => {
            navigate(`/claim/${formData.claimNumber}`);
          }, 2000);
        } else {
          setError("Update failed.");
          setSuccessMessage('');
          window.scrollTo({ top: 0, behavior: 'smooth' });
        }
      })
      .catch(() => { 
          setError("Error during update.");
          setSuccessMessage('');
          window.scrollTo({ top: 0, behavior: 'smooth' });
        }
      );
  };

  const conditionMap = {
    highBloodPressure: ['highBloodPressureSince', 'highBloodPressureRx'],
    diabetesMellitus: ['diabetesSince', 'diabetesRx'],
    heartDisease: ['heartDiseaseSince', 'heartDiseaseRx'],
    respiratoryIllness: ['respiratoryIllnessSince', 'respiratoryIllnessRx'],
    otherdisease: ['otherdiseasesince', 'otherdiseasetreatment']
  };

  if (error) return <div>{error}</div>;
  if (!formData) return <div>Loading...</div>;

  return (
    <div className="family-doctor-container">
        <OperationsSidebar />
      <div className="family-doctor-content">
        {successMessage && <p className="success-message">{successMessage}</p>}

        <form onSubmit={(e) => e.preventDefault()} className="family-doctor-form">
          <div className="family-doctor-form-h2">
            <h2>Family Doctor Questionnaire - {formData.claimNumber}</h2>
          </div>
          {/* Row: Claim Number, Doctor Name, Questionnaire Date */}
          <div className="row-inline">
            <div className="form-group">
              <label>Claim Number</label>
              <input type="text" name="claimNumber" value={formData.claimNumber} readOnly />
            </div>
            <div className="form-group">
              <label>Doctor Name</label>
              <input type="text" name="doctorName" value={formData.doctorName || ''} onChange={handleChange} />
            </div>
            <div className="form-group">
              <label>Questionnaire Date</label>
              <input type="date" name="questionnaireDate" value={formData.questionnaireDate || ''} onChange={handleChange} />
            </div>
          </div>
          {/* Conditional checkbox + fields */}
          {Object.entries(conditionMap).map(([checkbox, fields]) => (
            <div className="row-inline" key={checkbox}>
              <div className="form-group checkbox-inline">
                <label>{checkbox}</label>
                <input
                  type="checkbox"
                  name={checkbox}
                  checked={formData[checkbox] || false}
                  onChange={handleChange}
                />
              </div>
              {fields.map(field => (
                <div className="form-group" key={field}>
                  <label>{field}</label>
                  <input
                    type="text"
                    name={field}
                    value={formData[field] || ''}
                    onChange={handleChange}
                    readOnly={!formData[checkbox]}
                  />
                </div>
              ))}
            </div>
          ))}
          {/* Render other non-conditional fields */}
          {Object.entries(formData).map(([key, value]) => {
            if (
              ['id', 'claimNumber', 'doctorName', 'questionnaireDate'].includes(key) ||
              Object.keys(conditionMap).includes(key) ||
              Object.values(conditionMap).flat().includes(key)
            ) return null;

            return (
              <div className="form-group" key={key}>
                <label>{key}</label>
                {typeof value === 'boolean' ? (
                  <input
                    type="checkbox"
                    name={key}
                    checked={value}
                    onChange={handleChange}
                  />
                ) : (
                  <input
                    type="text"
                    name={key}
                    value={value || ''}
                    onChange={handleChange}
                  />
                )}
              </div>
            );
          })}
          <div className="button-wrapper">
            <button type="button" className="update-button" onClick={handleUpdate}>
              Update
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default FamilyDoctorForm;