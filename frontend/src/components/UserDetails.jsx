import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { useParams, useNavigate } from 'react-router-dom';
import '../style/UserDetails.css';

// Sidebars
import AdminSidebar from './AdminSidebar';
import ManagerSidebar from './ManagerSidebar';
import OperationsSidebar from './OperationsSidebar';

import CreateAccount from './CreateAccount';
import AllAccounts from './AllAccounts';

const UserDetails = () => {
  const { username } = useParams();
  const navigate = useNavigate();

  const [user, setUser] = useState(null);
  const [error, setError] = useState('');
  const [selected, setSelected] = useState('User Details');

  // Get the logged-in user's role from localStorage
  const role = localStorage.getItem('role');

  useEffect(() => {
    const token = localStorage.getItem('token');
    console.log("🔐 Frontend token:", token); // <-- Add this line
    axios.get(`http://localhost:8015/user/get/${username}`)
    // axios.get(`http://localhost:8030/user/get/${username}`)
    // axios.get(`http://localhost:8030/user/get/${username}`, {
    //   headers: {
    //     // Authorization: `Bearer ${localStorage.getItem('token')}`
    //     Authorization: `Bearer ${token}`,
    //   },
    // })
      .then(response => {
        if (response.data.statusCode === 200) {
          setUser(response.data.data);
        } else {
          setError(response.data.message);
        }
      })
      .catch(() => {
        console.error("🛑 Axios Error:", error);
        setError('User not found or server error.');
      });

  }, [username]);

  const renderContent = () => {
    switch (selected) {
      case 'User Details':
        return error ? (
          <p className="error">{error}</p>
        ) : user ? (
          <div className="user-card">
            <div className="user-row"><strong>Full Name:</strong><span>{user.fullName}</span></div>
            <div className="user-row"><strong>Username:</strong><span>{user.userName}</span></div>
            <div className="user-row"><strong>Email:</strong><span>{user.email}</span></div>
            <div className="user-row"><strong>Role:</strong><span>{user.role}</span></div>
            <div className="user-row"><strong>Status:</strong><span>{user.active}</span></div>
            <div className="user-row"><strong>Created At:</strong><span>{user.createdAt ? new Date(user.createdAt).toLocaleString() : 'N/A'}</span></div>

            <div style={{ marginTop: '20px', textAlign: 'center' }}>
              <button className="update-btn" onClick={() => navigate(`/user/${user.userName}/update`)}>
                Update User
              </button>
            </div>
          </div>
        ) : (
          <p>Loading...</p>
        );

      case 'Create New Account':
        return <CreateAccount />;
      case 'All Accounts':
        return <AllAccounts />;
      default:
        return <p>Select an operation from the sidebar.</p>;
    }
  };

  const renderSidebar = () => {
    if (role === 'Admin') return <AdminSidebar selected={selected} setSelected={setSelected} />;
    if (role === 'Manager') return <ManagerSidebar selected={selected} setSelected={setSelected} />;
    return <OperationsSidebar selected={selected} setSelected={setSelected} />;
  };

  return (
    <div className="dashboard-container">
      {renderSidebar()}
      <div className="main-content">
        <h2>{selected}</h2>
        <div className="content-box">
          {renderContent()}
        </div>
      </div>
    </div>
  );
};

export default UserDetails;
