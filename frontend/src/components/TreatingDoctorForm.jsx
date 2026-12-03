import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import OperationsSidebar from './OperationsSidebar';
import '../style/InsuredQuestionnaire.css'; // Shared CSS

const TreatingDoctorForm = () => {
  const { claimNumber } = useParams();
  const [formData, setFormData] = useState(null);
  const [id, setId] = useState(null);
  const [error, setError] = useState('');
  const [successMessage, setSuccessMessage] = useState('');
  const navigate = useNavigate();

  const caseTypes = ["Emergency", "Planned", "Daycare", "Cashless"];
  const paymentModes = ["Cash", "Insurance", "Credit Card", "Online"];
  const roomTypes = ["General", "Semi-Private", "Private", "ICU", "Normal"];
  const alcoholOptions = ["Yes", "No"];

  const numberFields = ['roomRentPerDay', 'totalHospitalBill', 'hospitalBillDiscount'];

  const formatLabel = (label) => {
    return label
      .replace(/([A-Z])/g, ' $1')
      .replace(/_/g, ' ')
      .replace(/\b\w/g, (l) => l.toUpperCase());
  };

  useEffect(() => {
    axios.get(`http://localhost:8020/treating/dr/questionnaire/get/${claimNumber}`)
      .then(response => {
        if (response.data.statusCode === 200) {
          const data = response.data.data;
          setId(data.id);
          setFormData(data);
        } else {
          setError("Failed to fetch treating doctor data.");
        }
      })
      .catch(() => setError("Error fetching treating doctor data."));
  }, [claimNumber]);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked :
        numberFields.includes(name) ? (value === '' ? '' : Number(value)) :
        value
    }));
  };

  const handleUpdate = () => {
    axios.put(`http://localhost:8020/treating/dr/questionnaire/update/${id}`, formData)
      .then(response => {
        if (response.data.statusCode === 200) {
          setSuccessMessage("Treating Doctor Questionnaire updated successfully!");
          window.scrollTo({ top: 0, behavior: 'smooth' });
          setTimeout(() => navigate(`/claim/${formData.claimNumber}`), 2000);
        } else {
          setError("Update failed.");
          setSuccessMessage('');
          window.scrollTo({ top: 0, behavior: 'smooth' });
        }
      })
      .catch(() => {  
          setError("Error during update.")
          setSuccessMessage('');
          window.scrollTo({ top: 0, behavior: 'smooth' });
        }
      );
  };

  const conditionMap = {
    highBloodPressure: ['hbpSince', 'hbpTreatment'],
    diabetesMellitus: ['diabetesSince', 'diabetesTreatment'],
    heartDisease: ['heartDiseaseSince', 'heartDiseaseTreatment'],
    respiratoryIllness: ['riSince', 'riTreatment'],
    thyroidIllness: ['thyroidIllnessSince', 'thyroidIllnessTreatment'],
    neurologicalIllness: ['neurologicalIllnessSince', 'neurologicalIllnessTreatment'],
    cancer: ['cancerSince', 'cancerTreatment'],
    ckd: ['ckdSince', 'ckdTreatment'],
    arthritis: ['arthritisSince', 'arthritisTreatment'],
    otherDisease: ['otherDiseaseSince', 'otherDiseaseTreatment']
  };

  const groupedRows = [
    ['claimNumber', 'caseType', 'hospitalName'],
    ['chiefComplained', 'complaintsDuration', 'diagnosisAsPerDoctor'],
    ['testsBeforeOrDuringHospitalization', 'admissionDate', 'dischargeDate'],
    ['paymentMode', 'roomType', 'roomRentPerDay'],
    ['identityProof', 'idNumber', 'totalHospitalBill', 'hospitalBillDiscount'],
    ['doctorName', 'alcoholSmokingTobacco', 'questionnaireDate']
  ];

  const renderDropdown = (key, value) => {
    const options = key === "caseType"
      ? caseTypes
      : key === "paymentMode"
      ? paymentModes
      : key === "roomType"
      ? roomTypes
      : key === "alcoholSmokingTobacco"
      ? alcoholOptions
      : [];

    return (
      <select name={key} value={value || ''} onChange={handleChange}>
        <option value="">Select</option>
        {options.map(option => (
          <option key={option} value={option}>{option}</option>
        ))}
      </select>
    );
  };

  if (error) return <div>{error}</div>;
  if (!formData) return <div>Loading...</div>;

  return (
    <div className="insured-container">
      <OperationsSidebar />
      <div className="insured-content">
        <h2>Treating Doctor Questionnaire - {formData.claimNumber}</h2>
        {successMessage && <p className="success-message">{successMessage}</p>}

        <form onSubmit={(e) => e.preventDefault()} className="insured-form">
          {groupedRows.map((row, idx) => (
            <div className="row-inline" key={idx}>
              {row.map((key) => (
                <div className="form-group" key={key}>
                  <label>{formatLabel(key)}</label>
                  {typeof formData[key] === 'boolean' ? (
                    <input
                      type="checkbox"
                      name={key}
                      checked={formData[key]}
                      onChange={handleChange}
                    />
                  ) : ["caseType", "paymentMode", "roomType", "alcoholSmokingTobacco"].includes(key) ? (
                    renderDropdown(key, formData[key])
                  ) : (
                    <input
                      type={["admissionDate", "dischargeDate", "questionnaireDate"].includes(key)
                        ? "datetime-local"
                        : numberFields.includes(key)
                        ? "number"
                        : "text"
                      }
                      name={key}
                      value={formData[key] ?? ''}
                      onChange={handleChange}
                      readOnly={key === 'claimNumber'}
                    />
                  )}
                </div>
              ))}
            </div>
          ))}

          <h3 className="section-heading">---------Health History----------</h3>
          {Object.entries(conditionMap).map(([checkbox, fields]) => (
            <div className="row-inline" key={checkbox}>
              <div className="form-group checkbox-inline">
                <input
                  type="checkbox"
                  id={checkbox}
                  name={checkbox}
                  checked={formData[checkbox] || false}
                  onChange={handleChange}
                />
                <label htmlFor={checkbox}>{formatLabel(checkbox)}</label>
              </div>
              {fields.map(field => (
                <div className="form-group" key={field}>
                  <label>{formatLabel(field)}</label>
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

          <div className="row-inline">
            <div className="form-group" style={{ flex: '1 1 100%' }}>
              <label>Description</label>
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

export default TreatingDoctorForm;