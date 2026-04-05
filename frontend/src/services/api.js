import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api';

const api = axios.create({
  baseURL: API_BASE_URL,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('pc_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const authApi = {
  login: (payload) => api.post('/auth/login', payload),
  register: (payload) => api.post('/auth/register', payload),
};

export const productApi = {
  getProducts: (params) => api.get('/products', { params }),
  searchProducts: (query, page = 0, size = 12) => api.get('/products/search', { params: { query, page, size } }),
  getProduct: (productId, params) => api.get(`/products/${productId}`, { params }),
  getListings: (productId) => api.get(`/listings/${productId}`),
  getNearbyStores: (params) => api.get('/stores/nearby', { params }),
};

export const cartApi = {
  getCart: () => api.get('/cart'),
  addItem: (payload) => api.post('/cart', payload),
  removeItem: (productId) => api.delete(`/cart/${productId}`),
};

export const adminApi = {
  loadProducts: (targetCount = 1000, includeLocalFiles = false) => api.post('/admin/load-products', null, { params: { targetCount, includeLocalFiles } }),
  loadLocalFiles: () => api.post('/admin/load-products/local-files'),
};

export const alertApi = {
  getAlerts: () => api.get('/alerts'),
  subscribe: (productId) => api.post('/alerts', { productId }),
  unsubscribe: (productId) => api.delete(`/alerts/${productId}`),
};

export const notificationApi = {
  getNotifications: () => api.get('/notifications'),
  markRead: (notificationId) => api.put(`/notifications/${notificationId}/read`),
};

export default api;
