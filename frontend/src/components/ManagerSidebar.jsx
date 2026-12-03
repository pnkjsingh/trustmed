import React, { useState, useRef, useEffect } from 'react';
import { Link, useLocation } from 'react-router-dom';
import '../style/OperationsSidebar.css';

const ManagerSidebar = () => {
  const location = useLocation();
  const userName = localStorage.getItem("userName");
  const role = localStorage.getItem("role");


  const [isAccountOpen, setIsAccountOpen] = useState(false);
  const [isClaimOpen, setIsClaimOpen] = useState(false);
  const [isReportOpen, setIsReportOpen] = useState(false);
  const [isChartOpen, setIsChartOpen] = useState(false);

  const dropdownRef = useRef(null);
  const claimRef = useRef(null);
  const reportRef = useRef(null);
  const chartRef = useRef(null);

  const operations = [
    // { label: 'Charts', path: 'charts' },
    // { label: 'Monthly Insurance Chart', path: 'monthly-chart' },
    // { label: 'All Cases pie Chart', path: 'pie-chart' },
  ];

  const reportOptions = [
    { label: 'All Claims Report', path: 'report-all-claims' },
    { label: 'Claims By Insurance Company', path: 'report-by-insurance' },
    { label: 'Claims Within Date Range', path: 'report-by-date' },
    { label: 'Claims Above Certain Amount', path: 'report-high-value' },
    { label: 'Claims By Claim Type', path: 'report-by-type' },
    { label: 'Claims By Assigned Person', path: 'report-by-assigned' },
    { label: 'Claims By Policy Number', path: 'report-by-policy' },
  ];

  const chartOptions = [
    { label: 'Claims By Type Chart', path: 'chart-by-type' },
    { label: 'Claims By Insurance Company', path: 'chart-by-insurance' },
    { label: 'Claims Within Date Range', path: 'chart-by-date' },
    { label: 'Claims By Assigned Person', path: 'chart-by-assigned' },
    { label: 'Claims By Policy Number', path: 'chart-by-policy' },
  ];

  const claimCaseOption = [
    { label: 'Create Case', path: 'create-case' },
    { label: 'All Cases', path: 'all-cases' },
    { label: 'Add Company', path: 'add-company' },
    { label: 'All Company Details', path: 'all-company' },
  ];

  const accountOptions = [
    { label: 'Create Account', path: 'create-account' },
    { label: 'All Account', path: 'all-accounts' },
    // { label: 'Approved Account', path: 'approve-account' },
    // { label: 'Suspended Account', path: 'suspend-account' },
  ];

  const handleToggleAccount = () => setIsAccountOpen((prev) => !prev);
  const handleAccountClick = () => setIsAccountOpen(false);

  const handleToggleClaim = () => setIsClaimOpen((prev) => !prev);
  const handleClaimClick = () => setIsClaimOpen(false);

  const handleToggleReport = () => setIsReportOpen((prev) => !prev);
  const handleReportClick = () => setIsReportOpen(false);

  const handleToggleChart = () => setIsChartOpen((prev) => !prev);
  const handleChartClick = () => setIsChartOpen(false);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setIsAccountOpen(false);
      }
      if (claimRef.current && !claimRef.current.contains(event.target)) {
        setIsClaimOpen(false);
      }
      if (reportRef.current && !reportRef.current.contains(event.target)) {
        setIsReportOpen(false);
      }
      if (chartRef.current && !chartRef.current.contains(event.target)) {
        setIsChartOpen(false);
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  return (
    <div className="sidebar">
      <div className="sidebar-user-info">
        <p><strong>User:</strong> {userName || "Unknown"}</p>
        <p><strong>Role:</strong> {role || "Unknown"}</p>
      </div>

      <center><h2>Operations</h2></center>
      <ul>
        <li className="dropdown-label" ref={claimRef}>
          <span className="dropdown-title" onClick={handleToggleClaim}>Claim ▸</span>
          {isClaimOpen && (
            <ul className="dropdown">
              {claimCaseOption.map((claimCase) => (
                <li key={claimCase.path} className={location.pathname.endsWith(claimCase.path) ? 'active' : ''}>
                  <Link to={`/manager/${claimCase.path}`} onClick={handleClaimClick}>
                    {claimCase.label}
                  </Link>
                </li>
              ))}
            </ul>
          )}
        </li>

        <li className="dropdown-label" ref={dropdownRef}>
          <span className="dropdown-title" onClick={handleToggleAccount}>Account ▸</span>
          {isAccountOpen && (
            <ul className="dropdown">
              {accountOptions.map((account) => (
                <li key={account.path} className={location.pathname.endsWith(account.path) ? 'active' : ''}>
                  <Link to={`/manager/${account.path}`} onClick={handleAccountClick}>
                    {account.label}
                  </Link>
                </li>
              ))}
            </ul>
          )}
        </li>

        <li className="dropdown-label" ref={reportRef}>
          <span className="dropdown-title" onClick={handleToggleReport}>Reports ▸</span>
          {isReportOpen && (
            <ul className="dropdown">
              {reportOptions.map((report) => (
                <li key={report.path} className={location.pathname.endsWith(report.path) ? 'active' : ''}>
                  <Link to={`/manager/${report.path}`} onClick={handleReportClick}>
                    {report.label}
                  </Link>
                </li>
              ))}
            </ul>
          )}
        </li>

        <li className="dropdown-label" ref={chartRef}>
          <span className="dropdown-title" onClick={handleToggleChart}>Charts ▸</span>
          {isChartOpen && (
            <ul className="dropdown">
              {chartOptions.map((chart) => (
                <li key={chart.path} className={location.pathname.endsWith(chart.path) ? 'active' : ''}>
                  <Link to={`/manager/${chart.path}`} onClick={handleChartClick}>
                    {chart.label}
                  </Link>
                </li>
              ))}
            </ul>
          )}
        </li>

        {operations.map((op) => (
          <li key={op.path} className={location.pathname.endsWith(op.path) ? 'active' : ''}>
            <Link to={`/manager/${op.path}`}>
              {op.label}
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
};

export default ManagerSidebar;