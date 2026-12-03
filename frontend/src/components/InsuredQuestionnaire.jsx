import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import OperationsSidebar from './OperationsSidebar';
import '../style/InsuredQuestionnaire.css';

const InsuredQuestionnaire = () => {
  const { claimNumber } = useParams();
  const [formData, setFormData] = useState(null);
  const [id, setId] = useState(null);
  const [error, setError] = useState('');
  const [successMessage, setSuccessMessage] = useState('');
  const navigate = useNavigate();

  const caseTypes = ["Emergency", "Planned", "Daycare", "Cashless"];
  const paymentModes = ["Cash", "Insurance", "Credit Card", "Online"];
  const roomTypes = ["General", "Semi-Private", "Private", "ICU", "Normal"];

  useEffect(() => {
    axios.get(`http://localhost:8020/insured/questionnaire/get/${claimNumber}`)
      .then(response => {
        if (response.data.statusCode === 200) {
          const data = response.data.data;
          setId(data.id);
          setFormData(data);
        } else {
          setError("Failed to fetch insured questionnaire data.");
        }
      })
      .catch(() => setError("Error fetching insured questionnaire data."));
  }, [claimNumber]);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }));
  };

  const handleUpdate = () => {
    axios.put(`http://localhost:8020/insured/questionnaire/update/${id}`, formData)
      .then(response => {
        if (response.data.statusCode === 200) {
          setSuccessMessage("Insured Questionnaire updated successfully!");
          window.scrollTo({ top: 0, behavior: 'smooth' });
          setTimeout(() => navigate(`/claim/${formData.claimNumber}`), 2000);
        } else {
          setError("Insured Questionnaire Update failed.");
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
    highBloodPressure: ['hbpSince', 'hbpTreatment'],
    diabetesMellitus: ['diabetesSince', 'diabetesTreatment'],
    heartDisease: ['heartDiseaseSince', 'heartDiseaseTreatment'],
    respiratoryIllness: ['respiratoryIllnessSince', 'respiratoryIllnessTreatment'],
    // thyroidIllness: ['thyroidIllnessSince', 'thyroidIllnessTreatment'],
    neurologicalDisease: ['neurologicalDiseaseSince', 'neurologicalDiseaseTreatment'],
    cancer: ['cancerSince', 'cancerTreatment'],
    kidneyDisease: ['kidneyDiseaseSince', 'kidneyDiseaseTreatment'],
    arthritis: ['arthritisSince', 'arthritisTreatment'],
    anyMajorDisease: ['diseaseSince', 'otherDiseaseTreatment']
  };

  if (error) return <div>{error}</div>;
  if (!formData) return <div>Loading...</div>;

  const renderDropdown = (key, value) => {
    const options = key === "caseType" ? caseTypes : key === "paymentMode" ? paymentModes : roomTypes;
    return (
      <select name={key} value={value} onChange={handleChange}>
        {options.map(option => (
          <option key={option} value={option}>{option}</option>
        ))}
      </select>
    );
  };

  const groupedRows = [
    ['claimNumber', 'caseType'],
    ['hospitalName', 'paymentMode', 'roomType'],
    ['chiefComplained', 'complaintsDuration', 'diagnosisAsPerDoctor'],
    ['testsBeforeOrDuringHospitalization', 'admissionDateTime', 'dischargeDateTime'],
    ['roomRentPerDay', 'identityProof', 'estimatedHospitalBill'],
    ['jobDetails', 'alcoholSmokingTobacco', 'questionnaireDate'],
    // ['description']
  ];

  return (
    <div className="insured-container">
      <OperationsSidebar />
      <div className="insured-content">
        <h2>Insured Questionnaire - {formData.claimNumber}</h2>
        {successMessage && <p className="success-message">{successMessage}</p>}
        <form onSubmit={(e) => e.preventDefault()} className="insured-form">
          {groupedRows.map((row, idx) => (
            <div className="row-inline" key={idx}>
              {row.map((key) => (
                <div className="form-group" key={key}>
                  <label>{key}</label>
                  {typeof formData[key] === 'boolean' ? (
                    <input type="checkbox" name={key} checked={formData[key]} onChange={handleChange} />
                  ) : ["caseType", "paymentMode", "roomType"].includes(key) ? (
                    renderDropdown(key, formData[key])
                  ) : (
                    <input
                      type={["admissionDateTime", "dischargeDateTime", "questionnaireDate"].includes(key) ? "datetime-local" : "text"}
                      name={key}
                      value={formData[key] || ''}
                      onChange={handleChange}
                      readOnly={key === 'claimNumber'}
                    />
                  )}
                </div>
              ))}
            </div>
          ))}

          {/* Conditional illness checkbox + fields */}
          <h3 className="section-heading">---------Health History----------</h3>
          {Object.entries(conditionMap).map(([checkbox, fields]) => (
            <div className="row-inline" key={checkbox}>
              <div className="form-group checkbox-inline">
                <input
                  type="checkbox"
                  name={checkbox}
                  id={checkbox}
                  checked={formData[checkbox] || false}
                  onChange={handleChange}
                />
                <label htmlFor={checkbox}>{checkbox}</label>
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
          {/* Render description field separately at the bottom */}
          <div className="row-inline">
            <div className="form-group" style={{ flex: '1 1 100%' }}>
              <label>description</label>
              <textarea
                name="description"
                value={formData.description || ''}
                onChange={handleChange}
                rows={4}
              />
            </div>
          </div>


          <div className="center-button">
            <button type="button" className="update-button" onClick={handleUpdate}>
              Update
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default InsuredQuestionnaire;
