import axios from 'axios';
import authService from './authService';
import {
  extractIdFromUri,
  toApiPath,
  getChefIdFromUri,
  getDishIdFromUri,
  getUserIdFromUri,
  getResourceUri,
  resolveChefId,
  resolveUserId,
  resolveDishId,
  getNeighborhoodIdFromEntity
} from '../utils/resourceHelpers';
import { ORDER_STATUS_FILTER } from '../constants/orderStatus';
import { PAYMENT_ACTION } from '../constants/paymentAction';

// En producción usa URL relativa, en desarrollo usa localhost
const apiClient = axios.create({
  baseURL: process.env.NODE_ENV === 'production' ? '/paw-2024a-03/api' : 'http://localhost:8081/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});


// Supported languages for the application
const SUPPORTED_LANGUAGES = ['es', 'en'];
const DEFAULT_LANGUAGE = 'en';

// Get browser language normalized to supported languages
const getBrowserLanguage = () => {
  const browserLang = navigator.language || navigator.userLanguage || '';
  const baseLang = browserLang.split('-')[0].toLowerCase();
  return SUPPORTED_LANGUAGES.includes(baseLang) ? baseLang : DEFAULT_LANGUAGE;
};

apiClient.interceptors.request.use(
  (config) => {
    // Add Accept-Language header based on user's language preference
    // Falls back to browser language (if supported) or default
    const savedLanguage = localStorage.getItem('language');
    const language = savedLanguage || getBrowserLanguage();
    config.headers['Accept-Language'] = language;

    // Add authorization token if available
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

apiClient.interceptors.response.use(
  (response) => {
    // Axios normaliza los headers a minúsculas, pero mantiene los guiones
    // El backend envía 'access-token' y 'refresh-token' en kebab-case
    const newAccessToken = response.headers['access-token'] || response.headers['Access-Token'];
    const newRefreshToken = response.headers['refresh-token'] || response.headers['Refresh-Token'];
    const currentUser = authService.getCurrentUser();

    if (newAccessToken || newRefreshToken) {
      authService.setAuthData(
        currentUser,
        newAccessToken || authService.getAccessToken(),
        newRefreshToken || authService.getRefreshToken()
      );
    }

    return response;
  },
  async (error) => {
    const originalRequest = error.config;

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      const refreshToken = authService.getRefreshToken();
      
      if (!refreshToken) {
        // No hay refresh token disponible, hacer logout
        authService.logout();
        window.location.hash = '#/login';
        return Promise.reject(error);
      }

      try {
        // Retry el request original usando refresh token directamente
        // El backend renovará los tokens automáticamente y los enviará en los headers
        // El interceptor de respuesta (líneas 43-57) actualizará los tokens cuando los detecte
        originalRequest.headers.Authorization = `Bearer ${refreshToken}`;
        const response = await apiClient(originalRequest);
        
        // El interceptor de respuesta ya actualiza los tokens cuando detecta
        // access-token y refresh-token en los headers de la respuesta
        return response;
      } catch (refreshError) {
        console.error('Error renovando token:', refreshError);
        // Si el refresh token también es inválido o expirado, hacer logout
        authService.logout();
        window.location.hash = '#/login';
        return Promise.reject(refreshError);
      }
    }

    return Promise.reject(error);
  }
);

const ensureUserId = () => {
  const direct = authService.getCurrentUserId();
  if (direct) return direct;
  const token = authService.getAccessToken();
  return token ? authService.getUserIdFromToken(token) : null;
};


// Helpers genéricos para construir paths a partir de URIs o IDs
const buildOrderPath = (orderRef, subPath = '') => {
  // Intentar primero con la URI/self del recurso
  const basePathFromUri = toApiPath(orderRef);

  let basePath = basePathFromUri;

  if (!basePath) {
    // Fallback: extraer ID de la URI o aceptar un ID directo (número o string numérica)
    let orderId = extractIdFromUri(orderRef, 'orders');

    if (!orderId) {
      if (typeof orderRef === 'number') {
        orderId = String(orderRef);
      } else if (typeof orderRef === 'string' && /^\d+$/.test(orderRef)) {
        orderId = orderRef;
      }
    }

    if (!orderId) {
      throw new Error('Order identifier is required');
    }

    basePath = `/orders/${orderId}`;
  }

  if (!subPath) {
    return basePath;
  }

  const suffix = subPath.startsWith('/') ? subPath : `/${subPath}`;
  return `${basePath}${suffix}`;
};

const buildDishPath = (dishRef, subPath = '') => {
  const basePathFromUri = toApiPath(dishRef);

  let basePath = basePathFromUri;

  if (!basePath) {
    let dishId = resolveDishId(dishRef);

    if (!dishId && (typeof dishRef === 'string' || typeof dishRef === 'number')) {
      const parsed = parseInt(dishRef, 10);
      if (!Number.isNaN(parsed)) {
        dishId = parsed;
      }
    }

    if (!dishId && getResourceUri(dishRef)) {
      const extracted = extractIdFromUri(dishRef, 'dishes');
      if (extracted) {
        dishId = parseInt(extracted, 10);
      }
    }

    if (!dishId) {
      throw new Error('Dish identifier is required');
    }

    basePath = `/dishes/${dishId}`;
  }

  if (!subPath) {
    return basePath;
  }

  const suffix = subPath.startsWith('/') ? subPath : `/${subPath}`;
  return `${basePath}${suffix}`;
};

export const apiService = {
  async getDishes(page = 1, size = 10) {
    const response = await apiClient.get(`/dishes?page=${page}&size=${size}`, {
      headers: {
        Accept: 'application/json'
      }
    });
    return response.data;
  },

  async getDishesByChef(chefRef) {
    const headers = {
      Accept: 'application/vnd.lunchbox.dishes.all.v1+json'
    };

    // Si viene un DTO de chef con link a sus platos, aprovecharlo
    if (chefRef && typeof chefRef === 'object' && chefRef.dishes) {
      const url = toApiPath(chefRef.dishes);
      const response = await apiClient.get(url, { headers });
      return response.data;
    }

    const chefId = resolveChefId(chefRef);
    // Para el ChefPanel: obtener TODOS los platos (disponibles y no disponibles)
    const response = await apiClient.get(`/dishes?chefId=${chefId}`, {
      headers
    });
    return response.data;
  },

  async getAvailableDishesByChef(chefRef, page = 1, size = 50) {
    const chefId = resolveChefId(chefRef);
    const normalizedSize = Math.min(Math.max(size, 1), 100);
    const response = await apiClient.get(
      `/dishes?chefId=${chefId}&page=${page}&size=${normalizedSize}`,
      {
        headers: {
          Accept: 'application/vnd.lunchbox.dishes.available.v1+json'
        }
      }
    );
    return response.data;
  },

  async createDish(dishData) {
    const response = await apiClient.post('/dishes/', dishData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  async updateDishStock(dishRef, stock) {
    const dishId = resolveDishId(dishRef);
    return await apiClient.patch(`/dishes/${dishId}`, { stock });
  },

  async updateDishAvailability(dishRef, available) {
    const dishId = resolveDishId(dishRef);
    return await apiClient.patch(`/dishes/${dishId}`, { available });
  },

  async updateDish(dishRef, formData) {
    const dishId = resolveDishId(dishRef);
    return await apiClient.put(`/dishes/${dishId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  async getDishById(dishRef) {
    // Preferir URI/self si está disponible
    const urlFromUri = toApiPath(dishRef);
    if (urlFromUri) {
      const response = await apiClient.get(urlFromUri);
      return response.data;
    }

    const resolvedDishId = resolveDishId(dishRef);
    if (!resolvedDishId) {
      throw new Error('Dish identifier is required');
    }
    const response = await apiClient.get(`/dishes/${resolvedDishId}`);
    return response.data;
  },

  async getChefs(page = 1, size = 10) {
    const response = await apiClient.get(`/chefs/?page=${page}&size=${size}`);
    return response.data;
  },

  async getChefById(chefRef) {
    const resolvedChefId = resolveChefId(chefRef);
    if (!resolvedChefId) {
      throw new Error('Chef identifier is required');
    }

    const response = await apiClient.get(`/chefs/${resolvedChefId}`);
    return response.data;
  },

  async getFilteredChefs(page = 1, size = 10, filters = {}) {

    const params = new URLSearchParams();
    params.append('page', page);
    params.append('size', size);

    if (filters.searchText && filters.searchText.trim()) {
      params.append('search', filters.searchText.trim());
    }

    if (filters.neighborhoods && filters.neighborhoods.length > 0) {
      const resolvedNeighborhoods = filters.neighborhoods
        .map((neighborhoodRef) => getNeighborhoodIdFromEntity(neighborhoodRef))
        .filter((value) => value !== null && value !== undefined);

      resolvedNeighborhoods.forEach((id) => {
        params.append('neighborhoods', id);
      });
    }

    // Add order parameter (default -2 for rating descending)
    const orderValue = filters.order !== undefined ? filters.order : -2;
    params.append('order', orderValue);

    const finalUrl = `/chefs/?${params.toString()}`;

    const response = await apiClient.get(finalUrl);
    return response;
  },

  async getChefSales(chefRef, status, page = 1, size = 10, noCache = false) {
    const chefId =
      resolveChefId(chefRef) ||
      resolveUserId(chefRef) ||
      (typeof chefRef === 'number' ? chefRef : null);

    if (!chefId) {
      throw new Error('No se pudo obtener el ID del chef');
    }

    // Si el DTO de chef trae link de ventas, usarlo como base
    let basePath = null;
    if (chefRef && typeof chefRef === 'object' && chefRef.sales) {
      basePath = toApiPath(chefRef.sales);
    }

    let url;
    if (basePath) {
      const [path, existingQuery] = basePath.split('?', 2);
      const params = new URLSearchParams(existingQuery || '');
      params.set('status', status);
      params.set('page', page);
      params.set('size', size);
      url = `${path}?${params.toString()}`;
    } else {
      // Usar el nuevo endpoint RESTful: /chefs/{chefId}/orders
      const params = new URLSearchParams();
      params.append('status', status);
      params.append('page', page);
      params.append('size', size);
      url = `/chefs/${chefId}/orders?${params.toString()}`;
    }

    const config = {
      headers: {
        'Accept': 'application/json',
        ...(noCache ? {
          'Cache-Control': 'no-cache, no-store, must-revalidate',
          'Pragma': 'no-cache',
          'Expires': '0'
        } : {})
      }
    };
    return await apiClient.get(url, config);
  },

  async getChefSalesCounts(chefRef) {
    const chefId = resolveChefId(chefRef) || resolveUserId(chefRef) || 
                   (typeof chefRef === 'number' ? chefRef : null);

    if (!chefId) {
      throw new Error('No se pudo obtener el ID del chef');
    }

    // Si viene un ChefDto con link de ordersCount, usarlo
    if (chefRef && typeof chefRef === 'object' && chefRef.ordersCount) {
      const url = toApiPath(chefRef.ordersCount);
      return await apiClient.get(url, {
        headers: {
          'Accept': 'application/json'
        }
      });
    }

    // Usar el nuevo endpoint RESTful: /chefs/{chefId}/orders/count
    return await apiClient.get(`/chefs/${chefId}/orders/count`, {
      headers: {
        'Accept': 'application/json'
      }
    });
  },

  async getNeighborhoods(forceRefresh = false) {
    // Browser handles HTTP caching automatically via Cache-Control headers
    const config = forceRefresh ? {
      headers: {
        'Cache-Control': 'no-cache'
      }
    } : {};
    const response = await apiClient.get('/neighborhoods', config);
    return response.data;
  },

  async getCategories(forceRefresh = false) {
    // Browser handles HTTP caching automatically via Cache-Control headers
    const config = forceRefresh ? {
      headers: {
        'Cache-Control': 'no-cache'
      }
    } : {};
    const response = await apiClient.get('/categories', config);
    return response.data;
  },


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

  async getCurrentUser(forceRefresh = false) {
    const userId = ensureUserId();
    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    // Browser handles HTTP caching automatically via Cache-Control headers
    const config = forceRefresh ? {
      headers: {
        'Cache-Control': 'no-cache'
      }
    } : {};
    const response = await apiClient.get(`/users/${userId}`, config);
    return response.data;
  },

  async getCurrentChef() {
    const userId = ensureUserId();
    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    const response = await apiClient.get(`/chefs/${userId}`);
    return response.data;
  },

  async editUser(userData) {
    const userId = ensureUserId();
    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    const response = await apiClient.put(`/users/${userId}`, userData);
    return response.data;
  },

  async editChef(chefData) {
    const userId = ensureUserId();
    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    const formData = new FormData();

    formData.append('firstName', chefData.firstName);
    formData.append('lastName', chefData.lastName);
    formData.append('phone', chefData.phone);
    formData.append('address', chefData.address);
    formData.append('description', chefData.description);
    const neighborhoodId =
      getNeighborhoodIdFromEntity(chefData.neighborhood ?? chefData.neighborhoodId);
    if (!neighborhoodId) {
      throw new Error('Debe seleccionar un barrio válido');
    }
    formData.append('neighborhoodId', neighborhoodId);
    formData.append('cash', chefData.cash);
    formData.append('transfer', chefData.transfer);

    if (chefData.transfer && chefData.cbu && chefData.cbu.trim()) {
      formData.append('cbu', chefData.cbu.trim());
    }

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

  async registerChef(userRef, chefData) {
    const userId = resolveUserId(userRef) || ensureUserId();
    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }
    const formData = new FormData();

    const neighborhoodId =
      getNeighborhoodIdFromEntity(chefData.neighborhood ?? chefData.neighborhoodId);
    if (!neighborhoodId) {
      throw new Error('Debe seleccionar un barrio válido');
    }
    formData.append('neighborhoodId', neighborhoodId);
    formData.append('address', chefData.address);
    formData.append('description', chefData.description);
    formData.append('cash', chefData.cash);
    formData.append('transfer', chefData.transfer);

    if (chefData.transfer && chefData.cbu && chefData.cbu.trim()) {
      formData.append('cbu', chefData.cbu.trim());
    }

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

  async createOrder(chefRef, dishRefs, quantities, paymentMethod = null) {
    const chefId = resolveChefId(chefRef);
    const dishIds = Array.isArray(dishRefs)
      ? dishRefs.map((d) => resolveDishId(d))
      : [];
    const requestBody = {
      chefId,
      dishIds,
      quantities
    };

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

  async getUserOrders(userRef, page = 1, size = 10, status = ORDER_STATUS_FILTER.ALL, noCache = false) {
    const userId = resolveUserId(userRef) || ensureUserId();

    // Si viene un UserDto con link de órdenes, usarlo como base
    let basePath = null;
    if (userRef && typeof userRef === 'object' && userRef.orders) {
      basePath = toApiPath(userRef.orders);
    }

    let url;
    if (basePath) {
      const [path, existingQuery] = basePath.split('?', 2);
      const params = new URLSearchParams(existingQuery || '');
      params.set('page', page);
      params.set('size', size);
      if (status !== ORDER_STATUS_FILTER.ALL) {
        params.set('status', status);
      } else {
        params.delete('status');
      }
      url = `${path}?${params.toString()}`;
    } else {
      // Usar el nuevo endpoint RESTful: /users/{userId}/orders
      const params = new URLSearchParams();
      params.append('page', page);
      params.append('size', size);
      if (status !== ORDER_STATUS_FILTER.ALL) {
        params.append('status', status);
      }
      url = `/users/${userId}/orders?${params.toString()}`;
    }
    const config = {
      headers: {
        'Accept': 'application/json',
        ...(noCache ? {
          'Cache-Control': 'no-cache, no-store, must-revalidate',
          'Pragma': 'no-cache',
          'Expires': '0'
        } : {})
      }
    };
    return await apiClient.get(url, config);
  },

  async updateOrderStatus(orderRef, status) {
    const url = buildOrderPath(orderRef);
    const formData = new FormData();
    formData.append('status', status);

    const response = await apiClient.patch(url, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  async uploadPaymentReceipt(orderRef, imageFile) {
    const url = buildOrderPath(orderRef);
    const formData = new FormData();
    formData.append('paymentAction', PAYMENT_ACTION.UPLOAD_RECEIPT);
    formData.append('image', imageFile);

    const response = await apiClient.patch(url, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  async rejectPayment(orderRef) {
    const url = buildOrderPath(orderRef);
    const formData = new FormData();
    formData.append('paymentAction', PAYMENT_ACTION.REJECT_PAYMENT);

    const response = await apiClient.patch(url, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  async rateOrder(orderRef, rating, comment) {
    const url = buildOrderPath(orderRef);
    const formData = new FormData();
    formData.append('rating', String(rating));
    if (comment && comment.trim()) {
      formData.append('comment', comment);
    }

    const response = await apiClient.patch(url, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  async request(config) {
    return await apiClient(config);
  },

  async updateUserLanguage(language) {
    const userId = ensureUserId();
    if (!userId) {
      console.error('No se pudo obtener el userId para actualizar el idioma');
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    console.log(`Actualizando idioma a "${language}" para usuario ${userId}`);
    
    const requestData = { language };
    console.log('Datos del request:', requestData);

    try {
      const response = await apiClient.patch(
        `/users/${userId}`,
        requestData,
        {
          headers: {
            'Content-Type': 'application/json'
          }
        }
      );
      console.log('Respuesta del servidor:', response.data);
      return response.data;
    } catch (error) {
      console.error('Error en updateUserLanguage:', error);
      console.error('Response error:', error.response?.data);
      console.error('Status:', error.response?.status);
      throw error;
    }
  }
};

export default apiClient;
