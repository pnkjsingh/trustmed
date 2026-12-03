import React from 'react';
import { Outlet } from 'react-router-dom';
import '../style/OperationsDashboard.css';
import ManagerSidebar from '../components/ManagerSidebar'; // new sidebar component

const ManagerDashboard = () => {
  return (
    <div className="dashboard-container">
      <ManagerSidebar />
      <div className="main-content">
        <Outlet /> {/* This renders the nested route's content */}
      </div>
    </div>
  );
};

export default ManagerDashboard;
