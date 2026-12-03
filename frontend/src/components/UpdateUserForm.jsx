// // src/components/UpdateUserForm.jsx
// import React, { useEffect, useState } from 'react';
// import axios from 'axios';
// import { useParams } from 'react-router-dom';
// import '../style/UpdateUserForm.css';

// // Import sidebars
// import AdminSidebar from './AdminSidebar';
// import ManagerSidebar from './ManagerSidebar';
// import OperationsSidebar from './OperationsSidebar';

// const UpdateUserForm = () => {
//   const { userName } = useParams(); // ✅ Get from route
//   const [user, setUser] = useState({});
//   const [formData, setFormData] = useState({});
//   const [message, setMessage] = useState('');
//   const role = localStorage.getItem('role');

//   useEffect(() => {
//     axios.get(`http://localhost:8015/user/get/${userName}`)
//       .then(res => {
//         if (res.data.statusCode === 200) {
//           setUser(res.data.data);
//         //   setFormData({ role }); // include current user’s role
//         setFormData({
//             ...res.data.data, // full details of target user
//             editorRole: role  // role of logged-in user
//             });
//         }
//       })
//       .catch(() => setMessage('Failed to load user data'));
//   }, [userName]);

//   const handleChange = (e) => {
//     const { name, value } = e.target;
//     setFormData(prev => ({ ...prev, [name]: value }));
//   };

//   const handleSubmit = async (e) => {
//     e.preventDefault();
//     try {
//       const res = await axios.put(`http://localhost:8015/user/update/${userName}`, formData);
//       if (res.data.statusCode === 200) {
//         setMessage('User updated successfully. User is now disabled (if not Admin).');
//       } else {
//         setMessage(res.data.message);
//       }
//     } catch (err) {
//       setMessage('Update failed.');
//     }
//   };

//   const canEdit = (field) => {
//     if (role === 'Admin') return true;
//     if (role === 'Manager') return !['role'].includes(field);
//     if (role === 'Investigator') return field === 'password';
//     return false;
//   };

//   const renderSidebar = () => {
//     if (role === 'Admin') return <AdminSidebar />;
//     if (role === 'Manager') return <ManagerSidebar />;
//     return <OperationsSidebar selected="Update User" setSelected={() => {}} />;
//   };

//   return (
//     <div className="dashboard-container">
//       {renderSidebar()}
//       <div className="update-user-form-container">
//         <h2>Update User: {userName}</h2>
//         {message && (
//         <p className={message.includes("successfully") ? "success-message" : "error-message"}>
//             {message}
//         </p>
//         )}
//         <form className="update-user-form" onSubmit={handleSubmit}>
//           <label>
//             Full Name:
//             <input
//               type="text"
//               name="fullName"
//               value={formData.fullName || user.fullName || ''}
//               onChange={handleChange}
//               disabled={!canEdit('fullName')}
//             />
//           </label>

//           <label>
//             Email:
//             <input
//               type="email"
//               name="email"
//               value={formData.email || user.email || ''}
//               onChange={handleChange}
//               disabled={!canEdit('email')}
//             />
//           </label>

//           <label>
//             Phone Number:
//             <input
//               type="text"
//               name="phoneNumber"
//               value={formData.phoneNumber || user.phoneNumber || ''}
//               onChange={handleChange}
//               disabled={!canEdit('phoneNumber')}
//             />
//           </label>

//           <label>
//             Password:
//             <input
//               type="password"
//               name="password"
//               placeholder="Enter new password"
//               onChange={handleChange}
//               disabled={!canEdit('password')}
//             />
//           </label>

//           <label>
//             Role:
//             <select
//               name="role"
//               value={formData.role || user.role || ''}
//               onChange={handleChange}
//               disabled={!canEdit('role')}
//             >
//               <option value="Admin">Admin</option>
//               <option value="Manager">Manager</option>
//               <option value="Investigator">Investigator</option>
//             </select>
//           </label>

//           <button type="submit">Update</button>
//         </form>
//       </div>
//     </div>
//   );
// };

// export default UpdateUserForm;

// src/components/UpdateUserForm.jsx

import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { useParams, useNavigate } from 'react-router-dom';
import '../style/UpdateUserForm.css';

// Sidebars
import AdminSidebar from './AdminSidebar';
import ManagerSidebar from './ManagerSidebar';
import OperationsSidebar from './OperationsSidebar';

const UpdateUserForm = () => {
  const { userName } = useParams(); // Get from URL
  const navigate = useNavigate();   // To redirect
  const [user, setUser] = useState({});
  const [formData, setFormData] = useState({});
  const [message, setMessage] = useState('');
  const role = localStorage.getItem('role');

  // Load user on mount
  useEffect(() => {
    axios.get(`http://localhost:8015/user/get/${userName}`)
      .then(res => {
        if (res.data.statusCode === 200) {
          setUser(res.data.data);
          setFormData({
            ...res.data.data,
            editorRole: role
          });
        }
      })
      .catch(() => setMessage('Failed to load user data.'));
  }, [userName]);

  // Handle form field changes
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  // Submit form
  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const res = await axios.put(`http://localhost:8015/user/update/${userName}`, formData);
      if (res.data.statusCode === 200) {
        setMessage('User updated successfully. Redirecting in 5 seconds...');
        setTimeout(() => {
          navigate(`/user/${userName}`);  // Go to UserDetails
        }, 5000);
      } else {
        setMessage(res.data.message);
      }
    } catch (err) {
      setMessage('Update failed.');
    }
  };

  // Check if a field can be edited
  const canEdit = (field) => {
    if (role === 'Admin') return true;
    if (role === 'Manager') return !['role'].includes(field);
    if (role === 'Investigator') return field === 'password';
    return false;
  };

  // Render appropriate sidebar
  const renderSidebar = () => {
    if (role === 'Admin') return <AdminSidebar />;
    if (role === 'Manager') return <ManagerSidebar />;
    return <OperationsSidebar selected="Update User" setSelected={() => {}} />;
  };

  return (
    <div className="dashboard-container">
      {renderSidebar()}
      <div className="update-user-form-container">
        <h2>Update User: {userName}</h2>
        {message && (
          <p className={message.toLowerCase().includes('success') ? 'success-message' : 'error-message'}>
            {message}
          </p>
        )}

        <form className="update-user-form" onSubmit={handleSubmit}>
          <label>
            Full Name:
            <input
              type="text"
              name="fullName"
              value={formData.fullName || ''}
              onChange={handleChange}
              disabled={!canEdit('fullName')}
            />
          </label>

          <label>
            Email:
            <input
              type="email"
              name="email"
              value={formData.email || ''}
              onChange={handleChange}
              disabled={!canEdit('email')}
            />
          </label>

          <label>
            Phone Number:
            <input
              type="text"
              name="phoneNumber"
              value={formData.phoneNumber || ''}
              onChange={handleChange}
              disabled={!canEdit('phoneNumber')}
            />
          </label>

          <label>
            Password:
            <input
              type="password"
              name="password"
              placeholder="Enter new password"
              onChange={handleChange}
              disabled={!canEdit('password')}
            />
          </label>

          <label>
            Role:
            <select
              name="role"
              value={formData.role || ''}
              onChange={handleChange}
              disabled={!canEdit('role')}
            >
              <option value="Admin">Admin</option>
              <option value="Manager">Manager</option>
              <option value="Investigator">Investigator</option>
            </select>
          </label>

          <button type="submit">Update</button>
        </form>
      </div>
    </div>
  );
};

export default UpdateUserForm;
