import '../style/Service.css';

function Service() {
  return (
    <div className="service-container">
      <header className="service-header">
        <h1 className="service-title">Our Services</h1>
        <p className="service-subtitle">Delivering streamlined claims investigation and management</p>
      </header>

      <section className="service-section">
        <div className="service-card">
          <h3>Claim Management</h3>
          <p>Initiate, track, and close claims securely with complete visibility across roles.</p>
        </div>
        <div className="service-card">
          <h3>Questionnaire Handling</h3>
          <p>Create and manage questionnaires for treating doctors with automated scheduling.</p>
        </div>
        <div className="service-card">
          <h3>Case Assignment</h3>
          <p>Assign and manage investigators for efficient fieldwork and documentation.</p>
        </div>
        <div className="service-card">
          <h3>Role-Based Access</h3>
          <p>Ensure secure and restricted access based on Admin, Manager, or Investigator roles.</p>
        </div>
        <div className="service-card">
          <h3>Reporting Dashboard</h3>
          <p>Generate smart, downloadable reports with audit trails and real-time insights.</p>
        </div>
        <div className="service-card">
          <h3>Notification System</h3>
          <p>Automated alerts, updates, and reminders for investigators and administrators.</p>
        </div>
      </section>

      <footer className="service-footer">
        <p>&copy; 2025 Trustmade. All rights reserved.</p>
      </footer>
    </div>
  );
}

export default Service;
