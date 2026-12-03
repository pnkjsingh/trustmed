import '../style/AboutUs.css';

function AboutUs() {
  return (
    <div className="about-container">
      <header className="about-header">
        <h1 className="about-title">About Trustmade</h1>
        <p className="about-subtitle">Committed to transparency and trust in claims investigation.</p>
      </header>

      <section className="about-section">
        <div className="about-content">
          <h2>Our Mission</h2>
          <p>
            Trustmade aims to simplify and secure the claims investigation process by providing a
            role-based, end-to-end digital platform. We empower administrators, managers, and investigators
            to collaborate efficiently and transparently.
          </p>

          <h2>What We Do</h2>
          <p>
            From questionnaire generation to report management, Trustmade handles every step in a
            streamlined, trackable, and compliant environment. Our system ensures that each role
            accesses only what is necessary, improving security and efficiency.
          </p>

          <h2>Why Choose Us</h2>
          <ul>
            <li>Secure Role-Based Access Control</li>
            <li>Integrated Reporting Tools</li>
            <li>Investigator Assignment System</li>
            <li>User-Friendly Dashboard</li>
            <li>Real-Time Case Tracking</li>
          </ul>
        </div>
      </section>

      <footer className="about-footer">
        <p>&copy; 2025 Trustmade. All rights reserved.</p>
      </footer>
    </div>
  );
}

export default AboutUs;
