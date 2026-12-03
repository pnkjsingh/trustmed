// src/pages/OperationsDashboard.jsx
import React from 'react';
import { Outlet } from 'react-router-dom';
import '../style/OperationsDashboard.css';
import OperationsSidebar from '../components/OperationsSidebar'; // new sidebar component

const OperationsDashboard = () => {
  return (
    <div className="dashboard-container">
      <OperationsSidebar />
      <div className="main-content">
        <Outlet /> {/* This renders the nested route's content */}
      </div>
    </div>
  );
};

export default OperationsDashboard;
