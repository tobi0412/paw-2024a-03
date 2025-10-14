class AuthService {
  constructor() {
    this.baseURL = 'http://localhost:8081/api';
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
        id: userData.id,
        name: userData.firstName,
        email: userData.email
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
      // Crear credenciales Basic Auth
      const credentials = btoa(`${email}:${password}`);
      
      // Hacer cualquier petición autenticada para obtener tokens
      const response = await fetch(`${this.baseURL}/dishes?page=1&size=1`, {
        method: 'GET',
        headers: {
          'Authorization': `Basic ${credentials}`,
          'Content-Type': 'application/json',
        }
      });

      if (!response.ok) {
        throw new Error('Credenciales inválidas');
      }

      const accessToken = response.headers.get('access-token');
      const refreshToken = response.headers.get('refresh-token');
      
      // Obtener información del usuario usando el endpoint /api/user
      // Temporalmente establecer el token para la petición
      const originalToken = this.accessToken;
      this.accessToken = accessToken;
      
      try {
        const { apiService } = await import('./apiService');
        const userData = await apiService.getCurrentUser();
        
        // Construir el objeto usuario con el formato correcto
        const user = {
          id: userData.id,
          name: userData.firstName,
          email: userData.email
        };

        this.setAuthData(user, accessToken, refreshToken);
        return { success: true, user: user };
      } catch (userError) {
        // Restaurar token original
        this.accessToken = originalToken;
        throw new Error('Error al obtener información del usuario');
      }
    } catch (error) {
      console.error('Login error:', error);
      return { success: false, error: error.message };
    }
  }

  // Registro de usuario
  async signup(userData) {
    try {
      const response = await fetch(`${this.baseURL}/user`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          firstName: userData.firstName,
          lastName: userData.lastName,
          email: userData.email,
          phone: userData.phone,
          password: userData.password,
          repeatPassword: userData.repeatPassword
        })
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
      if (newAccessToken && this.user) {
        try {
          const userResponse = await fetch(`${this.baseURL}/user`, {
            method: 'GET',
            headers: {
              'Authorization': `Bearer ${newAccessToken}`,
              'Content-Type': 'application/json',
            }
          });

          if (userResponse.ok) {
            const userData = await userResponse.json();
            const updatedUser = {
              id: userData.id,
              name: userData.firstName,
              email: userData.email
            };
            this.user = updatedUser;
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
    window.location.hash = '#/';
  }
}

// Crear instancia singleton
const authService = new AuthService();
export default authService;
