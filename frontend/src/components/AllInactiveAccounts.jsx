// src/components/AllInactiveAccounts.jsx
import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom'; // ✅ make sure this is here
import axios from 'axios';
import '../style/AllAccounts.css';

const AllInactiveAccounts = () => {
    const navigate = useNavigate(); // ✅ THIS MUST BE INSIDE THE COMPONENT FUNCTION
    const [users, setUsers] = useState([]);
    const [sortConfig, setSortConfig] = useState({ key: '', direction: '' });

    const [message, setMessage] = useState('');
    {message && <p className="success-message">{message}</p>}


    useEffect(() => {
    axios.get('http://localhost:8015/user/getAll/inactive')
        .then(response => {
        setUsers(response.data.data);
        })
        .catch(() => {
        console.error('Failed to fetch user accounts');
        });
    }, []);

  const sortedUsers = [...users].sort((a, b) => {
    if (!sortConfig.key) return 0;

    const aValue = a[sortConfig.key] ?? '';
    const bValue = b[sortConfig.key] ?? '';

    const isDate = sortConfig.key === 'createdAt';

    const comparison = isDate
      ? new Date(aValue) - new Date(bValue)
      : aValue.toString().localeCompare(bValue.toString(), undefined, { sensitivity: 'base' });

    return sortConfig.direction === 'ascending' ? comparison : -comparison;
  });

  const handleSort = (key) => {
    let direction = 'ascending';
    if (sortConfig.key === key && sortConfig.direction === 'ascending') {
      direction = 'descending';
    }
    setSortConfig({ key, direction });
  };

  const getSortArrow = (key) => {
    if (sortConfig.key !== key) return '';
    return sortConfig.direction === 'ascending' ? ' ▲' : ' ▼';
  };

  const handleEnable = (userName) => {
    const confirmed = window.confirm(`Do you really want to enable user '${userName}'?`);
    if (!confirmed) return;

    axios.put(`http://localhost:8015/user/${userName}/enable`)
      .then(response => {
        if (response.data.statusCode === 200) {
          setUsers(prevUsers => prevUsers.filter(user => user.userName !== userName));
          setMessage(`✅ ${response.data.message}`);
        } else {
          setMessage(`❌ Failed: ${response.data.message}`);
        }
      })
      .catch(error => {
        setMessage('❌ Error occurred during enable.');
        console.error(error);
      });
  };

  return (
    <div className="all-accounts-container">
      <h2 className="all-accounts-title">All Suspended Accounts</h2>
      <table className="accounts-table">
        <thead>
          <tr>
            <th onClick={() => handleSort('userName')}>Username{getSortArrow('userName')}</th>
            <th>Email</th>
            <th onClick={() => handleSort('role')}>Role{getSortArrow('role')}</th>
            <th onClick={() => handleSort('active')}>Status{getSortArrow('active')}</th>
            <th onClick={() => handleSort('createdAt')}>Created At{getSortArrow('createdAt')}</th>
            <th>View</th>
            <th>Enable</th> 
          </tr>
        </thead>
        <tbody>
          {sortedUsers.map((user, index) => (
            <tr key={index}>
                <td>{user.userName}</td>
                <td>{user.email}</td>
                <td>{user.role}</td>
                <td>{user.active}</td>
                <td>{user.createdAt ? new Date(user.createdAt).toLocaleString() : 'N/A'}</td>
                <td>
                    <button className="view-btn"    onClick={() => navigate(`/user/${user.userName}`)} >
                        View
                    </button>
                </td>
                <td>
                  <button className="delete-btn" onClick={() => handleEnable(user.userName)}>Enable</button>
                </td>
            </tr>
            ))} 
        </tbody>
        </table>
    </div>
  );
};

export default AllInactiveAccounts;
