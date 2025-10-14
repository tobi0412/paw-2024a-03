import axios from 'axios';
import authService from './authService';

// Crear instancia de axios con configuración base
const apiClient = axios.create({
  baseURL: 'http://localhost:8081/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Interceptor para agregar token de autorización a las peticiones
apiClient.interceptors.request.use(
  (config) => {
    const token = authService.getAccessToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Interceptor para manejar respuestas y renovación de tokens
apiClient.interceptors.response.use(
  (response) => {
    // Verificar si recibimos nuevos tokens en la respuesta
    const newAccessToken = response.headers['access-token'];
    const newRefreshToken = response.headers['refresh-token'];
    
    if (newAccessToken || newRefreshToken) {
      // Actualizar tokens en el servicio de autenticación
      const currentUser = authService.getCurrentUser();
      if (currentUser) {
        authService.setAuthData(
          currentUser,
          newAccessToken || authService.getAccessToken(),
          newRefreshToken || authService.getRefreshToken()
        );
      }
    }
    
    return response;
  },
  async (error) => {
    const originalRequest = error.config;

    // Si recibimos 401 y no hemos intentado renovar el token
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      try {
        // Intentar renovar el token
        const refreshSuccess = await authService.refreshTokens();
        
        if (refreshSuccess) {
          // Reintentar la petición original con el nuevo token
          const newToken = authService.getAccessToken();
          if (newToken) {
            originalRequest.headers.Authorization = `Bearer ${newToken}`;
            return apiClient(originalRequest);
          }
        }
      } catch (refreshError) {
        console.error('Error renovando token:', refreshError);
        // Si no se puede renovar, limpiar autenticación y redirigir
        authService.logout();
        window.location.hash = '#/login';
      }
    }

    return Promise.reject(error);
  }
);

// Métodos de API específicos
export const apiService = {
  // Métodos para platos
  async getDishes(page = 1, size = 10) {
    const response = await apiClient.get(`/dishes?page=${page}&size=${size}`);
    return response.data;
  },

  async getDishesByChef(chefId) {
    const response = await apiClient.get(`/dishes?chefId=${chefId}`);
    return response.data;
  },

  async getDishById(dishId) {
    const response = await apiClient.get(`/dishes/${dishId}`);
    return response.data;
  },

  // Métodos para chefs
  async getChefs(page = 1, size = 10) {
    const response = await apiClient.get(`/chef/?page=${page}&size=${size}`);
    return response.data;
  },

  async getChefById(chefId) {
    const response = await apiClient.get(`/chef/${chefId}`);
    return response.data;
  },

  // Métodos para barrios (requieren autenticación)
  async getNeighborhoods() {
    const response = await apiClient.get('/neighborhoods');
    return response.data;
  },

  // Métodos para categorías
  async getCategories() {
    const response = await apiClient.get('/categories');
    return response.data;
  },

  // Métodos de autenticación
  async signup(userData) {
    const response = await apiClient.post('/user', userData);
    return response.data;
  },

  async getCurrentUser() {
    const response = await apiClient.get('/user');
    return response.data;
  },

  // Método genérico para peticiones personalizadas
  async request(config) {
    return await apiClient(config);
  }
};

export default apiClient;
