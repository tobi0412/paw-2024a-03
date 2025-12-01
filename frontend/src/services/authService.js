import { getUserIdFromUri } from '../utils/resourceHelpers';
import i18n from '../i18n/config';

class AuthService {
  constructor() {
    // Usar URL relativa en producción, localhost en desarrollo
    this.baseURL = process.env.NODE_ENV === 'production' ? '/paw-2024a-03/api' : 'http://localhost:8081/api';
    this.accessToken = null;
    this.refreshToken = null;
    this.user = null;
    this.loadFromStorage();
  }

  // Cargar datos desde localStorage
  loadFromStorage() {
    try {
      const storedUser = localStorage.getItem('user');
      const storedAccessToken = localStorage.getItem('accessToken');
      const storedRefreshToken = localStorage.getItem('refreshToken');

      if (storedUser) {
        this.user = JSON.parse(storedUser);
      }
      if (storedAccessToken) {
        this.accessToken = storedAccessToken;
      }
      if (storedRefreshToken) {
        this.refreshToken = storedRefreshToken;
      }
    } catch (error) {
      console.error('Error loading auth data from storage:', error);
      this.clearAuth();
    }
  }

  // Actualizar información del usuario desde el servidor
  async updateUserInfo() {
    if (!this.accessToken || !this.user) {
      return false;
    }

    try {
      const { apiService } = await import('./apiService');
      const userData = await apiService.getCurrentUser();

      const updatedUser = {
        self: userData.self,
        name: userData.firstName,
        email: userData.email,
        isChef: userData.chef || userData.isChef || false
      };

      this.user = updatedUser;
      this.saveToStorage();
      return true;
    } catch (error) {
      console.warn('No se pudo actualizar la información del usuario:', error);
      return false;
    }
  }

  // Guardar datos en localStorage
  saveToStorage() {
    try {
      if (this.user) {
        localStorage.setItem('user', JSON.stringify(this.user));
      }
      if (this.accessToken) {
        localStorage.setItem('accessToken', this.accessToken);
      }
      if (this.refreshToken) {
        localStorage.setItem('refreshToken', this.refreshToken);
      }
    } catch (error) {
      console.error('Error saving auth data to storage:', error);
    }
  }

  // Limpiar datos de autenticación
  clearAuth() {
    this.user = null;
    this.accessToken = null;
    this.refreshToken = null;
    localStorage.removeItem('user');
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
  }

  // Verificar si el usuario está autenticado
  isAuthenticated() {
    return !!(this.user && this.accessToken);
  }

  // Obtener token de acceso
  getAccessToken() {
    return this.accessToken;
  }

  // Obtener token de refresh
  getRefreshToken() {
    return this.refreshToken;
  }

  // Obtener usuario actual
  getCurrentUser() {
    return this.user;
  }

  getCurrentUserUri() {
    return this.user?.self || null;
  }

  getCurrentUserId() {
    return getUserIdFromUri(this.user?.self);
  }

  // Decodificar JWT para obtener el userId
  getUserIdFromToken(token) {
    if (!token) return null;
    try {
      // Verificar que el token tenga el formato correcto (3 partes separadas por puntos)
      const parts = token.split('.');
      if (parts.length !== 3) {
        console.warn('Token no tiene el formato JWT correcto');
        return null;
      }

      const base64Url = parts[1];
      if (!base64Url) {
        return null;
      }

      // Decodificar base64url
      let base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      // Agregar padding si es necesario
      while (base64.length % 4) {
        base64 += '=';
      }

      const jsonPayload = decodeURIComponent(
        atob(base64)
          .split('')
          .map(function (c) {
            return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
          })
          .join('')
      );

      const decoded = JSON.parse(jsonPayload);

      // El backend usa "userId" en los claims del JWT
      return decoded.userId || null;
    } catch (error) {
      console.error('Error decodificando token:', error);
      return null;
    }
  }

  // Establecer datos de autenticación
  setAuthData(user, accessToken, refreshToken) {
    this.user = user;
    this.accessToken = accessToken;
    this.refreshToken = refreshToken;
    this.saveToStorage();
  }

  // Login con credenciales usando Basic Auth
  async login(email, password) {
    try {
      console.log('🔐 Iniciando login para:', email);

      // Limpiar cualquier sesión anterior antes de hacer login
      this.clearAuth();

      // Verificar que el estado esté limpio antes de continuar
      if (this.user || this.accessToken) {
        console.error('⚠️ ADVERTENCIA: Estado no limpio después de clearAuth');
        this.user = null;
        this.accessToken = null;
        this.refreshToken = null;
      }

      // Crear credenciales Basic Auth
      const credentials = btoa(`${email}:${password}`);

      // Hacer cualquier petición autenticada para obtener tokens
      // Agregar timestamp para evitar caché del navegador
      const response = await fetch(`${this.baseURL}/dishes?page=1&size=1&_t=${Date.now()}`, {
        method: 'GET',
        headers: {
          'Authorization': `Basic ${credentials}`,
          'Content-Type': 'application/json',
          'Cache-Control': 'no-cache, no-store, must-revalidate',
          'Pragma': 'no-cache',
          'Expires': '0'
        }
      });

      if (!response.ok) {
        throw new Error('Credenciales inválidas');
      }

      const accessToken = response.headers.get('access-token');
      const refreshToken = response.headers.get('refresh-token');
      const userIdFromHeader = response.headers.get('x-user-id');

      let userId = null;
      if (userIdFromHeader) {
        userId = parseInt(userIdFromHeader, 10);
      } else {
        userId = this.getUserIdFromToken(accessToken);
      }

      if (!userId) {
        throw new Error(i18n.t('errors.authenticationFailed'));
      }

      const userResponse = await fetch(`${this.baseURL}/users/${userId}`, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${accessToken}`,
          'Content-Type': 'application/json',
        }
      });

      if (!userResponse.ok) {
        throw new Error(i18n.t('errors.userInfoFailed'));
      }

      const userData = await userResponse.json();
      const user = {
        self: userData.self,
        name: userData.firstName,
        email: userData.email,
        isChef: userData.chef || userData.isChef || false
      };

      this.setAuthData(user, accessToken, refreshToken);
      return { success: true, user };
    } catch (error) {
      console.error('Login error:', error);
      return { success: false, error: error.message };
    }
  }

  // Registro de usuario
  async signup(userData) {
    try {
      // El backend espera multipart/form-data
      const formData = new FormData();
      formData.append('firstName', userData.firstName);
      formData.append('lastName', userData.lastName);
      formData.append('email', userData.email);
      formData.append('phone', userData.phone);
      formData.append('password', userData.password);
      formData.append('repeatPassword', userData.repeatPassword);

      const response = await fetch(`${this.baseURL}/users/`, {
        method: 'POST',
        body: formData
      });

      if (!response.ok) {
        if (response.status === 409) {
          throw new Error('Este email ya está registrado');
        }
        throw new Error('Error al crear la cuenta');
      }

      const newUserData = await response.json();
      return { success: true, user: newUserData };
    } catch (error) {
      console.error('Signup error:', error);
      return { success: false, error: error.message };
    }
  }

  // Renovar tokens usando refresh token
  async refreshTokens() {
    if (!this.refreshToken) {
      throw new Error('No hay refresh token disponible');
    }

    try {
      // Usar cualquier endpoint autenticado para renovar tokens
      const response = await fetch(`${this.baseURL}/dishes?page=1&size=1`, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${this.refreshToken}`,
          'Content-Type': 'application/json',
          'Cache-Control': 'no-cache, no-store, must-revalidate',
          'Pragma': 'no-cache',
          'Expires': '0'
        }
      });

      if (!response.ok) {
        throw new Error('No se pudo renovar el token');
      }

      const newAccessToken = response.headers.get('access-token');
      const newRefreshToken = response.headers.get('refresh-token');

      if (newAccessToken) {
        this.accessToken = newAccessToken;
      }
      if (newRefreshToken) {
        this.refreshToken = newRefreshToken;
      }

      // Actualizar información del usuario si tenemos un nuevo access token
      if (newAccessToken && this.user?.self) {
        try {
          const userResponse = await fetch(this.user.self, {
            method: 'GET',
            headers: {
              'Authorization': `Bearer ${newAccessToken}`,
              'Content-Type': 'application/json',
            }
          });

          if (userResponse.ok) {
            const userData = await userResponse.json();
            this.user = {
              self: userData.self,
              name: userData.firstName,
              email: userData.email,
              isChef: userData.chef || userData.isChef || false
            };
          }
        } catch (userError) {
          console.warn('No se pudo actualizar la información del usuario:', userError);
        }
      }

      this.saveToStorage();
      return true;
    } catch (error) {
      console.error('Token refresh error:', error);
      this.clearAuth();
      return false;
    }
  }

  // Hacer petición autenticada con renovación automática de tokens
  async authenticatedRequest(url, options = {}) {
    const defaultOptions = {
      headers: {
        'Content-Type': 'application/json',
        ...options.headers
      }
    };

    // Agregar token de acceso si está disponible
    if (this.accessToken) {
      defaultOptions.headers['Authorization'] = `Bearer ${this.accessToken}`;
    }

    try {
      const response = await fetch(url, { ...options, ...defaultOptions });

      // Si recibimos 401, intentar renovar el token
      if (response.status === 401 && this.refreshToken) {
        const refreshSuccess = await this.refreshTokens();

        if (refreshSuccess && this.accessToken) {
          // Reintentar la petición con el nuevo token
          defaultOptions.headers['Authorization'] = `Bearer ${this.accessToken}`;
          return await fetch(url, { ...options, ...defaultOptions });
        } else {
          // Si no se pudo renovar, redirigir al login
          this.clearAuth();
          window.location.hash = '#/login';
          throw new Error('Sesión expirada');
        }
      }

      return response;
    } catch (error) {
      console.error('Authenticated request error:', error);
      throw error;
    }
  }

  // Logout
  logout() {
    this.clearAuth();
    // En producción: redirigir a /paw-2024a-03/#/
    // En desarrollo: redirigir a /#/
    const basePath = process.env.NODE_ENV === 'production' ? '/paw-2024a-03' : '';
    window.location.replace(window.location.origin + basePath + '/#/');
  }
}

// Crear instancia singleton
const authService = new AuthService();
export default authService;
