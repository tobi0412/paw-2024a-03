import axios from 'axios';
import authService from './authService';

// Crear instancia de axios con configuración base
// En producción usa URL relativa, en desarrollo usa localhost
const apiClient = axios.create({
  baseURL: process.env.NODE_ENV === 'production' ? '/paw-2024a-03/api' : 'http://localhost:8081/api',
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
    const userIdFromHeader = response.headers['x-user-id'];

    if (newAccessToken || newRefreshToken) {
      // Actualizar tokens en el servicio de autenticación
      const currentUser = authService.getCurrentUser();

      // Si tenemos userId en el header y el usuario no lo tiene, actualizarlo
      if (userIdFromHeader && (!currentUser || !currentUser.id)) {
        const userId = parseInt(userIdFromHeader);
        if (!currentUser) {
          // Crear objeto usuario básico con el userId
          authService.setAuthData(
            { id: userId, name: '', email: '' },
            newAccessToken || authService.getAccessToken(),
            newRefreshToken || authService.getRefreshToken()
          );
        } else {
          // Actualizar el userId si no lo tiene
          currentUser.id = userId;
          authService.setAuthData(
            currentUser,
            newAccessToken || authService.getAccessToken(),
            newRefreshToken || authService.getRefreshToken()
          );
        }
      } else if (currentUser) {
        authService.setAuthData(
          currentUser,
          newAccessToken || authService.getAccessToken(),
          newRefreshToken || authService.getRefreshToken()
        );
      }
    } else if (userIdFromHeader) {
      // Si recibimos userId en el header, actualizar el usuario si no lo tiene
      const currentUser = authService.getCurrentUser();
      if (currentUser && !currentUser.id) {
        currentUser.id = parseInt(userIdFromHeader);
        authService.setAuthData(
          currentUser,
          authService.getAccessToken(),
          authService.getRefreshToken()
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

// Utility function to extract ID from a REST URI
// Example: "/api/chefs/123" => 123
function extractIdFromUri(uri) {
  if (!uri) return null;
  const match = String(uri).match(/\/(\d+)$/);
  return match ? parseInt(match[1]) : null;
}

// Helper function to enrich a dish object with IDs extracted from URIs
// This maintains backward compatibility with components expecting chefId and categoryId
function enrichDishWithIds(dish) {
  if (!dish) return dish;

  return {
    ...dish,
    chefId: dish.chef ? extractIdFromUri(dish.chef) : null,
    categoryId: dish.category ? extractIdFromUri(dish.category) : null
  };
}

// Helper to enrich an array of dishes
function enrichDishesWithIds(dishes) {
  if (!Array.isArray(dishes)) return dishes;
  return dishes.map(enrichDishWithIds);
}

// Métodos de API específicos
export const apiService = {
  // Métodos para platos
  async getDishes(page = 1, size = 10) {
    const response = await apiClient.get(`/dishes?page=${page}&size=${size}`);
    return enrichDishesWithIds(response.data);
  },

  async getDishesByChef(chefId) {
    const response = await apiClient.get(`/chefs/${chefId}`, {
      headers: {
        'Accept': 'application/vnd.lunchbox.chefs.dishes.v1+json'
      }
    });
    return enrichDishesWithIds(response.data);
  },

  async getAvailableDishesByChef(chefId, page = 1, size = 50) {
    const normalizedSize = Math.min(Math.max(size, 1), 100);
    const response = await apiClient.get(
      `/dishes?chefId=${chefId}&page=${page}&size=${normalizedSize}`
    );
    return enrichDishesWithIds(response.data);
  },

  async createDish(dishData) {
    const response = await apiClient.post('/dishes/', dishData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  async updateDishStock(dishId, stock) {
    return await apiClient.patch(
      `/dishes/${dishId}`,
      { stock },
      {
        headers: {
          'Content-Type': 'application/vnd.lunchbox.dishes.update.stock.v1+json'
        }
      }
    );
  },

  async updateDishAvailability(dishId, available) {
    return await apiClient.patch(
      `/dishes/${dishId}`,
      { available },
      {
        headers: {
          'Content-Type': 'application/vnd.lunchbox.dishes.update.availability.v1+json'
        }
      }
    );
  },

  async getDishById(dishId) {
    const response = await apiClient.get(`/dishes/${dishId}`);
    return enrichDishWithIds(response.data);
  },

  // Métodos para chefs
  async getChefs(page = 1, size = 10) {
    const response = await apiClient.get(`/chefs/?page=${page}&size=${size}`);
    return response.data;
  },

  async getChefById(chefId) {
    const response = await apiClient.get(`/chefs/${chefId}`);
    return response.data;
  },

  async getFilteredChefs(page = 1, size = 10, filters = {}) {
    console.log('getFilteredChefs - Parámetros recibidos:', { page, size, filters });

    const params = new URLSearchParams();
    params.append('page', page);
    params.append('size', size);

    // Agregar filtro de búsqueda por texto
    if (filters.searchText && filters.searchText.trim()) {
      params.append('search', filters.searchText.trim());
      console.log('getFilteredChefs - Agregando búsqueda:', filters.searchText.trim());
    }

    // Agregar filtros de barrios usando 'neighborhoods' como en el backend
    if (filters.neighborhoods && filters.neighborhoods.length > 0) {
      filters.neighborhoods.forEach(neighborhoodId => {
        params.append('neighborhoods', neighborhoodId);
      });
      console.log('getFilteredChefs - Agregando barrios:', filters.neighborhoods);
    }

    const finalUrl = `/chefs/?${params.toString()}`;
    console.log('getFilteredChefs - URL final construida:', finalUrl);

    const response = await apiClient.get(finalUrl);
    console.log('getFilteredChefs - Respuesta del servidor:', response.data);
    return response;
  },

  async getChefSales(chefId, status, page = 1, size = 10, noCache = false) {
    const url = `/chefs/${chefId}?status=${status}&page=${page}&size=${size}`;
    const config = {
      headers: {
        'Accept': 'application/vnd.lunchbox.chefs.sales.v1+json',
        ...(noCache ? {
          'Cache-Control': 'no-cache, no-store, must-revalidate',
          'Pragma': 'no-cache',
          'Expires': '0'
        } : {})
      }
    };
    return await apiClient.get(noCache ? `${url}&_t=${Date.now()}` : url, config);
  },

  async getChefSalesCounts(chefId) {
    return await apiClient.get(`/chefs/${chefId}`, {
      headers: {
        'Accept': 'application/vnd.lunchbox.chefs.sales.counts.v1+json'
      }
    });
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
    const formData = new FormData();
    formData.append('firstName', userData.firstName);
    formData.append('lastName', userData.lastName);
    formData.append('email', userData.email);
    formData.append('phone', userData.phone);
    formData.append('password', userData.password);
    formData.append('repeatPassword', userData.repeatPassword);

    const response = await apiClient.post('/users/', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  async getCurrentUser() {
    const currentUser = authService.getCurrentUser();
    let userId = null;

    // Intentar obtener userId del objeto usuario
    if (currentUser && currentUser.id) {
      userId = currentUser.id;
    } else {
      // Intentar obtener userId del token
      const accessToken = authService.getAccessToken();
      if (accessToken) {
        userId = authService.getUserIdFromToken(accessToken);
      }
    }

    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    const response = await apiClient.get(`/users/${userId}`);

    // Si el usuario no tenía id, actualizarlo después de obtener los datos
    if (currentUser && !currentUser.id && response.data && response.data.id) {
      currentUser.id = response.data.id;
      authService.setAuthData(
        currentUser,
        authService.getAccessToken(),
        authService.getRefreshToken()
      );
    }

    return response.data;
  },

  // Método para obtener datos completos del chef actual
  async getCurrentChef() {
    const currentUser = authService.getCurrentUser();
    let userId = null;

    // Intentar obtener userId del objeto usuario
    if (currentUser && currentUser.id) {
      userId = currentUser.id;
    } else {
      // Intentar obtener userId del token
      const accessToken = authService.getAccessToken();
      if (accessToken) {
        userId = authService.getUserIdFromToken(accessToken);
      }
    }

    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    const response = await apiClient.get(`/chefs/${userId}`);
    return response.data;
  },

  // Método para editar perfil de usuario
  async editUser(userData) {
    const currentUser = authService.getCurrentUser();
    let userId = null;

    // Intentar obtener userId del objeto usuario
    if (currentUser && currentUser.id) {
      userId = currentUser.id;
    } else {
      // Intentar obtener userId del token
      const accessToken = authService.getAccessToken();
      if (accessToken) {
        userId = authService.getUserIdFromToken(accessToken);
      }
    }

    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    const response = await apiClient.put(`/users/${userId}`, userData);
    return response.data;
  },

  // Método para editar perfil de chef
  async editChef(chefData) {
    const currentUser = authService.getCurrentUser();
    let userId = null;

    // Intentar obtener userId del objeto usuario
    if (currentUser && currentUser.id) {
      userId = currentUser.id;
    } else {
      // Intentar obtener userId del token
      const accessToken = authService.getAccessToken();
      if (accessToken) {
        userId = authService.getUserIdFromToken(accessToken);
      }
    }

    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    const formData = new FormData();

    // Agregar campos del chef
    formData.append('firstName', chefData.firstName);
    formData.append('lastName', chefData.lastName);
    formData.append('phone', chefData.phone);
    formData.append('address', chefData.address);
    formData.append('description', chefData.description);
    formData.append('neighborhoodId', chefData.neighborhoodId);
    formData.append('cash', chefData.cash);
    formData.append('transfer', chefData.transfer);

    // Solo agregar CBU si transfer es true y hay CBU
    if (chefData.transfer && chefData.cbu && chefData.cbu.trim()) {
      formData.append('cbu', chefData.cbu.trim());
    }

    // Solo agregar imagen si existe
    if (chefData.image) {
      formData.append('image', chefData.image);
    }

    const response = await apiClient.put(`/chefs/${userId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  // Método para registrar chef
  async registerChef(userId, chefData) {
    const formData = new FormData();

    // Agregar campos exactamente como los espera el backend
    formData.append('neighborhoodId', chefData.neighborhoodId);
    formData.append('address', chefData.address);
    formData.append('description', chefData.description);
    formData.append('cash', chefData.cash);
    formData.append('transfer', chefData.transfer);

    // Solo agregar CBU si transfer es true y hay CBU
    if (chefData.transfer && chefData.cbu && chefData.cbu.trim()) {
      formData.append('cbu', chefData.cbu.trim());
    }

    // Solo agregar imagen si existe
    if (chefData.image) {
      formData.append('image', chefData.image);
    }

    const response = await apiClient.post(`/chefs/${userId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  // Método para crear una orden
  async createOrder(chefId, dishIds, quantities, paymentMethod = null) {
    const requestBody = {
      chefId,
      dishIds,
      quantities
    };

    // Agregar método de pago si se proporciona
    if (paymentMethod) {
      requestBody.paymentMethod = paymentMethod;
    }

    const response = await apiClient.post('/orders', requestBody, {
      headers: {
        'Content-Type': 'application/json'
      }
    });
    return response.data;
  },

  // Método para obtener pedidos del usuario
  async getUserOrders(userId, page = 1, size = 10, noCache = false) {
    const url = `/users/${userId}/orders?page=${page}&size=${size}`;
    const config = {
      headers: {
        'Accept': 'application/vnd.lunchbox.users.orders.v1+json',
        ...(noCache ? {
          'Cache-Control': 'no-cache, no-store, must-revalidate',
          'Pragma': 'no-cache',
          'Expires': '0'
        } : {})
      }
    };
    return await apiClient.get(noCache ? `${url}&_t=${Date.now()}` : url, config);
  },

  // Método para actualizar el estado de un pedido (solo chef)
  async updateOrderStatus(orderId, status) {
    const response = await apiClient.patch(
      `/orders/${orderId}`,
      { status },
      {
        headers: {
          'Content-Type': 'application/vnd.lunchbox.orders.update.status.v1+json'
        }
      }
    );
    return response.data;
  },

  // Método para subir comprobante de pago
  async uploadPaymentReceipt(orderId, imageFile) {
    const formData = new FormData();
    formData.append('image', imageFile);

    const response = await apiClient.post(
      `/orders/${orderId}`,
      formData,
      {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
    );
    return response.data;
  },

  // Método para rechazar el pago (resetea el comprobante)
  async rejectPayment(orderId) {
    const response = await apiClient.post(
      `/orders/${orderId}`,
      {},
      {
        headers: {
          'Content-Type': 'application/vnd.lunchbox.orders.reject.payment.v1+json'
        }
      }
    );
    return response.data;
  },

  // Método para calificar una orden (dejar review)
  async rateOrder(orderId, rating, comment) {
    const response = await apiClient.post(
      `/reviews/orders/${orderId}`,
      {
        rating: rating,
        comment: comment || ''
      },
      {
        headers: {
          'Content-Type': 'application/vnd.lunchbox.orders.rate.v1+json'
        }
      }
    );
    return response.data;
  },

  // Método genérico para peticiones personalizadas
  async request(config) {
    return await apiClient(config);
  }
};

export default apiClient;
