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

// En producción usa URL relativa, en desarrollo usa localhost
const apiClient = axios.create({
  baseURL: process.env.NODE_ENV === 'production' ? '/paw-2024a-03/api' : 'http://localhost:8081/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// In-memory cache for chef data to prevent duplicate requests
const chefCache = new Map();
const CHEF_CACHE_TTL = 5 * 60 * 1000; // 5 minutes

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

apiClient.interceptors.response.use(
  (response) => {
    const newAccessToken = response.headers['access-token'];
    const newRefreshToken = response.headers['refresh-token'];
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

      try {
        const refreshSuccess = await authService.refreshTokens();

        if (refreshSuccess) {
          const newToken = authService.getAccessToken();
          if (newToken) {
            originalRequest.headers.Authorization = `Bearer ${newToken}`;
            return apiClient(originalRequest);
          }
        }
      } catch (refreshError) {
        console.error('Error renovando token:', refreshError);
        authService.logout();
        window.location.hash = '#/login';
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

const cache = {
  categories: {
    data: null,
    timestamp: null,
    etag: null,
    ttl: 3600000 // 1 hora en ms
  },
  neighborhoods: {
    data: null,
    timestamp: null,
    etag: null,
    ttl: 3600000 // 1 hora
  },
  currentUser: {
    data: null,
    timestamp: null,
    ttl: 60000 // 1 minuto
  }
};

const isCacheValid = (cacheEntry) => {
  if (!cacheEntry.data || !cacheEntry.timestamp) {
    return false;
  }
  const now = Date.now();
  return (now - cacheEntry.timestamp) < cacheEntry.ttl;
};

const getCachedData = async (cacheKey, fetchFunction, forceRefresh = false) => {
  const cacheEntry = cache[cacheKey];


  const hasEtag = cacheEntry.etag && !forceRefresh;
  const shouldUseMemoryCache = !forceRefresh && isCacheValid(cacheEntry) && !hasEtag;

  if (shouldUseMemoryCache) {
    return cacheEntry.data;
  }

  const config = {};
  if (hasEtag) {
    config.headers = {
      'If-None-Match': cacheEntry.etag
    };
  }

  try {
    const response = await fetchFunction(config);

    if (response.status === 304) {
      cacheEntry.timestamp = Date.now();
      return cacheEntry.data;
    }

    const etag = response.headers['etag'] || response.headers['ETag'];

    cache[cacheKey] = {
      data: response.data,
      timestamp: Date.now(),
      etag: etag,
      ttl: cacheEntry.ttl
    };

    return response.data;
  } catch (error) {
    if (error.response && error.response.status === 304) {
      cacheEntry.timestamp = Date.now();
      return cacheEntry.data;
    }

    if (cacheEntry.data && isCacheValid(cacheEntry)) {
      return cacheEntry.data;
    }
    throw error;
  }
};

export const apiService = {
  async getDishes(page = 1, size = 10) {
    const response = await apiClient.get(`/dishes?page=${page}&size=${size}`);
    return response.data;
  },

  async getDishesByChef(chefRef) {
    const chefId = resolveChefId(chefRef);
    const response = await apiClient.get(`/chefs/${chefId}`, {
      headers: {
        'Accept': 'application/vnd.lunchbox.chefs.dishes.v1+json'
      }
    });
    return response.data;
  },

  async getAvailableDishesByChef(chefRef, page = 1, size = 50) {
    const chefId = resolveChefId(chefRef);
    const normalizedSize = Math.min(Math.max(size, 1), 100);
    const response = await apiClient.get(
      `/dishes?chefId=${chefId}&page=${page}&size=${normalizedSize}`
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

  async updateDishAvailability(dishRef, available) {
    const dishId = resolveDishId(dishRef);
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

  async updateDish(dishRef, formData) {
    const dishId = resolveDishId(dishRef);
    return await apiClient.patch(`/dishes/${dishId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  async getDishById(dishRef) {
    const dishUri = getResourceUri(dishRef);
    if (!dishUri) {
      throw new Error(`No se pudo obtener la URI del plato desde: ${JSON.stringify(dishRef)}`);
    }
    const apiPath = toApiPath(dishUri);
    if (!apiPath) {
      throw new Error(`No se pudo convertir la URI a ruta del API: ${dishUri}`);
    }
    const response = await apiClient.get(apiPath);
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

    // Check cache first
    const cacheKey = `chef-${resolvedChefId}`;
    const cached = chefCache.get(cacheKey);
    if (cached && Date.now() - cached.timestamp < CHEF_CACHE_TTL) {
      return cached.data;
    }

    const response = await apiClient.get(`/chefs/${resolvedChefId}`);

    // Store in cache
    chefCache.set(cacheKey, {
      data: response.data,
      timestamp: Date.now()
    });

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
    const chefId = resolveChefId(chefRef);
    if (!chefId) {
      throw new Error('No se pudo obtener el ID del chef');
    }
    const url = `/orders/${chefId}?status=${status}&page=${page}&size=${size}`;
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

  async getChefSalesCounts(chefRef) {
    const chefId = resolveChefId(chefRef);
    return await apiClient.get(`/orders/${chefId}`, {
      headers: {
        'Accept': 'application/vnd.lunchbox.chefs.sales.counts.v1+json'
      }
    });
  },

  async getNeighborhoods(forceRefresh = false) {
    if (forceRefresh) {
      cache.neighborhoods.data = null;
      cache.neighborhoods.timestamp = null;
      cache.neighborhoods.etag = null;
    }

    return getCachedData('neighborhoods', async (config = {}) => {
      const axiosConfig = {
        ...config,
        validateStatus: (status) => {
          return (status >= 200 && status < 300) || status === 304;
        }
      };
      const response = await apiClient.get('/neighborhoods', axiosConfig);
      return response;
    }, forceRefresh);
  },

  async getCategories(forceRefresh = false) {
    if (forceRefresh) {
      cache.categories.data = null;
      cache.categories.timestamp = null;
      cache.categories.etag = null;
    }

    return getCachedData('categories', async (config = {}) => {
      const axiosConfig = {
        ...config,
        validateStatus: (status) => {
          return (status >= 200 && status < 300) || status === 304;
        }
      };
      const response = await apiClient.get('/categories', axiosConfig);
      return response;
    }, forceRefresh);
  },

  clearStaticCache() {
    cache.categories.data = null;
    cache.categories.timestamp = null;
    cache.categories.etag = null;
    cache.neighborhoods.data = null;
    cache.neighborhoods.timestamp = null;
    cache.neighborhoods.etag = null;
    cache.currentUser.data = null;
    cache.currentUser.timestamp = null;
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

    if (!forceRefresh && cache.currentUser.data && isCacheValid(cache.currentUser)) {
      return cache.currentUser.data;
    }

    const response = await apiClient.get(`/users/${userId}`);

    cache.currentUser = {
      data: response.data,
      timestamp: Date.now(),
      ttl: 60000 // 1 minuto
    };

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

  async getUserOrders(userRef, page = 1, size = 10, status = 0, noCache = false) {
    const userId = resolveUserId(userRef) || ensureUserId();
    const params = new URLSearchParams();
    params.append('page', page);
    params.append('size', size);
    if (status !== 0) {
      params.append('status', status);
    }

    const url = `/orders/${userId}?${params.toString()}`;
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

  async updateOrderStatus(orderRef, status) {
    const orderId = extractIdFromUri(orderRef, 'orders');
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

  async uploadPaymentReceipt(orderRef, imageFile) {
    const orderId = extractIdFromUri(orderRef, 'orders');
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

  async rejectPayment(orderRef) {
    const orderId = extractIdFromUri(orderRef, 'orders');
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

  async rateOrder(orderRef, rating, comment) {
    const orderId = extractIdFromUri(orderRef, 'orders');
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

  async request(config) {
    return await apiClient(config);
  }
};

export default apiClient;
