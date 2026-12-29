import axios from 'axios';
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/api',
  withCredentials: true,
});
api.interceptors.response.use(
  (r) => r,
  (error) => {
    if (error.response?.status === 401) window.dispatchEvent(new CustomEvent('spnc:unauthorized'));
    if (error.response?.status === 403) window.dispatchEvent(new CustomEvent('spnc:forbidden'));
    return Promise.reject(error);
  },
);
