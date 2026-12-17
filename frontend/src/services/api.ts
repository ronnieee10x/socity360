import axios from 'axios';

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor for API calls
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('society360_access_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor for handling 401s
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config || {};
    const requestUrl: string = originalRequest.url || '';
    const isAuthPublicEndpoint =
      requestUrl.includes('/auth/login') ||
      requestUrl.includes('/auth/register') ||
      requestUrl.includes('/auth/refresh-token') ||
      requestUrl.includes('/auth/forgot-password') ||
      requestUrl.includes('/auth/reset-password');

    if (error.response?.status === 401 && !originalRequest._retry && !isAuthPublicEndpoint) {
      originalRequest._retry = true;
      const refreshToken = localStorage.getItem('society360_refresh_token');
      if (refreshToken) {
        try {
          const res = await axios.post('/api/v1/auth/refresh-token', { refreshToken });
          if (res.data?.success && res.data?.data?.accessToken) {
            const { accessToken: newToken, refreshToken: newRefresh, user } = res.data.data;
            localStorage.setItem('society360_access_token', newToken);
            if (newRefresh) {
              localStorage.setItem('society360_refresh_token', newRefresh);
            }
            if (user) {
              localStorage.setItem('society360_user', JSON.stringify(user));
            }
            originalRequest.headers = originalRequest.headers || {};
            originalRequest.headers.Authorization = `Bearer ${newToken}`;
            return api(originalRequest);
          }
        } catch (refreshError) {
          localStorage.removeItem('society360_access_token');
          localStorage.removeItem('society360_refresh_token');
          localStorage.removeItem('society360_user');
          window.location.href = '/login';
        }
      }
    }
    return Promise.reject(error);
  }
);

export default api;
