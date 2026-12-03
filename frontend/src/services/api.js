import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8019/report', // Adjust as per your reportService
  headers: {
    'Content-Type': 'application/json',
  },
});

export default api;
