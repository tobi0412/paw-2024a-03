import React, { useState, useEffect, useRef } from 'react'; // 👈 agregado useRef
import './styles/base.css';
import './styles/navbar.css';
import './styles/components.css';
import './styles/pages.css';
import './styles/responsive.css';
import './styles/reviews.css';
import './styles/rating.css';
import './components/Navigation/Navigation.css';
import Navigation from './components/Navigation/Navigation';
import UserDropdown from './components/Navigation/UserDropdown';
import CookButton from './components/Navigation/CookButton';
import ChefPanelButton from './components/Navigation/ChefPanelButton';
import DishList from './components/Product/DishList';
import DishFilters from './components/Product/DishFilters';
import ChefList from './components/Chef/ChefList';
import ChefFilters from './components/Chef/ChefFilters';
import ChefDetail from './components/Chef/ChefDetail';
import BecomeChef from './components/Chef/BecomeChef';
import Reviews from './components/Chef/Reviews';
import ProductDetailCard from './components/Product/Dish';
import Pagination from './components/UI/Pagination';
import Login from './components/Auth/Login';
import Signup from './components/Auth/Signup';
import ForgotPassword from './components/Auth/ForgotPassword';
import ResetPassword from './components/Auth/ResetPassword';
import MyProfile from './components/Profile/MyProfile';
import ChefPanel from './components/Chef/ChefPanel';
import CheckoutModal from './components/Checkout/CheckoutModal';
import UserOrders from './components/Orders/UserOrders';
import OrdersNotification from './components/Orders/OrdersNotification';
import Settings from './components/Settings/Settings';
import Toast from './components/UI/Toast';
import authService from './services/authService';
import { apiService } from './services/apiService';
import { useTranslation } from 'react-i18next';
import {
  getOrderNumber,
  getResourceUri,
  ensureChefUri,
  ensureDishUri,
  ensureUserUri,
  resolveDishId,
  getNeighborhoodIdFromEntity
} from './utils/resourceHelpers';

const App = () => {
  const { t } = useTranslation();
  // Inicializar con la última vista visitada o 'dishes' por defecto
  const [currentView, setCurrentView] = useState(() => {
    return localStorage.getItem('lastMainView') || 'dishes';
  });
  const [selectedChef, setSelectedChef] = useState(null);
  const [selectedDish, setSelectedDish] = useState(null);
  const [chefMenu, setChefMenu] = useState({ entrada: [], principal: [], postre: [] });
  const [cart, setCart] = useState([]);
  const [cartOpenTrigger, setCartOpenTrigger] = useState(0);
  const [shouldCloseCart, setShouldCloseCart] = useState(false);
  const [dishes, setDishes] = useState([]);
  const [chefs, setChefs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [totalCount, setTotalCount] = useState(0);
  const [pageSize, setPageSize] = useState(12);
  const [links, setLinks] = useState({});
  const [user, setUser] = useState(null);
  const [showCheckoutModal, setShowCheckoutModal] = useState(false);
  const [filters, setFilters] = useState({
    searchText: '',
    categories: [],
    neighborhoods: [],
    minPrice: 0,
    maxPrice: 0,
    orderBy: 0
  });

  const [chefFilters, setChefFilters] = useState({
    searchText: '',
    neighborhoods: []
  });
  const [toast, setToast] = useState(null);
  const [checkoutChefRef, setCheckoutChefRef] = useState(null);
  const [notFound, setNotFound] = useState(false);
  const [notFoundResource, setNotFoundResource] = useState(null);

  const encodeHashSegment = (value) => encodeURIComponent(value);
  const decodeHashSegment = (segment) => {
    if (!segment) return null;
    try {
      return decodeURIComponent(segment);
    } catch {
      return segment;
    }
  };

  const getChefRef = (chefRef) => ensureChefUri(chefRef);
  const getDishRef = (dishRef) => ensureDishUri(dishRef);
  const getUserRef = (userRef) => ensureUserUri(userRef);

  const getChefRefFromDish = (dish) => {
    if (!dish) return null;
    if (dish.chef) {
      return getChefRef(dish.chef);
    }
    if (dish.chefUri) {
      return getChefRef(dish.chefUri);
    }
    return null;
  };

  const getDishComparisonRef = (dish) => getDishRef(dish) || resolveDishId(dish);

  const navigateToChef = (chefRef) => {
    const uri = getChefRef(chefRef);
    if (!uri) return;
    window.location.hash = `#/chef/${encodeHashSegment(uri)}`;
  };

  const navigateToDish = (dishRef) => {
    const uri = getDishRef(dishRef);
    if (!uri) return;
    window.location.hash = `#/dish/${encodeHashSegment(uri)}`;
  };

  //Guarda la última combinación de request para evitar duplicados
  const lastRequestKeyRef = useRef(null);

  const fetchDishes = async (page = 1, appliedFilters = filters) => {
    try {
      setLoading(true);

      console.log('fetchDishes - Página:', page, 'Filtros aplicados:', appliedFilters);

      // Construir URL con parámetros de filtrado
      let url = `/dishes?page=${page}&size=${pageSize}`;

      // Agregar filtro de búsqueda por texto
      if (appliedFilters.searchText && appliedFilters.searchText.trim()) {
        url += `&search=${encodeURIComponent(appliedFilters.searchText.trim())}`;
      }

      // Agregar filtros de categorías
      if (appliedFilters.categories && appliedFilters.categories.length > 0) {
        appliedFilters.categories.forEach(catId => {
          url += `&category=${catId}`;
        });
      }

      // Agregar filtros de barrios
      if (appliedFilters.neighborhoods && appliedFilters.neighborhoods.length > 0) {
        appliedFilters.neighborhoods.forEach(neighId => {
          url += `&neighborhood=${neighId}`;
        });
      }

      // Agregar filtros de precio
      if (appliedFilters.minPrice && appliedFilters.minPrice > 0) {
        url += `&minPrice=${appliedFilters.minPrice}`;
      }
      if (appliedFilters.maxPrice && appliedFilters.maxPrice > 0) {
        url += `&maxPrice=${appliedFilters.maxPrice}`;
      }

      // Agregar ordenamiento
      if (appliedFilters.orderBy && appliedFilters.orderBy !== 0) {
        url += `&orderBy=${appliedFilters.orderBy}`;
      }

      console.log('fetchDishes - URL construida:', url);

      const response = await apiService.request({
        method: 'GET',
        url: url
      });

      // El backend ya filtra los platos sin stock, no necesitamos filtrar aquí
      let dishesData = Array.isArray(response.data) ? response.data : [];

      // Aplicar filtro de búsqueda por texto (nombre) en el frontend como respaldo
      // (en caso de que el backend no lo soporte aún)
      if (appliedFilters.searchText && appliedFilters.searchText.trim()) {
        const searchLower = appliedFilters.searchText.toLowerCase().trim();
        dishesData = dishesData.filter(dish =>
          dish.name && dish.name.toLowerCase().includes(searchLower)
        );
      }

      setDishes(dishesData);
      setError(null);

      // Parse Link header for navigation
      const linkHeader = response.headers['link'];
      const parsedLinks = {};
      if (linkHeader) {
        const linkRegex = /<([^>]+)>;\s*rel="([^"]+)"/g;
        let match;
        while ((match = linkRegex.exec(linkHeader)) !== null) {
          parsedLinks[match[2]] = match[1];
        }
      }
      setLinks(parsedLinks);

      // Extract pagination info from Link header
      let calculatedTotalPages = 1;
      let calculatedTotalCount = 0;

      if (parsedLinks.last) {
        const lastUrl = new URL(parsedLinks.last);
        const lastPage = parseInt(lastUrl.searchParams.get('page') || '1');
        calculatedTotalPages = lastPage;
      }

      // Calculate total count based on current page data and total pages
      if (response.data && response.data.length > 0) {
        // If we have data and we're on the last page, calculate total count
        if (page === calculatedTotalPages) {
          calculatedTotalCount = (calculatedTotalPages - 1) * pageSize + response.data.length;
        } else {
          // Estimate total count (this is approximate)
          calculatedTotalCount = calculatedTotalPages * pageSize;
        }
      }

      setTotalCount(calculatedTotalCount);
      setTotalPages(calculatedTotalPages);
      setCurrentPage(page);

    } catch (err) {
      setError(t('errors.loadDishes', { message: err.message }));
      console.error('Error fetching dishes:', err);
    } finally {
      setLoading(false);
    }
  };

  const fetchChefs = async (page = 1, appliedFilters = chefFilters) => {
    try {
      setLoading(true);
      console.log('fetchChefs - Página:', page, 'Filtros aplicados:', appliedFilters);
      const response = await apiService.getFilteredChefs(page, pageSize, appliedFilters);
      console.log('fetchChefs - Respuesta recibida:', response.data);

      let chefsData = response.data || [];

      // Si hay chefs sin neighborhoodName, cargar los nombres de los barrios
      const chefsNeedingNeighborhood = chefsData.filter(chef => chef.neighborhood && !chef.neighborhoodName);
      if (chefsNeedingNeighborhood.length > 0) {
        try {
          const neighborhoods = await apiService.getNeighborhoods();
          if (Array.isArray(neighborhoods)) {
            chefsData = chefsData.map(chef => {
              if (chef.neighborhood && !chef.neighborhoodName) {
                const neighborhoodId = getNeighborhoodIdFromEntity(chef.neighborhood);
                if (neighborhoodId !== null && neighborhoodId !== undefined) {
                  const neighborhood = neighborhoods.find(n => {
                    const nId = getNeighborhoodIdFromEntity(n);
                    return nId !== null && nId !== undefined && String(nId) === String(neighborhoodId);
                  });
                  if (neighborhood && neighborhood.name) {
                    return { ...chef, neighborhoodName: neighborhood.name };
                  }
                }
              }
              return chef;
            });
          }
        } catch (neighborhoodError) {
          console.warn('Error loading neighborhood names for chefs:', neighborhoodError);
        }
      }

      setChefs(chefsData);
      setError(null);

      // Parse Link header for navigation
      const linkHeader = response.headers['link'];
      const parsedLinks = {};
      if (linkHeader) {
        const linkRegex = /<([^>]+)>;\s*rel="([^"]+)"/g;
        let match;
        while ((match = linkRegex.exec(linkHeader)) !== null) {
          parsedLinks[match[2]] = match[1];
        }
      }
      setLinks(parsedLinks);

      // Extract pagination info from Link header
      let calculatedTotalPages = 1;
      let calculatedTotalCount = 0;

      if (parsedLinks.last) {
        const lastUrl = new URL(parsedLinks.last);
        const lastPage = parseInt(lastUrl.searchParams.get('page') || '1');
        calculatedTotalPages = lastPage;
      }

      // Calculate total count based on current page data and total pages
      if (response.data && response.data.length > 0) {
        // If we have data and we're on the last page, calculate total count
        if (page === calculatedTotalPages) {
          calculatedTotalCount = (calculatedTotalPages - 1) * pageSize + response.data.length;
        } else {
          // Estimate total count (this is approximate)
          calculatedTotalCount = calculatedTotalPages * pageSize;
        }
      }

      setTotalCount(calculatedTotalCount);
      setTotalPages(calculatedTotalPages);
      setCurrentPage(page);

    } catch (err) {
      setError(t('errors.loadChefs', { message: err.message }));
      console.error('Error fetching chefs:', err);
    } finally {
      setLoading(false);
    }
  };

  const fetchChefDetail = async (chefRef) => {
    try {
      setLoading(true);
      setNotFound(false);
      setNotFoundResource(null);
      const chefResource = getChefRef(chefRef);
      if (!chefResource) {
        throw new Error('Chef reference is missing');
      }
      // Obtener información del chef
      const chefData = await apiService.getChefById(chefResource);

      // Si el chef tiene neighborhood URI pero no neighborhoodName, obtener el nombre
      if (chefData.neighborhood && !chefData.neighborhoodName) {
        try {
          const neighborhoods = await apiService.getNeighborhoods();
          // getNeighborhoods devuelve directamente el array de neighborhoods
          if (Array.isArray(neighborhoods)) {
            const neighborhoodId = getNeighborhoodIdFromEntity(chefData.neighborhood);
            if (neighborhoodId !== null && neighborhoodId !== undefined) {
              const neighborhood = neighborhoods.find(n => {
                const nId = getNeighborhoodIdFromEntity(n);
                return nId !== null && nId !== undefined && String(nId) === String(neighborhoodId);
              });
              if (neighborhood && neighborhood.name) {
                chefData.neighborhoodName = neighborhood.name;
              }
            }
          }
        } catch (neighborhoodError) {
          console.warn('Error loading neighborhood name:', neighborhoodError);
        }
      }

      setSelectedChef(chefData);

      // Obtener platos disponibles del chef (solo los publicados y con stock)
      const dishes = await apiService.getAvailableDishesByChef(chefResource, 1, 200);

      const availableDishes = Array.isArray(dishes) ? dishes : [];

      // Organizar platos por steps (las columnas principales)
      const menu = {
        entrada: availableDishes.filter(dish => dish.step === 'Entrada'),
        principal: availableDishes.filter(dish => dish.step === 'Plato principal'),
        postre: availableDishes.filter(dish => dish.step === 'Postre')
      };

      setChefMenu(menu);
      setError(null);
    } catch (err) {
      // Verificar si es un error 404 (recurso no encontrado)
      if (err?.response?.status === 404) {
        setNotFound(true);
        setNotFoundResource('chef');
        setSelectedChef(null);
        setChefMenu({ entrada: [], principal: [], postre: [] });
        setCurrentView('not-found');
        setError(null);
      } else {
        setError(t('errors.loadChefInfo', { message: err.message }));
      }
      console.error('Error fetching chef detail:', err);
    } finally {
      setLoading(false);
    }
  };

  const fetchDishDetail = async (dishRef) => {
    try {
      setLoading(true);
      setNotFound(false);
      setNotFoundResource(null);
      const dishResource = getDishRef(dishRef);
      if (!dishResource) {
        throw new Error('Dish reference is missing');
      }
      const dishData = await apiService.getDishById(dishResource);
      console.log('Plato obtenido del backend:', dishData);
      console.log('dishData.chef:', dishData.chef);
      console.log('Tipo de dishData.chef:', typeof dishData.chef);

      // Buscar el plato en el menú actualizado para usar el stock correcto
      const dishKey = getDishComparisonRef(dishData);
      const allMenuDishes = [...(chefMenu.entrada || []), ...(chefMenu.principal || []), ...(chefMenu.postre || [])];
      const menuDish = allMenuDishes.find(d => getDishComparisonRef(d) === dishKey);

      // Si el plato está en el menú, usar el stock actualizado del menú
      if (menuDish && menuDish.stock !== undefined) {
        dishData.stock = menuDish.stock;
        console.log('Stock actualizado desde el menú:', menuDish.stock);
      }

      const chefRef = getChefRef(dishData.chef);
      if (chefRef) {
        try {
          const chefData = await apiService.getChefById(chefRef);
          dishData.chef =
            typeof dishData.chef === 'object'
              ? {
                ...dishData.chef,
                ...chefData
              }
              : chefData;
        } catch (chefErr) {
          console.error('Error fetching chef details:', chefErr);
        }
      }

      console.log('Plato final antes de setSelectedDish:', dishData);
      setSelectedDish(dishData);
      setError(null);
    } catch (err) {
      // Verificar si es un error 404 (recurso no encontrado)
      if (err?.response?.status === 404) {
        setNotFound(true);
        setNotFoundResource('dish');
        setSelectedDish(null);
        setCurrentView('not-found');
        setError(null);
      } else {
        setError(t('errors.loadDishInfo', { message: err.message }));
      }
      console.error('Error fetching dish detail:', err);
    } finally {
      setLoading(false);
    }
  };

  // Función para manejar el routing basado en hash
  const handleHashChange = () => {
    const hash = window.location.hash || '#/';
    if (hash.startsWith('#/chef/')) {
      const [, , ...parts] = hash.split('/');
      const chefSegment = parts[0] || '';
      const extraSegment = parts[1] || null;
      const chefRef = decodeHashSegment(chefSegment);
      if (!chefRef) {
        setCurrentView('chefs');
        return;
      }
      if (extraSegment === 'reviews') {
        setCurrentView('reviews');
      } else {
        setCurrentView('chef-detail');
      }
      const currentChefUri = getChefRef(selectedChef);
      if (!currentChefUri || chefRef !== currentChefUri) {
        fetchChefDetail(chefRef);
      }
    } else if (hash.startsWith('#/dish/')) {
      const dishSegment = hash.replace('#/dish/', '').split('/')[0];
      const dishRef = decodeHashSegment(dishSegment);
      setCurrentView('dish-detail');
      fetchDishDetail(dishRef);
    } else if (hash === '#/chefs') {
      setCurrentView('chefs');
      setCurrentPage(1);
      // Guardar última vista visitada
      localStorage.setItem('lastMainView', 'chefs');
    } else if (hash === '#/dishes' || hash === '#/' || hash === '') {
      setCurrentView('dishes');
      setCurrentPage(1);
      // Guardar última vista visitada
      localStorage.setItem('lastMainView', 'dishes');
    } else if (hash === '#/login') {
      setCurrentView('login');
    } else if (hash === '#/signup') {
      setCurrentView('signup');
    } else if (hash === '#/forgot-password') {
      setCurrentView('forgot-password');
    } else if (hash.startsWith('#/reset-password')) {
      setCurrentView('reset-password');
    } else if (hash === '#/become-chef') {
      // Solo usuarios autenticados pueden acceder a become-chef
      console.log('Intentando acceder a become-chef, usuario:', user);
      // Verificar también desde el servicio de autenticación
      const currentUser = authService.getCurrentUser();
      console.log('Usuario desde authService:', currentUser);

      if (user || currentUser) {
        console.log('Usuario autenticado, navegando a become-chef');
        setCurrentView('become-chef');
      } else {
        console.log('Usuario no autenticado, redirigiendo a login');
        // Redirigir a login si no está autenticado
        window.location.hash = '#/login';
      }
    } else if (hash === '#/profile') {
      // Solo usuarios autenticados pueden acceder al perfil
      const currentUser = authService.getCurrentUser();

      if (user || currentUser) {
        setCurrentView('profile');
      } else {
        // Redirigir a login si no está autenticado
        window.location.hash = '#/login';
      }
    } else if (hash === '#/chef-panel') {
      // Solo chefs pueden acceder al panel de chef
      const currentUser = authService.getCurrentUser();

      if ((user && (user.chef || user.isChef)) || (currentUser && (currentUser.chef || currentUser.isChef))) {
        setCurrentView('chef-panel');
      } else {
        // Redirigir a inicio si no es chef
        window.location.hash = '#/';
      }
    } else if (hash === '#/orders') {
      // Solo usuarios autenticados pueden acceder a sus pedidos
      const currentUser = authService.getCurrentUser();

      if (user || currentUser) {
        setCurrentView('orders');
      } else {
        // Redirigir a login si no está autenticado
        window.location.hash = '#/login';
      }
    } else if (hash === '#/settings') {
      // Solo usuarios autenticados pueden acceder a configuración
      const currentUser = authService.getCurrentUser();

      if (user || currentUser) {
        setCurrentView('settings');
      } else {
        // Redirigir a login si no está autenticado
        window.location.hash = '#/login';
      }
    }
  };

  useEffect(() => {
    // Cargar usuario desde el servicio de autenticación
    const loadUser = async () => {
      const currentUser = authService.getCurrentUser();

      if (currentUser && authService.isAuthenticated()) {
        // Siempre recargar desde el backend para tener datos actualizados
        try {
          const fullUser = await apiService.getCurrentUser();
          setUser(fullUser);
          // Actualizar en authService
          authService.setAuthData(
            fullUser,
            authService.getAccessToken(),
            authService.getRefreshToken()
          );
        } catch (err) {
          console.error('Error al cargar usuario completo:', err);
          // Si falla, limpiar la sesión
          authService.clearAuth();
          setUser(null);
        }
      } else {
        // Si no hay usuario o no está autenticado, asegurar que el estado esté limpio
        setUser(null);
      }
    };

    loadUser();
    handleHashChange();
    window.addEventListener('hashchange', handleHashChange);
    return () => window.removeEventListener('hashchange', handleHashChange);
  }, []);

  // 👇 useEffect corregido para no repetir el mismo GET
  useEffect(() => {
    let requestKey = null;

    if (currentView === 'dishes') {
      requestKey = `dishes|page=${currentPage}|filters=${JSON.stringify(filters)}`;
    } else if (currentView === 'chefs') {
      requestKey = `chefs|page=${currentPage}|filters=${JSON.stringify(chefFilters)}`;
    }

    if (!requestKey) return;

    if (lastRequestKeyRef.current === requestKey) {
      // misma request que la anterior -> no volver a llamar al backend
      return;
    }

    lastRequestKeyRef.current = requestKey;

    if (currentView === 'dishes') {
      fetchDishes(currentPage, filters);
    } else if (currentView === 'chefs') {
      fetchChefs(currentPage, chefFilters);
    }
  }, [currentPage, currentView, filters, chefFilters]);

  // Manejador para cambios en los filtros de platos
  const handleFilterChange = (newFilters) => {
    console.log('handleFilterChange - Nuevos filtros recibidos:', newFilters);
    setFilters(newFilters);
    setCurrentPage(1);
  };

  // Manejador para cambios en los filtros de chefs
  const handleChefFilterChange = (newFilters) => {
    console.log('handleChefFilterChange - Nuevos filtros recibidos:', newFilters);
    setChefFilters(newFilters);
    setCurrentPage(1);
  };

  const goToPage = (page) => {
    if (page >= 1 && page <= totalPages) {
      setCurrentPage(page);
    }
  };

  const goToFirst = () => {
    goToPage(1);
  };

  const goToLast = () => {
    goToPage(totalPages);
  };

  const goToPrev = () => {
    if (currentPage > 1) {
      goToPage(currentPage - 1);
    }
  };

  const goToNext = () => {
    if (currentPage < totalPages) {
      goToPage(currentPage + 1);
    }
  };

  // Función para mostrar notificaciones toast
  const showToast = (message, type = 'info') => {
    setToast({ message, type });
  };

  // Función helper para actualizar el stock en chefMenu y selectedDish
  const updateDishStockInMenu = (dishRef, stockChange) => {
    setChefMenu((prevMenu) => {
      const updateDishInArray = (dishes) => {
        return dishes.map((d) => {
          const dishKey = getDishComparisonRef(d);
          if (dishKey === dishRef) {
            const newStock = Math.max(0, (d.stock || 0) + stockChange);
            return { ...d, stock: newStock };
          }
          return d;
        });
      };

      const updatedMenu = {
        entrada: updateDishInArray(prevMenu.entrada || []),
        principal: updateDishInArray(prevMenu.principal || []),
        postre: updateDishInArray(prevMenu.postre || [])
      };

      // Sincronizar selectedDish si es el mismo plato
      setSelectedDish((prevDish) => {
        if (prevDish && getDishComparisonRef(prevDish) === dishRef) {
          const newStock = Math.max(0, (prevDish.stock || 0) + stockChange);
          return { ...prevDish, stock: newStock };
        }
        return prevDish;
      });

      return updatedMenu;
    });
  };

  // Funciones para manejar el carrito
  const addDishToCart = (dish, quantity) => {
    if (!dish || quantity <= 0) return false;

    const newDishChefRef = getChefRefFromDish(dish);

    // Validar antes de actualizar el estado usando el estado actual del carrito
    if (cart.length > 0) {
      const firstDish = cart[0].dish;
      const firstChefRef = getChefRefFromDish(firstDish);

      if (firstChefRef && newDishChefRef && firstChefRef !== newDishChefRef) {
        showToast(t('cart.differentChef'), 'error');
        return false; // No se puede agregar
      }
    }

    const targetDishRef = getDishComparisonRef(dish);
    let actualQuantity = quantity;
    let isNewItem = true;

    // Si pasó la validación, actualizar el carrito
    setCart((prevCart) => {
      const existingItem = prevCart.find(
        (item) => getDishComparisonRef(item.dish) === targetDishRef
      );
      if (existingItem) {
        isNewItem = false;
        const newQuantity = existingItem.quantity + quantity;
        // Validar que la cantidad total no exceda el stock disponible
        if (newQuantity > dish.stock) {
          showToast(
            t('cart.stockExceeded', {
              dishName: dish.name,
              available: dish.stock,
              requested: newQuantity
            }),
            'error'
          );
          // Limitar la cantidad al stock disponible
          actualQuantity = dish.stock - existingItem.quantity;
          return prevCart.map((item) =>
            getDishComparisonRef(item.dish) === targetDishRef
              ? { ...item, quantity: dish.stock }
              : item
          );
        }
        actualQuantity = quantity;
        return prevCart.map((item) =>
          getDishComparisonRef(item.dish) === targetDishRef
            ? { ...item, quantity: newQuantity }
            : item
        );
      }
      // Validar que la cantidad no exceda el stock disponible
      if (quantity > dish.stock) {
        showToast(
          t('cart.stockExceeded', {
            dishName: dish.name,
            available: dish.stock,
            requested: quantity
          }),
          'error'
        );
        // Agregar solo la cantidad disponible
        actualQuantity = dish.stock;
        return [...prevCart, { dish, quantity: dish.stock }];
      }
      return [...prevCart, { dish, quantity }];
    });

    // Actualizar el stock en el menú solo si se agregó exitosamente
    if (actualQuantity > 0) {
      updateDishStockInMenu(targetDishRef, -actualQuantity);
    }

    return true; // Se agregó exitosamente
  };

  const addToCart = (dish, quantity) => {
    addDishToCart(dish, quantity);
  };

  const removeFromCart = (dishRef) => {
    let removedQuantity = 0;
    setCart((prevCart) => {
      const item = prevCart.find(
        (cartItem) => getDishComparisonRef(cartItem.dish) === dishRef
      );
      if (item) {
        removedQuantity = item.quantity;
      }
      return prevCart.filter((item) => getDishComparisonRef(item.dish) !== dishRef);
    });
    // Restaurar el stock en el menú
    if (removedQuantity > 0) {
      updateDishStockInMenu(dishRef, removedQuantity);
    }
  };

  const updateCartQuantity = (dishRef, quantity) => {
    if (quantity <= 0) {
      removeFromCart(dishRef);
    } else {
      let stockChange = 0;
      setCart((prevCart) => {
        const item = prevCart.find(
          (cartItem) => getDishComparisonRef(cartItem.dish) === dishRef
        );
        if (item) {
          const oldQuantity = item.quantity;
          // Validar que la cantidad no exceda el stock disponible
          // Usar el stock del menú actualizado, no el del item del carrito
          const currentDishInMenu = [...(chefMenu.entrada || []), ...(chefMenu.principal || []), ...(chefMenu.postre || [])]
            .find(d => getDishComparisonRef(d) === dishRef);
          const availableStock = currentDishInMenu ? currentDishInMenu.stock : item.dish.stock;

          if (quantity > availableStock) {
            showToast(t('cart.stockExceeded', {
              dishName: item.dish.name,
              available: availableStock,
              requested: quantity
            }), 'error');
            // Limitar la cantidad al stock disponible
            stockChange = availableStock - oldQuantity;
            return prevCart.map((cartItem) =>
              getDishComparisonRef(cartItem.dish) === dishRef
                ? { ...cartItem, quantity: availableStock }
                : cartItem
            );
          }
          stockChange = quantity - oldQuantity;
          return prevCart.map((cartItem) =>
            getDishComparisonRef(cartItem.dish) === dishRef
              ? { ...cartItem, quantity }
              : cartItem
          );
        }
        return prevCart;
      });
      // Actualizar el stock en el menú
      if (stockChange !== 0) {
        updateDishStockInMenu(dishRef, -stockChange);
      }
    }
  };

  const handleAddToCartAndGoToChef = (dish, quantity) => {
    if (!dish) return;
    const wasAdded = addDishToCart(dish, quantity);
    // Solo navegar al chef si el plato se agregó exitosamente
    if (wasAdded) {
      setCartOpenTrigger((prev) => prev + 1);
      const chefRef = getChefRefFromDish(dish);
      if (chefRef) {
        navigateToChef(chefRef);
      }
    }
  };

  const getCartTotal = () => {
    return cart.reduce((total, item) => total + (item.dish.price * item.quantity), 0);
  };

  // Funciones de manejo de eventos
  const handleChefClick = (chefRef) => {
    navigateToChef(chefRef);
  };

  const handleDishClick = (dishRef) => {
    navigateToDish(dishRef);
  };

  const handleOrder = () => {
    // Validar que el usuario esté autenticado
    if (!user) {
      alert(t('alerts.loginRequired'));
      window.location.hash = '#/login';
      return;
    }

    // Validar que el carrito no esté vacío
    if (!cart || cart.length === 0) {
      alert(t('alerts.cartEmpty'));
      return;
    }

    // Obtener el chef del primer plato y validar que todos los platos sean del mismo chef
    const firstDish = cart[0].dish;
    const chefRef = getChefRefFromDish(firstDish);

    if (!chefRef) {
      alert(t('errors.identifyChef'));
      return;
    }

    // Validar que todos los platos sean del mismo chef
    const allSameChef = cart.every(item => {
      const itemChefRef = getChefRefFromDish(item.dish);
      return itemChefRef === chefRef;
    });

    if (!allSameChef) {
      alert(t('alerts.allSameChef'));
      return;
    }

    // Cerrar el carrito y abrir el modal de checkout
    setShouldCloseCart(true);
    setCheckoutChefRef(chefRef);
    setShowCheckoutModal(true);
    // Resetear el flag después de un breve delay para que el efecto se ejecute
    setTimeout(() => setShouldCloseCart(false), 100);
  };

  const handleConfirmOrder = async (paymentMethod) => {
    if (!cart || cart.length === 0) {
      alert(t('alerts.cartEmpty'));
      setShowCheckoutModal(false);
      return;
    }

    const firstDish = cart[0].dish;
    const chefRef =
      checkoutChefRef || getChefRefFromDish(firstDish);

    if (!chefRef) {
      alert(t('errors.identifyChef'));
      setShowCheckoutModal(false);
      setCheckoutChefRef(null);
      return;
    }

    // Validar stock justo antes de crear el pedido (última verificación)
    try {
      for (const item of cart) {
        // Obtener información actualizada del plato desde el backend
        const dishRef = getDishComparisonRef(item.dish);
        const currentDish = await apiService.getDishById(dishRef);

        if (!currentDish) {
          showToast(t('errors.loadDishInfo', { message: 'Dish not found' }), 'error');
          setShowCheckoutModal(false);
          setCheckoutChefRef(null);
          return;
        }

        // Verificar que el stock sigue siendo suficiente
        if (currentDish.stock < item.quantity) {
          showToast(
            t('cart.stockExceeded', {
              dishName: currentDish.name,
              available: currentDish.stock,
              requested: item.quantity
            }),
            'error'
          );
          // Actualizar el carrito con el stock disponible o remover el item
          if (currentDish.stock > 0) {
            setCart((prevCart) =>
              prevCart.map((cartItem) =>
                getDishComparisonRef(cartItem.dish) === dishRef
                  ? { ...cartItem, quantity: currentDish.stock }
                  : cartItem
              )
            );
          } else {
            setCart((prevCart) =>
              prevCart.filter((cartItem) => getDishComparisonRef(cartItem.dish) !== dishRef)
            );
            showToast(t('cart.itemRemoved', { dishName: currentDish.name }), 'warning');
          }
          setShowCheckoutModal(false);
          setCheckoutChefRef(null);
          return;
        }
      }
    } catch (validationError) {
      console.error('Error validating stock before order creation:', validationError);
      showToast(t('errors.createOrder'), 'error');
      setShowCheckoutModal(false);
      setCheckoutChefRef(null);
      return;
    }

    // Extraer dishIds y quantities
    const dishRefs = cart.map((item) => getDishComparisonRef(item.dish));
    const quantities = cart.map(item => item.quantity);

    try {
      // Crear la orden con el método de pago
      const order = await apiService.createOrder(chefRef, dishRefs, quantities, paymentMethod);

      // Mostrar mensaje de éxito
      const orderNumber = getOrderNumber(order) || 'N/A';
      showToast(t('alerts.orderSuccess', { orderId: orderNumber }), 'success');

      // Cerrar el modal
      setShowCheckoutModal(false);
      setCheckoutChefRef(null);

      // Limpiar el carrito
      setCart([]);

      // Opcional: redirigir a la página de pedidos o a la página principal
      // window.location.hash = '#/orders';
    } catch (error) {
      console.error('Error al crear el pedido:', error);
      let errorMessage = error?.response?.data?.error ||
        error?.response?.data?.message ||
        error?.message ||
        t('errors.createOrder');

      // Si el mensaje ya viene formateado del backend (más humano), usarlo directamente
      // Si no, intentar formatearlo de manera más amigable
      if (errorMessage && !errorMessage.includes('Error:')) {
        // El backend ya envía mensajes amigables, usarlos tal cual
        showToast(errorMessage, 'error');
      } else {
        // Para otros errores, mostrar el mensaje con formato
        showToast(errorMessage, 'error');
      }
      setShowCheckoutModal(false);
      setCheckoutChefRef(null);
    }
  };

  const handleGoHome = () => {
    window.location.hash = '#/';
  };

  const handleCloseCheckout = () => {
    setShowCheckoutModal(false);
    setCheckoutChefRef(null);
  };

  const handleShare = (dish) => {
    if (navigator.share) {
      navigator.share({
        title: dish.name,
        text: t('alerts.shareText', { dishName: dish.name }),
        url: window.location.href
      });
    } else {
      navigator.clipboard.writeText(window.location.href);
      alert(t('alerts.linkCopied'));
    }
  };

  const handleSeeMoreDishes = (chefRef) => {
    navigateToChef(chefRef);
  };

  // Funciones de autenticación
  const handleLogin = async (userData) => {
    // Limpiar cualquier estado anterior
    setUser(null);

    // Establecer el nuevo usuario
    setUser(userData);

    // Asegurar que tengamos los datos más recientes del backend
    try {
      const fullUser = await apiService.getCurrentUser();
      setUser(fullUser);
      // Actualizar en authService
      authService.setAuthData(
        fullUser,
        authService.getAccessToken(),
        authService.getRefreshToken()
      );
    } catch (err) {
      console.error('Error al cargar usuario completo después del login:', err);
      // Si falla, usar los datos que ya tenemos
    }

    // Redirigir a la página principal
    window.location.hash = '#/';
  };

  const handleSignup = async (userData) => {
    try {
      // CRITICAL FIX: Limpiar COMPLETAMENTE el estado ANTES del auto-login
      // para evitar que persista la sesión del Usuario A al registrar Usuario B
      console.log('🔄 Limpiando estado antes del auto-login...');

      // Limpiar estado de React inmediatamente
      setUser(null);
      setCart([]);
      setSelectedChef(null);
      setSelectedDish(null);
      setChefMenu({ entrada: [], principal: [], postre: [] });

      // Asegurar que authService esté completamente limpio
      authService.clearAuth();

      // Si tenemos email y password, hacer login automático usando Basic Auth
      if (userData.email && userData.password) {
        console.log('🔑 Iniciando auto-login para:', userData.email);
        const loginResult = await authService.login(userData.email, userData.password);

        if (loginResult.success) {
          console.log('✅ Auto-login exitoso');
          // Login exitoso, obtener usuario completo
          try {
            const fullUser = await apiService.getCurrentUser();
            setUser(fullUser);
            authService.setAuthData(
              fullUser,
              authService.getAccessToken(),
              authService.getRefreshToken()
            );
            console.log('✅ Usuario actualizado:', fullUser.email);
          } catch (err) {
            console.warn('Unable to fetch current user after signup/login:', err);
            // Usar los datos del login si no podemos obtener el usuario completo
            setUser(loginResult.user);
          }

          // Redirigir a la página principal
          window.location.hash = '#/';
          return;
        } else {
          console.warn('Auto-login after signup failed:', loginResult.error);
          // Si el login automático falla, mostrar error pero no redirigir
          // El usuario puede intentar hacer login manualmente
        }
      }
    } catch (err) {
      console.error('Error in handleSignup:', err);
    }
  };

  const handleLogout = () => {
    // Limpiar estado del usuario inmediatamente
    setUser(null);

    // Limpiar otros estados de la aplicación
    setSelectedChef(null);
    setSelectedDish(null);
    setChefMenu({ entrada: [], principal: [], postre: [] });
    setCart([]);

    // authService.logout() maneja la limpieza y redirección
    authService.logout();
  };

  const handleSwitchToSignup = () => {
    window.location.hash = '#/signup';
  };

  const handleSwitchToLogin = () => {
    window.location.hash = '#/login';
  };

  const handleSwitchToForgotPassword = () => {
    window.location.hash = '#/forgot-password';
  };

  if (loading) {
    return (
      <div className="loading-page">
        <nav className="navbar" style={{ backgroundColor: '#ff0101' }}>
          <div className="container-fluid">
            <a
              className="navbar-brand"
              href="#/"
              onClick={(e) => { e.preventDefault(); window.location.hash = '#/'; }}
              style={{ color: 'white', fontFamily: 'var(--font-family-display)' }}
            >
              <strong>LUNCHBOX</strong>
            </a>
            <div className="navbar-right" style={{ display: 'flex', alignItems: 'center' }}>
              {user && (user.chef || user.isChef) && <ChefPanelButton user={user} />}
              {user && !(user.chef || user.isChef) && <CookButton user={user} />}
              <ul className="navbar-nav" style={{ display: 'flex', alignItems: 'center', margin: 0, padding: 0 }}>
                {user ? (
                  <li className="nav-item" style={{ position: 'relative' }}>
                    <UserDropdown user={user} onLogout={handleLogout} />
                  </li>
                ) : (
                  <>
                    <li className="nav-item">
                      <a className="nav-link" href="#/login" onClick={(e) => { e.preventDefault(); window.location.hash = '#/login'; }} style={{ color: 'white', marginRight: 15 }}>
                        {t ? t('nav.login') : 'Login'}
                      </a>
                    </li>
                    <li className="nav-item">
                      <a className="nav-link" href="#/signup" onClick={(e) => { e.preventDefault(); window.location.hash = '#/signup'; }} style={{ color: 'white' }}>
                        {t ? t('nav.signup') : 'Sign up'}
                      </a>
                    </li>
                  </>
                )}
              </ul>
            </div>
          </div>
        </nav>
        <div className="loading-content">
          <div className="loading-full">
            <div className="loading-spinner-large"></div>
            <h2>{t('common.loading')}...</h2>
            <p>{t ? t('common.loading') : 'Loading'}...</p>
          </div>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="loading-page">
        <nav className="navbar" style={{ backgroundColor: '#ff0101' }}>
          <div className="container-fluid">
            <a
              className="navbar-brand"
              href="#/"
              onClick={(e) => { e.preventDefault(); window.location.hash = '#/'; }}
              style={{ color: 'white', fontFamily: 'var(--font-family-display)' }}
            >
              <strong>LUNCHBOX</strong>
            </a>
            <div className="navbar-right" style={{ display: 'flex', alignItems: 'center' }}>
              {user && (user.chef || user.isChef) && <ChefPanelButton user={user} />}
              {user && !(user.chef || user.isChef) && <CookButton user={user} />}
              <ul className="navbar-nav" style={{ display: 'flex', alignItems: 'center', margin: 0, padding: 0 }}>
                {user ? (
                  <li className="nav-item" style={{ position: 'relative' }}>
                    <UserDropdown user={user} onLogout={handleLogout} />
                  </li>
                ) : (
                  <>
                    <li className="nav-item">
                      <a className="nav-link" href="#/login" onClick={(e) => { e.preventDefault(); window.location.hash = '#/login'; }} style={{ color: 'white', marginRight: 15 }}>
                        {t ? t('nav.login') : 'Login'}
                      </a>
                    </li>
                    <li className="nav-item">
                      <a className="nav-link" href="#/signup" onClick={(e) => { e.preventDefault(); window.location.hash = '#/signup'; }} style={{ color: 'white' }}>
                        {t ? t('nav.signup') : 'Sign up'}
                      </a>
                    </li>
                  </>
                )}
              </ul>
            </div>
          </div>
        </nav>
        <div className="loading-content">
          <div className="loading-full">
            <h2 style={{ color: '#dc3545' }}>Error</h2>
            <p>{error}</p>
            <button
              onClick={() => window.location.reload()}
              style={{
                background: '#ff0101',
                color: 'white',
                border: 'none',
                padding: '0.75rem 1.5rem',
                borderRadius: '6px',
                cursor: 'pointer',
                fontSize: '1rem',
                marginTop: '1rem',
                transition: 'background-color 0.2s ease'
              }}
              onMouseOver={(e) => e.target.style.background = '#cc0101'}
              onMouseOut={(e) => e.target.style.background = '#ff0101'}
            >
              {t('errors.retry')}
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="app">
      <nav className="navbar" style={{ backgroundColor: '#ff0101' }}>
        <div className="container-fluid">
          <a
            className="navbar-brand"
            href="#/"
            onClick={(e) => {
              e.preventDefault();
              const lastView = localStorage.getItem('lastMainView') || 'dishes';
              window.location.hash = lastView === 'chefs' ? '#/chefs' : '#/dishes';
            }}
            style={{ color: 'white', fontFamily: 'var(--font-family-display)' }}
          >
            <strong>LUNCHBOX</strong>
          </a>
          <div className="navbar-right" style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
            {user && (user.chef || user.isChef) && <ChefPanelButton user={user} />}
            {user && !(user.chef || user.isChef) && <CookButton user={user} />}
            <ul className="navbar-nav" style={{ display: 'flex', alignItems: 'center', margin: 0, padding: 0 }}>
              {user ? (
                <li className="nav-item" style={{ position: 'relative' }}>
                  <UserDropdown user={user} onLogout={handleLogout} />
                </li>
              ) : (
                <>
                  <li className="nav-item">
                    <a className="nav-link" href="#/login" onClick={(e) => { e.preventDefault(); window.location.hash = '#/login'; }} style={{ color: 'white', marginRight: 15 }}>
                      {t('nav.login')}
                    </a>
                  </li>
                  <li className="nav-item">
                    <a className="nav-link" href="#/signup" onClick={(e) => { e.preventDefault(); window.location.hash = '#/signup'; }} style={{ color: 'white' }}>
                      {t('nav.signup')}
                    </a>
                  </li>
                </>
              )}
            </ul>
          </div>
        </div>
      </nav>

      <main className="dishes-container">
        <Navigation currentView={currentView} />

        {currentView === 'dishes' && (
          <>
            {user && <OrdersNotification user={user} />}
            <DishFilters
              onFilterChange={handleFilterChange}
              initialFilters={filters}
            />
            <DishList
              dishes={dishes}
              onDishClick={handleDishClick}
            />
          </>
        )}

        {currentView === 'chefs' && (
          <>
            {user && <OrdersNotification user={user} />}
            <ChefFilters
              onFilterChange={handleChefFilterChange}
              initialFilters={chefFilters}
            />
            <ChefList chefs={chefs} onChefClick={handleChefClick} />
          </>
        )}

        {currentView === 'orders' && (
          <UserOrders user={user} />
        )}

        {currentView === 'not-found' && (
          <div className="not-found-container" style={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            minHeight: '60vh',
            padding: '2rem',
            textAlign: 'center'
          }}>
            <h1 style={{ fontSize: '4rem', color: '#ff0101', marginBottom: '1rem' }}>404</h1>
            <h2 style={{ fontSize: '2rem', marginBottom: '1rem', color: '#333' }}>
              {t('notFound.title')}
            </h2>
            <p style={{ fontSize: '1.2rem', marginBottom: '2rem', color: '#666', maxWidth: '600px' }}>
              {notFoundResource === 'dish'
                ? t('notFound.dishMessage')
                : notFoundResource === 'chef'
                  ? t('notFound.chefMessage')
                  : t('notFound.message')}
            </p>
            <button
              onClick={() => {
                setNotFound(false);
                setNotFoundResource(null);
                window.location.hash = '#/';
              }}
              style={{
                background: '#ff0101',
                color: 'white',
                border: 'none',
                padding: '0.75rem 2rem',
                borderRadius: '6px',
                cursor: 'pointer',
                fontSize: '1rem',
                fontWeight: 'bold',
                transition: 'background-color 0.2s ease'
              }}
              onMouseOver={(e) => e.target.style.background = '#cc0101'}
              onMouseOut={(e) => e.target.style.background = '#ff0101'}
            >
              {t('notFound.goHome')}
            </button>
          </div>
        )}

        {currentView === 'chef-detail' && selectedChef && !notFound && (
          <ChefDetail
            selectedChef={selectedChef}
            chefMenu={chefMenu}
            cart={cart}
            onAddToCart={addToCart}
            onRemoveFromCart={removeFromCart}
            onUpdateQuantity={updateCartQuantity}
            onOrder={handleOrder}
            cartOpenTrigger={cartOpenTrigger}
            shouldCloseCart={shouldCloseCart}
          />
        )}

        {currentView === 'dish-detail' && selectedDish && !notFound && (
          <ProductDetailCard
            dish={selectedDish}
            onAddToCart={addToCart}
            onAddAndGoToChef={handleAddToCartAndGoToChef}
            onGoHome={handleGoHome}
            onShare={handleShare}
            onSeeMoreDishes={handleSeeMoreDishes}
          />
        )}

        {currentView === 'login' && (
          <Login
            onLogin={handleLogin}
            onSwitchToSignup={handleSwitchToSignup}
            onSwitchToForgotPassword={handleSwitchToForgotPassword}
          />
        )}

        {currentView === 'signup' && (
          <Signup
            onSignup={handleSignup}
            onSwitchToLogin={handleSwitchToLogin}
          />
        )}

        {currentView === 'forgot-password' && (
          <ForgotPassword />
        )}

        {currentView === 'reset-password' && (
          <ResetPassword />
        )}

        {currentView === 'become-chef' && (user || authService.getCurrentUser()) && (
          <BecomeChef
            user={user || authService.getCurrentUser()}
            onBack={() => window.location.hash = '#/'}
            onChefRegistered={async () => {
              // Recargar información del usuario después de registrarse como chef
              try {
                const updatedUser = await apiService.getCurrentUser();
                setUser(updatedUser);
                // Actualizar también en authService
                authService.setAuthData(
                  updatedUser,
                  authService.getAccessToken(),
                  authService.getRefreshToken()
                );
              } catch (err) {
                console.error('Error al recargar información del usuario:', err);
              }
            }}
          />
        )}

        {currentView === 'profile' && (user || authService.getCurrentUser()) && (
          <MyProfile user={user || authService.getCurrentUser()} onBack={() => window.location.hash = '#/'} />
        )}

        {currentView === 'chef-panel' && (user || authService.getCurrentUser()) && (
          <ChefPanel user={user || authService.getCurrentUser()} onBack={() => window.location.hash = '#/'} />
        )}

        {currentView === 'settings' && (user || authService.getCurrentUser()) && (
          <Settings onBack={() => window.location.hash = '#/'} />
        )}

        {currentView === 'reviews' &&
          (() => {
            // Obtener referencia del chef desde la URL si selectedChef no está disponible
            const hash = window.location.hash || '';
            let chefRefFromHash = null;
            if (hash.startsWith('#/chef/')) {
              const [, , ...parts] = hash.split('/');
              if (parts[1] === 'reviews') {
                chefRefFromHash = decodeHashSegment(parts[0]);
              }
            }

            let chefName = 'Chef';
            let chefRef = chefRefFromHash;

            if (selectedChef) {
              chefRef = getChefRef(selectedChef);
              if (selectedChef.firstName && selectedChef.lastName) {
                chefName = `${selectedChef.firstName} ${selectedChef.lastName}`;
              }
            }

            return chefRef ? (
              <Reviews
                chefRef={chefRef}
                chefName={chefName}
                onClose={() => navigateToChef(chefRef)}
              />
            ) : (
              <div className="loading">{t('chefInfo.loading')}</div>
            );
          })()}

        {currentView !== 'dish-detail' &&
          currentView !== 'chef-detail' &&
          currentView !== 'reviews' &&
          currentView !== 'login' &&
          currentView !== 'signup' &&
          currentView !== 'become-chef' &&
          currentView !== 'profile' &&
          currentView !== 'chef-panel' &&
          currentView !== 'settings' && (
            <Pagination
              currentPage={currentPage}
              totalPages={totalPages}
              onGoToPage={goToPage}
              onGoToFirst={goToFirst}
              onGoToPrev={goToPrev}
              onGoToNext={goToNext}
              onGoToLast={goToLast}
            />
          )}
      </main>

      <CheckoutModal
        isOpen={showCheckoutModal}
        onClose={handleCloseCheckout}
        cart={cart}
        chefRef={checkoutChefRef}
        onConfirmOrder={handleConfirmOrder}
      />

      {toast && (
        <Toast
          message={toast.message}
          type={toast.type}
          onClose={() => setToast(null)}
          duration={5000}
        />
      )}
    </div>
  );
};

export default App;
