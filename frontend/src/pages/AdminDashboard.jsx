import React from 'react';
import { Outlet } from 'react-router-dom';
import '../style/OperationsDashboard.css';
import AdminSidebar from '../components/AdminSidebar'; // new sidebar component

const AdminDashboard = () => {
  return (
    <div className="dashboard-container">
      <AdminSidebar />
      <div className="main-content">
        <Outlet /> {/* This renders the nested route's content */}
      </div>
    </div>
  );
};

export default AdminDashboard;
