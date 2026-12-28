import axios from 'axios';

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api';

const axiosClient = axios.create({
  baseURL,
  headers: {
    'Content-Type': 'application/json',
  },
});

axiosClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('jobtrack_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const isAuthRoute = error.config?.url?.includes('/auth/login') || error.config?.url?.includes('/auth/register');
    if (status === 401 && !isAuthRoute && localStorage.getItem('jobtrack_token')) {
      localStorage.removeItem('jobtrack_token');
      localStorage.removeItem('jobtrack_user');
      window.dispatchEvent(new Event('jobtrack:unauthorized'));
    }
    return Promise.reject(error);
  }
);

export const extractErrorMessage = (error, fallback = 'Something went wrong. Please try again.') => {
  const data = error?.response?.data;
  if (!data) return error?.message || fallback;
  if (data.validationErrors && Object.keys(data.validationErrors).length > 0) {
    const first = Object.values(data.validationErrors)[0];
    return `${first}`;
  }
  return data.message || fallback;
};

export default axiosClient;
