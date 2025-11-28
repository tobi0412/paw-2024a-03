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

const ensureUserId = () => {
  const direct = authService.getCurrentUserId();
  if (direct) return direct;
  const token = authService.getAccessToken();
  return token ? authService.getUserIdFromToken(token) : null;
};

// Sistema de caché para datos estáticos con soporte para ETags
const cache = {
  categories: {
    data: null,
    timestamp: null,
    etag: null,
    ttl: 3600000 // 1 hora en milisegundos
  },
  neighborhoods: {
    data: null,
    timestamp: null,
    etag: null,
    ttl: 3600000 // 1 hora en milisegundos
  }
};

// Función auxiliar para verificar si el caché es válido
const isCacheValid = (cacheEntry) => {
  if (!cacheEntry.data || !cacheEntry.timestamp) {
    return false;
  }
  const now = Date.now();
  return (now - cacheEntry.timestamp) < cacheEntry.ttl;
};

// Función auxiliar para obtener datos del caché o hacer la petición con ETags
const getCachedData = async (cacheKey, fetchFunction, forceRefresh = false) => {
  const cacheEntry = cache[cacheKey];
  
  // Si hay un ETag guardado, siempre hacer la petición HTTP para validar con el servidor
  // Esto permite que el navegador use su caché HTTP y veamos respuestas 304 en Network
  const hasEtag = cacheEntry.etag && !forceRefresh;
  const shouldUseMemoryCache = !forceRefresh && isCacheValid(cacheEntry) && !hasEtag;
  
  // Solo usar caché en memoria si no hay ETag (primera vez o después de mucho tiempo)
  if (shouldUseMemoryCache) {
    console.log(`[Cache] Usando datos cacheados en memoria para ${cacheKey} (sin ETag)`);
    return cacheEntry.data;
  }
  
  // Preparar headers con ETag si existe
  const config = {};
  if (hasEtag) {
    config.headers = {
      'If-None-Match': cacheEntry.etag
    };
    console.log(`[Cache] Validando con servidor usando ETag para ${cacheKey}: ${cacheEntry.etag}`);
  }
  
  try {
    console.log(`[Cache] Haciendo petición HTTP para ${cacheKey}${hasEtag ? ' con If-None-Match' : ''}`);
    const response = await fetchFunction(config);
    
    // Si el servidor responde 304 Not Modified, usar datos del caché
    if (response.status === 304) {
      console.log(`[Cache] ✓ Servidor respondió 304 Not Modified para ${cacheKey}, usando caché local`);
      // Actualizar timestamp del caché ya que el servidor confirmó que sigue siendo válido
      cacheEntry.timestamp = Date.now();
      return cacheEntry.data;
    }
    
    // Extraer ETag de la respuesta (axios normaliza los headers a lowercase)
    const etag = response.headers['etag'] || response.headers['ETag'];
    
    // Actualizar caché con nuevos datos y ETag
    cache[cacheKey] = {
      data: response.data,
      timestamp: Date.now(),
      etag: etag,
      ttl: cacheEntry.ttl
    };
    
    if (etag) {
      console.log(`[Cache] Nuevo ETag guardado para ${cacheKey}: ${etag}`);
    }
    
    return response.data;
  } catch (error) {
    // Axios puede lanzar error para 304, pero también puede ser otro error
    if (error.response && error.response.status === 304) {
      console.log(`[Cache] ✓ Servidor respondió 304 Not Modified para ${cacheKey} (en catch), usando caché local`);
      cacheEntry.timestamp = Date.now();
      return cacheEntry.data;
    }
    
    // Si hay error pero tenemos datos en caché válidos, devolverlos como fallback
    if (cacheEntry.data && isCacheValid(cacheEntry)) {
      console.log(`[Cache] Error al obtener datos frescos para ${cacheKey}, usando caché local como fallback`);
      return cacheEntry.data;
    }
    throw error;
  }
};

// Métodos de API específicos
export const apiService = {
  // Métodos para platos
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

  // Métodos para chefs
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
      const resolvedNeighborhoods = filters.neighborhoods
        .map((neighborhoodRef) => getNeighborhoodIdFromEntity(neighborhoodRef))
        .filter((value) => value !== null && value !== undefined);

      resolvedNeighborhoods.forEach((id) => {
        params.append('neighborhoods', id);
      });
      console.log('getFilteredChefs - Agregando barrios:', resolvedNeighborhoods);
    }

    const finalUrl = `/chefs/?${params.toString()}`;
    console.log('getFilteredChefs - URL final construida:', finalUrl);

    const response = await apiClient.get(finalUrl);
    console.log('getFilteredChefs - Respuesta del servidor:', response.data);
    return response;
  },

  async getChefSales(chefRef, status, page = 1, size = 10, noCache = false) {
    const chefId = resolveChefId(chefRef);
    if (!chefId) {
      throw new Error('No se pudo obtener el ID del chef');
    }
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

  async getChefSalesCounts(chefRef) {
    const chefId = resolveChefId(chefRef);
    return await apiClient.get(`/chefs/${chefId}`, {
      headers: {
        'Accept': 'application/vnd.lunchbox.chefs.sales.counts.v1+json'
      }
    });
  },

  // Métodos para barrios (requieren autenticación)
  async getNeighborhoods(forceRefresh = false) {
    if (forceRefresh) {
      // Invalidar caché y obtener datos frescos
      cache.neighborhoods.data = null;
      cache.neighborhoods.timestamp = null;
      cache.neighborhoods.etag = null;
    }
    
    return getCachedData('neighborhoods', async (config = {}) => {
      // Configurar para que axios no trate 304 como error
      const axiosConfig = {
        ...config,
        validateStatus: (status) => {
          // Aceptar 2xx y 304 como respuestas válidas
          return (status >= 200 && status < 300) || status === 304;
        }
      };
      const response = await apiClient.get('/neighborhoods', axiosConfig);
      return response;
    }, forceRefresh);
  },

  // Métodos para categorías
  async getCategories(forceRefresh = false) {
    if (forceRefresh) {
      // Invalidar caché y obtener datos frescos
      cache.categories.data = null;
      cache.categories.timestamp = null;
      cache.categories.etag = null;
    }
    
    return getCachedData('categories', async (config = {}) => {
      // Configurar para que axios no trate 304 como error
      const axiosConfig = {
        ...config,
        validateStatus: (status) => {
          // Aceptar 2xx y 304 como respuestas válidas
          return (status >= 200 && status < 300) || status === 304;
        }
      };
      const response = await apiClient.get('/categories', axiosConfig);
      return response;
    }, forceRefresh);
  },

  // Método para invalidar el caché de categories y neighborhoods
  clearStaticCache() {
    cache.categories.data = null;
    cache.categories.timestamp = null;
    cache.categories.etag = null;
    cache.neighborhoods.data = null;
    cache.neighborhoods.timestamp = null;
    cache.neighborhoods.etag = null;
    console.log('[Cache] Caché de datos estáticos limpiado');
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
    const userId = ensureUserId();
    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }
    const response = await apiClient.get(`/users/${userId}`);
    return response.data;
  },

  // Método para obtener datos completos del chef actual
  async getCurrentChef() {
    const userId = ensureUserId();
    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    const response = await apiClient.get(`/chefs/${userId}`);
    return response.data;
  },

  // Método para editar perfil de usuario
  async editUser(userData) {
    const userId = ensureUserId();
    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }

    const response = await apiClient.put(`/users/${userId}`, userData);
    return response.data;
  },

  // Método para editar perfil de chef
  async editChef(chefData) {
    const userId = ensureUserId();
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
    const neighborhoodId =
      getNeighborhoodIdFromEntity(chefData.neighborhood ?? chefData.neighborhoodId);
    if (!neighborhoodId) {
      throw new Error('Debe seleccionar un barrio válido');
    }
    formData.append('neighborhoodId', neighborhoodId);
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
  async registerChef(userRef, chefData) {
    const userId = resolveUserId(userRef) || ensureUserId();
    if (!userId) {
      throw new Error('Usuario no autenticado o no se pudo obtener el ID del usuario');
    }
    const formData = new FormData();

    // Agregar campos exactamente como los espera el backend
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
  async getUserOrders(userRef, page = 1, size = 10, noCache = false) {
    const userId = resolveUserId(userRef) || ensureUserId();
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

  // Método para subir comprobante de pago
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

  // Método para rechazar el pago (resetea el comprobante)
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

  // Método para calificar una orden (dejar review)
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

  // Método genérico para peticiones personalizadas
  async request(config) {
    return await apiClient(config);
  }
};

export default apiClient;
