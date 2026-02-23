import React, { useState, useEffect, useRef, useMemo } from 'react';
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
import i18n from './i18n/config';
import {
  getOrderNumber,
  getResourceUri,
  ensureChefUri,
  ensureDishUri,
  ensureUserUri,
  resolveDishId,
  resolveUserId,
  resolveChefId,
  getNeighborhoodIdFromEntity
} from './utils/resourceHelpers';
import {
  serializeDishFilters,
  parseDishFilters,
  serializeChefFilters,
  parseChefFilters
} from './utils/urlUtils';


const App = () => {
  const { t } = useTranslation();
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
    orderBy: 'DEFAULT'
  });

  const [chefFilters, setChefFilters] = useState({
    searchText: '',
    neighborhoods: [],
    order: 'RATING_DESC'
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
    const chefId = resolveChefId(chefRef);
    if (!chefId) return;
    window.location.hash = `#/chef/${chefId}`;
  };

  const navigateToDish = (dishRef) => {
    const dishId = resolveDishId(dishRef);
    if (!dishId) return;
    window.location.hash = `#/dish/${dishId}`;
  };

  
  const lastRequestKeyRef = useRef(null);
  const cartRef = useRef(cart);
  cartRef.current = cart;

  const dishesWithCartStock = useMemo(() => {
    if (!cart.length) return dishes;
    return dishes.map((d) => {
      const cartItem = cart.find(
        (item) => getDishComparisonRef(item.dish) === getDishComparisonRef(d)
      );
      if (cartItem) {
        const adjustedStock = Math.max(0, (d.stock || 0) - cartItem.quantity);
        return { ...d, stock: adjustedStock };
      }
      return d;
    });
  }, [dishes, cart]);

  const fetchDishes = async (page = 1, appliedFilters = filters) => {
    try {
      setLoading(true);


      let url = `/dishes?page=${page}&size=${pageSize}`;

      if (appliedFilters.searchText && appliedFilters.searchText.trim()) {
        url += `&search=${encodeURIComponent(appliedFilters.searchText.trim())}`;
      }

     
      if (appliedFilters.categories && appliedFilters.categories.length > 0) {
        appliedFilters.categories.forEach(catId => {
          url += `&category=${catId}`;
        });
      }

      if (appliedFilters.neighborhoods && appliedFilters.neighborhoods.length > 0) {
        appliedFilters.neighborhoods.forEach(neighId => {
          url += `&neighborhood=${neighId}`;
        });
      }

      if (appliedFilters.minPrice && appliedFilters.minPrice > 0) {
        url += `&minPrice=${appliedFilters.minPrice}`;
      }
      if (appliedFilters.maxPrice && appliedFilters.maxPrice > 0) {
        url += `&maxPrice=${appliedFilters.maxPrice}`;
      }

      if (appliedFilters.orderBy && appliedFilters.orderBy !== 'DEFAULT') {
        url += `&orderBy=${encodeURIComponent(appliedFilters.orderBy)}`;
      }

      const response = await apiService.request({
        method: 'GET',
        url: url
      });

      let dishesData = Array.isArray(response.data) ? response.data : [];

      setDishes(dishesData);
      setError(null);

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

      let calculatedTotalPages = 1;
      let calculatedTotalCount = 0;

      if (parsedLinks.last) {
        const lastUrl = new URL(parsedLinks.last);
        const lastPage = parseInt(lastUrl.searchParams.get('page') || '1');
        calculatedTotalPages = lastPage;
      }

      if (response.data && response.data.length > 0) {
        if (page === calculatedTotalPages) {
          calculatedTotalCount = (calculatedTotalPages - 1) * pageSize + response.data.length;
        } else {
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
      const response = await apiService.getFilteredChefs(page, pageSize, appliedFilters);
      let chefsData = response.data || [];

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

      let calculatedTotalPages = 1;
      let calculatedTotalCount = 0;

      if (parsedLinks.last) {
        const lastUrl = new URL(parsedLinks.last);
        const lastPage = parseInt(lastUrl.searchParams.get('page') || '1');
        calculatedTotalPages = lastPage;
      }

      if (response.data && response.data.length > 0) {
        if (page === calculatedTotalPages) {
          calculatedTotalCount = (calculatedTotalPages - 1) * pageSize + response.data.length;
        } else {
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
      const chefData = await apiService.getChefById(chefResource);

      if (chefData.neighborhood && !chefData.neighborhoodName) {
        try {
          const neighborhoods = await apiService.getNeighborhoods();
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

      const dishes = await apiService.getAvailableDishesByChef(chefResource, 1, 200);

      const availableDishes = Array.isArray(dishes) ? dishes : [];

      const menu = {
        entrada: availableDishes.filter(dish => dish.step === 'Entrada'),
        principal: availableDishes.filter(dish => dish.step === 'Plato principal'),
        postre: availableDishes.filter(dish => dish.step === 'Postre')
      };

      const currentCart = cartRef.current;
      const applyCartStockToMenu = (menuDishes) =>
        menuDishes.map((d) => {
          const cartItem = currentCart.find(
            (item) => getDishComparisonRef(item.dish) === getDishComparisonRef(d)
          );
          if (cartItem) {
            const adjustedStock = Math.max(0, (d.stock || 0) - cartItem.quantity);
            return { ...d, stock: adjustedStock };
          }
          return d;
        });

      const menuWithCartStock = {
        entrada: applyCartStockToMenu(menu.entrada),
        principal: applyCartStockToMenu(menu.principal),
        postre: applyCartStockToMenu(menu.postre)
      };

      setChefMenu(menuWithCartStock);
      setError(null);
    } catch (err) {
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
      const dishKey = getDishComparisonRef(dishData);
      const allMenuDishes = [...(chefMenu.entrada || []), ...(chefMenu.principal || []), ...(chefMenu.postre || [])];
      const menuDish = allMenuDishes.find(d => getDishComparisonRef(d) === dishKey);

      if (menuDish && menuDish.stock !== undefined) {
        dishData.stock = menuDish.stock;
      } else {
        const cartItem = cartRef.current.find(
          (item) => getDishComparisonRef(item.dish) === dishKey
        );
        if (cartItem) {
          dishData.stock = Math.max(0, (dishData.stock || 0) - cartItem.quantity);
        }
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

      setSelectedDish(dishData);
      setError(null);
    } catch (err) {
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

      // Verificar si es el propio chef y no está yendo a reviews
      const currentUser = authService.getCurrentUser();
      if (currentUser && (currentUser.chef || currentUser.isChef) && extraSegment !== 'reviews') {
        const currentUserId = resolveUserId(currentUser);
        const targetChefId = resolveChefId(chefRef);
        if (currentUserId !== null && targetChefId !== null && currentUserId === targetChefId) {
          window.location.hash = '#/chef-panel';
          return;
        }
      }

      if (extraSegment === 'reviews') {
        setCurrentView('reviews');
      } else {
        setCurrentView('chef-detail');
      }
      const currentChefId = resolveChefId(selectedChef);
      const newChefId = resolveChefId(chefRef);
      if (!currentChefId || currentChefId !== newChefId) {
        fetchChefDetail(chefRef);
      }
    } else if (hash.startsWith('#/dish/')) {
      const dishSegment = hash.replace('#/dish/', '').split('/')[0];
      const dishRef = decodeHashSegment(dishSegment);
      setCurrentView('dish-detail');
      const currentDishId = resolveDishId(selectedDish);
      const newDishId = resolveDishId(dishRef);
      if (!currentDishId || currentDishId !== newDishId) {
        fetchDishDetail(dishRef);
      }
    } else if (hash.startsWith('#/chefs')) {
      setCurrentView('chefs');
      setCurrentPage(1);
      localStorage.setItem('lastMainView', 'chefs');

      // Parse query parameters for chef filters
      const queryStart = hash.indexOf('?');
      if (queryStart !== -1) {
        const queryString = hash.substring(queryStart);
        const parsedFilters = parseChefFilters(queryString);
        setChefFilters(parsedFilters);
      } else {
        // Reset to default filters if no query params
        setChefFilters({
          searchText: '',
          neighborhoods: [],
          order: 'RATING_DESC'
        });
      }
    } else if (hash.startsWith('#/dishes') || hash === '#/' || hash === '') {
      setCurrentView('dishes');
      setCurrentPage(1);
      localStorage.setItem('lastMainView', 'dishes');

      // Parse query parameters for dish filters
      const queryStart = hash.indexOf('?');
      if (queryStart !== -1) {
        const queryString = hash.substring(queryStart);
        const parsedFilters = parseDishFilters(queryString);
        setFilters(parsedFilters);
      } else {
        // Reset to default filters if no query params
        setFilters({
          searchText: '',
          categories: [],
          neighborhoods: [],
          minPrice: 0,
          maxPrice: 0,
          orderBy: 'DEFAULT'
        });
      }

    } else if (hash === '#/login') {
      setCurrentView('login');
    } else if (hash === '#/signup') {
      setCurrentView('signup');
    } else if (hash === '#/forgot-password') {
      setCurrentView('forgot-password');
    } else if (hash.startsWith('#/reset-password')) {
      setCurrentView('reset-password');
    } else if (hash === '#/become-chef') {
      const currentUser = authService.getCurrentUser();

      if (user || currentUser) {
        setCurrentView('become-chef');
      } else {
        // Redirigir a login si no está autenticado
        window.location.hash = '#/login';
      }
    } else if (hash === '#/profile') {
      const currentUser = authService.getCurrentUser();

      if (user || currentUser) {
        setCurrentView('profile');
      } else {
        // Redirigir a login si no está autenticado
        window.location.hash = '#/login';
      }
    } else if (hash === '#/chef-panel') {
      const currentUser = authService.getCurrentUser();

      if ((user && (user.chef || user.isChef)) || (currentUser && (currentUser.chef || currentUser.isChef))) {
        setCurrentView('chef-panel');
      } else {
        window.location.hash = '#/';
      }
    } else if (hash === '#/orders') {
      const currentUser = authService.getCurrentUser();

      if (user || currentUser) {
        setCurrentView('orders');
      } else {
        window.location.hash = '#/login';
      }
    } else if (hash === '#/settings') {
      const currentUser = authService.getCurrentUser();

      if (user || currentUser) {
        setCurrentView('settings');
      } else {
        window.location.hash = '#/login';
      }
    }
  };

  useEffect(() => {
    const loadUser = async () => {
      const currentUser = authService.getCurrentUser();

      if (currentUser && authService.isAuthenticated()) {
        try {
          const fullUser = await apiService.getCurrentUser();
          setUser(fullUser);
          // Actualizar en authService
          authService.setAuthData(
            fullUser,
            authService.getAccessToken(),
            authService.getRefreshToken()
          );
          
          if (fullUser.language && (fullUser.language === 'es' || fullUser.language === 'en')) {
            console.log('Estableciendo idioma desde BD (useEffect):', fullUser.language);
            i18n.changeLanguage(fullUser.language).then(() => {
              localStorage.setItem('language', fullUser.language);
              console.log('Idioma establecido:', i18n.language);
            });
          }
        } catch (err) {
          console.error('Error al cargar usuario completo:', err);
          authService.clearAuth();
          setUser(null);
        }
      } else {
        setUser(null);
      }
    };

    loadUser();
    handleHashChange();
    window.addEventListener('hashchange', handleHashChange);
    return () => window.removeEventListener('hashchange', handleHashChange);
  }, []);

  useEffect(() => {
    if (currentView !== 'dishes' && currentView !== 'chefs') {
      return;
    }

    let requestKey = null;

    if (currentView === 'dishes') {
      requestKey = `dishes|page=${currentPage}|filters=${JSON.stringify(filters)}`;
    } else if (currentView === 'chefs') {
      requestKey = `chefs|page=${currentPage}|filters=${JSON.stringify(chefFilters)}`;
    }

    if (!requestKey) return;

    if (lastRequestKeyRef.current === requestKey) {
      return;
    }

    lastRequestKeyRef.current = requestKey;

    if (currentView === 'dishes') {
      fetchDishes(currentPage, filters);
    } else if (currentView === 'chefs') {
      fetchChefs(currentPage, chefFilters);
    }
  }, [currentPage, currentView, filters, chefFilters]);

  const handleFilterChange = (newFilters) => {
    // Don't update state here - let handleHashChange do it to avoid double requests
    setCurrentPage(1);

    // Update URL with query parameters
    const queryString = serializeDishFilters(newFilters);
    const newHash = queryString ? `#/dishes?${queryString}` : '#/dishes';
    window.location.hash = newHash;
    // handleHashChange will parse the URL and update filters state
  };

  const handleChefFilterChange = (newFilters) => {
    // Don't update state here - let handleHashChange do it to avoid double requests
    setCurrentPage(1);

    // Update URL with query parameters
    const queryString = serializeChefFilters(newFilters);
    const newHash = queryString ? `#/chefs?${queryString}` : '#/chefs';
    window.location.hash = newHash;
    // handleHashChange will parse the URL and update filters state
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

  const showToast = (message, type = 'info') => {
    setToast({ message, type });
  };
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

    if (cart.length > 0) {
      const firstDish = cart[0].dish;
      const firstChefRef = getChefRefFromDish(firstDish);

      if (firstChefRef && newDishChefRef && firstChefRef !== newDishChefRef) {
        showToast(t('cart.differentChef'), 'error');
        return false;
      }
    }

    const targetDishRef = getDishComparisonRef(dish);
    const existingItem = cart.find(
      (item) => getDishComparisonRef(item.dish) === targetDishRef
    );

    if (existingItem) {
      const newQuantity = existingItem.quantity + quantity;
      const totalAvailableStock = existingItem.dish.stock;
      if (newQuantity > totalAvailableStock) {
        showToast(
          t('cart.stockExceeded', {
            dishName: dish.name,
            available: totalAvailableStock,
            requested: newQuantity
          }),
          'error'
        );
        return false;
      }
      const newCart = cart.map((item) =>
        getDishComparisonRef(item.dish) === targetDishRef
          ? { ...item, quantity: newQuantity }
          : item
      );
      cartRef.current = newCart;
      setCart(() => newCart);
      updateDishStockInMenu(targetDishRef, -quantity);
      return true;
    }

    if (quantity > dish.stock) {
      showToast(
        t('cart.stockExceeded', {
          dishName: dish.name,
          available: dish.stock,
          requested: quantity
        }),
        'error'
      );
      return false;
    }

    const newCart = [...cart, { dish, quantity }];
    cartRef.current = newCart;
    setCart(() => newCart);
    updateDishStockInMenu(targetDishRef, -quantity);
    return true;
  };

  const addToCart = (dish, quantity) => {
    addDishToCart(dish, quantity);
  };

  const removeFromCart = (dishRef) => {
    const item = cart.find(
      (cartItem) => getDishComparisonRef(cartItem.dish) === dishRef
    );
    const removedQuantity = item ? item.quantity : 0;
    setCart((prevCart) =>
      prevCart.filter((cartItem) => getDishComparisonRef(cartItem.dish) !== dishRef)
    );
    if (removedQuantity > 0) {
      updateDishStockInMenu(dishRef, removedQuantity);
    }
  };

  const updateCartQuantity = (dishRef, quantity) => {
    if (quantity <= 0) {
      removeFromCart(dishRef);
    } else {
      const item = cart.find(
        (cartItem) => getDishComparisonRef(cartItem.dish) === dishRef
      );
      if (!item) return;

      const oldQuantity = item.quantity;
      const currentDishInMenu = [...(chefMenu.entrada || []), ...(chefMenu.principal || []), ...(chefMenu.postre || [])]
        .find(d => getDishComparisonRef(d) === dishRef);
      const menuStock = currentDishInMenu ? currentDishInMenu.stock : item.dish.stock;
      const totalAvailableStock = menuStock + oldQuantity;

      if (quantity > totalAvailableStock) {
        showToast(t('cart.stockExceeded', {
          dishName: item.dish.name,
          available: totalAvailableStock,
          requested: quantity
        }), 'error');
        return;
      }

      const stockChange = quantity - oldQuantity;
      setCart((prevCart) =>
        prevCart.map((cartItem) =>
          getDishComparisonRef(cartItem.dish) === dishRef
            ? { ...cartItem, quantity }
            : cartItem
        )
      );
      if (stockChange !== 0) {
        updateDishStockInMenu(dishRef, -stockChange);
      }
    }
  };

  const handleAddToCartAndGoToChef = (dish, quantity) => {
    if (!dish) return;
    const wasAdded = addDishToCart(dish, quantity);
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

  const handleChefClick = (chefRef) => {
    navigateToChef(chefRef);
  };

  const handleDishClick = (dishRef) => {
    navigateToDish(dishRef);
  };

  const handleOrder = () => {
    if (!user) {
      showToast(t('alerts.loginRequired'), 'error');
      window.location.hash = '#/login';
      return;
    }

    if (!cart || cart.length === 0) {
      showToast(t('alerts.cartEmpty'), 'error');
      return;
    }
    const firstDish = cart[0].dish;
    const chefRef = getChefRefFromDish(firstDish);

    if (!chefRef) {
      showToast(t('errors.identifyChef'), 'error');
      return;
    }

    const allSameChef = cart.every(item => {
      const itemChefRef = getChefRefFromDish(item.dish);
      return itemChefRef === chefRef;
    });

    if (!allSameChef) {
      showToast(t('alerts.allSameChef'), 'error');
      return;
    }

    // Cerrar el carrito y abrir el modal de checkout
    setShouldCloseCart(true);
    setCheckoutChefRef(chefRef);
    setShowCheckoutModal(true);
    setTimeout(() => setShouldCloseCart(false), 100);
  };

  const handleConfirmOrder = async (paymentMethod) => {
    if (!cart || cart.length === 0) {
      showToast(t('alerts.cartEmpty'), 'error');
      setShowCheckoutModal(false);
      return;
    }

    const firstDish = cart[0].dish;
    const chefRef =
      checkoutChefRef || getChefRefFromDish(firstDish);

    if (!chefRef) {
      showToast(t('errors.identifyChef'), 'error');
      setShowCheckoutModal(false);
      setCheckoutChefRef(null);
      return;
    }

    try {
      for (const item of cart) {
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

    const dishRefs = cart.map((item) => getDishComparisonRef(item.dish));
    const quantities = cart.map(item => item.quantity);

    try {
      const order = await apiService.createOrder(chefRef, dishRefs, quantities, paymentMethod);
      const orderNumber = getOrderNumber(order) || 'N/A';
      showToast(t('alerts.orderSuccess', { orderId: orderNumber }), 'success');
      setShowCheckoutModal(false);
      setCheckoutChefRef(null);
      setCart([]);
    } catch (error) {
      console.error('Error al crear el pedido:', error);
      let errorMessage = error?.response?.data?.error ||
        error?.response?.data?.message ||
        error?.message ||
        t('errors.createOrder');
      if (errorMessage && !errorMessage.includes('Error:')) {
        showToast(errorMessage, 'error');
      } else {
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
      showToast(t('alerts.linkCopied'), 'success');
    }
  };

  const handleSeeMoreDishes = (chefRef) => {
    navigateToChef(chefRef);
  };

  const handleLogin = async (userData) => {
    setUser(null);
    setUser(userData);
    try {
      const fullUser = await apiService.getCurrentUser(true);
      setUser(fullUser);
      authService.setAuthData(
        fullUser,
        authService.getAccessToken(),
        authService.getRefreshToken()
      );
      
      // Establecer idioma basado en el usuario de la BD
      if (fullUser.language && (fullUser.language === 'es' || fullUser.language === 'en')) {
        console.log('Estableciendo idioma desde BD:', fullUser.language);
        await i18n.changeLanguage(fullUser.language);
        localStorage.setItem('language', fullUser.language);
        console.log('Idioma establecido:', i18n.language);
      }
    } catch (err) {
      console.error('Error al cargar usuario completo después del login:', err);
    }
    window.location.hash = '#/';
  };

  const handleSignup = async (userData) => {
    try {
      setUser(null);
      setCart([]);
      setSelectedChef(null);
      setSelectedDish(null);
      setChefMenu({ entrada: [], principal: [], postre: [] });
      authService.clearAuth();
      if (userData.email && userData.password) {
        const loginResult = await authService.login(userData.email, userData.password);

        if (loginResult.success) {
          try {
            const fullUser = await apiService.getCurrentUser(true);
            setUser(fullUser);
            authService.setAuthData(
              fullUser,
              authService.getAccessToken(),
              authService.getRefreshToken()
            );
            
            // Establecer idioma basado en el usuario de la BD
          if (fullUser.language && (fullUser.language === 'es' || fullUser.language === 'en')) {
            console.log('Estableciendo idioma desde BD (useEffect):', fullUser.language);
            i18n.changeLanguage(fullUser.language).then(() => {
              localStorage.setItem('language', fullUser.language);
              console.log('Idioma establecido:', i18n.language);
            });
          }
          } catch (err) {
            console.warn('Unable to fetch current user after signup/login:', err);
            setUser(loginResult.user);
          }
          window.location.hash = '#/';
          return;
        } else {
          console.warn('Auto-login after signup failed:', loginResult.error);
        }
      }
    } catch (err) {
      console.error('Error in handleSignup:', err);
    }
  };

  const handleLogout = () => {
    setUser(null);
    setSelectedChef(null);
    setSelectedDish(null);
    setChefMenu({ entrada: [], principal: [], postre: [] });
    setCart([]);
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
              dishes={dishesWithCartStock}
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
              try {
                const updatedUser = await apiService.getCurrentUser();
                setUser(updatedUser);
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

        {currentView === 'profile' && user && (
          <MyProfile user={user} onBack={() => window.location.hash = '#/'} />
        )}

        {currentView === 'chef-panel' && (user || authService.getCurrentUser()) && (
          <ChefPanel user={user || authService.getCurrentUser()} onBack={() => window.location.hash = '#/'} />
        )}

        {currentView === 'settings' && (user || authService.getCurrentUser()) && (
          <Settings onBack={() => window.location.hash = '#/'} />
        )}

        {currentView === 'reviews' &&
          (() => {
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
          currentView !== 'settings' &&
          currentView !== 'orders' &&
          (<Pagination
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
