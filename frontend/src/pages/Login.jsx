//   const handleLogin = async (e) => {
//     e.preventDefault();
//     setErrorMsg('');

//     try {
//       const response = await axios.post('http://localhost:8025/auth/login', {
//         userName,
//         password,
//       });

//       const token = response.data.token;

//       // Save token to localStorage
//       localStorage.setItem('token', token);

//       // Decode token to extract role and username
//       const decodedToken = jwtDecode(token);
//       const role = decodedToken.role;          // Assuming token includes "role"
//       const username = decodedToken.sub;       // Standard JWT subject claim

//       localStorage.setItem('userRole', role);
//       localStorage.setItem('userName', username);

//       // Redirect based on role
//       if (role === 'ADMIN') {
//         navigate('/dashboard');
//       } else if (role === 'INVESTIGATOR') {
//         navigate('/investigator-dashboard');
//       } else {
//         setErrorMsg('Unauthorized role');
//       }
//     } catch (err) {
//       console.error('Login failed:', err);
//       setErrorMsg('Invalid username or password.');
//     }
//   };
// ----------------------
// 

import { jwtDecode } from "jwt-decode";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import { useState } from "react";
import "../style/Login.css";

const Login = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({ userName: "", password: "" });
  const [error, setError] = useState("");

  const logout = () => {
    localStorage.clear();
    alert("Session expired. Please login again.");
    navigate("/login");
  };

  const handleLogin = async (e) => {
    e.preventDefault(); // prevent form reload

    try {
/*      const response = await axios.post("http://localhost:8025/auth/login", formData);  */
      const response = await axios.post("http://localhost:8030/auth/login", formData,
        {
          headers: {
            "Content-Type": "application/json"
          }
        }
      );
      const { token } = response.data;

      // Decode the token
      const decoded = jwtDecode(token);
      const { sub: userName, role, exp } = decoded;

      // Store values
      localStorage.setItem("token", token);
      localStorage.setItem("userName", userName);
      localStorage.setItem("role", role);

      // Calculate auto logout time
      const currentTime = Date.now(); // in ms
      const expiryTime = exp * 1000;  // convert seconds to ms
      const timeout = expiryTime - currentTime;

      if (timeout > 0) {
        setTimeout(logout, timeout);
      }

      // Redirect based on role
      if (role === "Admin") {
        navigate("/admin");
      } else if (role === "Manager") {
        navigate("/manager");
      } else if (role === "Investigator") {
        navigate("/dashboard");
      } else {
        navigate("/");
      }
    } catch (err) {
      setError("Invalid credentials or server error.");
    }
  };

  return (
    <div className="login-container">
      <form onSubmit={handleLogin} className="login-form">
        <h2>Login</h2>
        {error && <p className="error-message">{error}</p>}
        <div className="form-group">
          <label>Username:</label>
          <input
            type="text"
            placeholder="Username"
            name="userName"
            value={formData.userName}
            onChange={(e) => setFormData({ ...formData, userName: e.target.value })}
            required
          />
        </div>
        <div className="form-group">
          <label>Password:</label>
          <input
            type="password"
            placeholder="Password"
            name="password"
            value={formData.password}
            onChange={(e) => setFormData({ ...formData, password: e.target.value })}
            required
          />
        </div>
        <button type="submit" className="login-button">Login</button>
      </form>
    </div>
  );
};

export default Login;

