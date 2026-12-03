import { useNavigate } from 'react-router-dom'; // ✅ Hook for navigation
import '../style/Home.css'; // (optional: if you want to move styles there)

function Home() {

  const navigate = useNavigate();


  const goToDashboard = () => {
    const token = localStorage.getItem("token");
    const role = localStorage.getItem("role");

    if (!token) {
      navigate('/login');
    } else {
      if (role === "Admin") {
        navigate('/admin');
      } else if (role === "Manager") {
        navigate('/manager');
      } else if (role === "Investigator") {
        navigate('/dashboard');
      } else {
        navigate('/login'); // fallback for unknown roles
      }
    }
  };

  return (
    <div className="home-container">
      <header className="hero-header">
        <h1 className='home-title'>Welcome to Trustmade</h1>
        <p className='home-subtitle'>Secure. Efficient. Transparent Claims Investigation System.</p>
      </header>

      <section className="intro-section">
        <h2 style={{ color: '#004466' }}  > Why Trustmade? </h2>
        <p style={{ maxWidth: '800px', color: '#004466', margin: '20px auto', fontSize: '1rem', lineHeight: '1.6' }}>
          Trustmade is your trusted partner in claim case handling. From initiating a claim to final reporting, we streamline the process
          for administrators, managers, and investigators through a secure, role-based platform.
        </p>
      </section>

      <section className="features-section">
        <div className="feature-box">
          <h3 style={{ color: '#004466' }}>Secure Login</h3>
          <p>Role-based login access for Admin, Manager, and Investigator.</p>
        </div>
        <div className="feature-box" >
          <h3 style={{ color: '#004466' }}>Case Tracking</h3>
          <p>Track and manage every claim case from one centralized dashboard.</p>
        </div>
        <div className="feature-box">
          <h3 style={{ color: '#004466' }}>Smart Reports</h3>
          <p>Generate and review reports with built-in access controls and history.</p>
        </div>
      </section>

    {/* ✅ Dashboard Button */}
      <div className='dashboard-button'>
        <button
          onClick={goToDashboard}
          style={{
            backgroundColor: '#004466',
            color: 'white',
            padding: '12px 24px',
            borderRadius: '8px',
            fontSize: '16px',
            border: 'none',
            cursor: 'pointer'
          }}
        >
          Go to Dashboard
        </button>
      </div>

      <footer className="footer">
        <p>&copy; 2025 Trustmade. All rights reserved.</p>
      </footer>
    </div>
  );
}

export default Home;