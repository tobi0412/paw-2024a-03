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

const App = () => {
  const { t } = useTranslation();
  const [currentView, setCurrentView] = useState('dishes');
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
  const [checkoutChefId, setCheckoutChefId] = useState(null);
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
      setError('Error al cargar los platos: ' + err.message);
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

      setChefs(response.data);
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
      setError('Error al cargar los chefs: ' + err.message);
      console.error('Error fetching chefs:', err);
    } finally {
      setLoading(false);
    }
  };

  const fetchChefDetail = async (chefId) => {
    try {
      setLoading(true);
      // Obtener información del chef
      const chefData = await apiService.getChefById(chefId);
      setSelectedChef(chefData);

      // Obtener platos disponibles del chef (solo los publicados y con stock)
      const dishes = await apiService.getAvailableDishesByChef(chefId, 1, 200);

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
      setError('Error al cargar la información del chef: ' + err.message);
      console.error('Error fetching chef detail:', err);
    } finally {
      setLoading(false);
    }
  };

  const fetchDishDetail = async (dishId) => {
    try {
      setLoading(true);
      const dishData = await apiService.getDishById(dishId);
      console.log('Plato obtenido del backend:', dishData);
      console.log('dishData.chef:', dishData.chef);
      console.log('Tipo de dishData.chef:', typeof dishData.chef);

      // Si el plato tiene URI del chef, hacer fetch de la información completa del chef
      if (dishData.chef && dishData.chef.uri) {
        console.log('El chef tiene URI:', dishData.chef.uri);
        try {
          // Extraer el ID del chef de la URI
          const chefIdMatch = dishData.chef.uri.match(/\/chefs\/(\d+)/);
          if (chefIdMatch) {
            const chefId = parseInt(chefIdMatch[1]);
            console.log('ID del chef extraído:', chefId);
            const chefData = await apiService.getChefById(chefId);
            console.log('Datos del chef obtenidos:', chefData);
            // Combinar la información del chef con el plato
            dishData.chef = {
              ...dishData.chef,
              ...chefData
            };
            console.log('Chef combinado:', dishData.chef);
          }
        } catch (chefErr) {
          console.error('Error fetching chef details:', chefErr);
          // Continuar aunque falle el fetch del chef
        }
      } else if (typeof dishData.chef === 'string') {
        // Si chef es solo un string (URI), hacer fetch directamente
        console.log('Chef es un string (URI):', dishData.chef);
        try {
          const chefIdMatch = dishData.chef.match(/\/chefs\/(\d+)/);
          if (chefIdMatch) {
            const chefId = parseInt(chefIdMatch[1]);
            console.log('ID del chef extraído de string:', chefId);
            const chefData = await apiService.getChefById(chefId);
            console.log('Datos del chef obtenidos:', chefData);
            dishData.chef = chefData;
            console.log('Chef asignado:', dishData.chef);
          }
        } catch (chefErr) {
          console.error('Error fetching chef details:', chefErr);
        }
      }

      console.log('Plato final antes de setSelectedDish:', dishData);
      setSelectedDish(dishData);
      setError(null);
    } catch (err) {
      setError('Error al cargar la información del plato: ' + err.message);
      console.error('Error fetching dish detail:', err);
    } finally {
      setLoading(false);
    }
  };

  // Función para manejar el routing basado en hash
  const handleHashChange = () => {
    const hash = window.location.hash;
    if (hash.startsWith('#/chef/') && hash.includes('/reviews')) {
      const parts = hash.split('/');
      const chefId = parseInt(parts[2]);
      setCurrentView('reviews');
      // Cargar datos del chef si no están disponibles
      if (!selectedChef || selectedChef.id !== chefId) {
        fetchChefDetail(chefId);
      } else {
        // Asegurar que selectedChef tenga el id correcto
        setSelectedChef({ ...selectedChef, id: chefId });
      }
    } else if (hash.startsWith('#/chef/')) {
      const chefId = parseInt(hash.split('/')[2]);
      setCurrentView('chef-detail');
      fetchChefDetail(chefId);
    } else if (hash.startsWith('#/dish/')) {
      const dishId = parseInt(hash.split('/')[2]);
      setCurrentView('dish-detail');
      fetchDishDetail(dishId);
    } else if (hash === '#/chefs') {
      setCurrentView('chefs');
      setCurrentPage(1);
    } else if (hash === '#/dishes' || hash === '#/' || hash === '') {
      setCurrentView('dishes');
      setCurrentPage(1);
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

  // Funciones para manejar el carrito
  const addDishToCart = (dish, quantity) => {
    if (!dish || quantity <= 0) return false;

    // Validar antes de actualizar el estado usando el estado actual del carrito
    if (cart.length > 0) {
      const firstDish = cart[0].dish;
      const firstChefId = firstDish.chefId || firstDish.chef?.id;
      const newDishChefId = dish.chefId || dish.chef?.id;
      
      if (firstChefId && newDishChefId && firstChefId !== newDishChefId) {
        showToast(t('cart.differentChef') || 'No se pueden agregar platos de chefs diferentes al carrito. Por favor, realiza pedidos separados para diferentes chefs.', 'error');
        return false; // No se puede agregar
      }
    }

    // Si pasó la validación, actualizar el carrito
    setCart((prevCart) => {

      const existingItem = prevCart.find((item) => item.dish.id === dish.id);
      if (existingItem) {
        const newQuantity = existingItem.quantity + quantity;
        // Validar que la cantidad total no exceda el stock disponible
        if (newQuantity > dish.stock) {
          showToast(t('cart.stockExceeded', { 
            dishName: dish.name, 
            available: dish.stock,
            requested: newQuantity 
          }) || `No se pueden agregar ${newQuantity} unidades de ${dish.name}. Solo hay ${dish.stock} disponibles.`, 'error');
          // Limitar la cantidad al stock disponible
          shouldLimitQuantity = true;
          limitedQuantity = dish.stock;
          return prevCart.map((item) =>
            item.dish.id === dish.id
              ? { ...item, quantity: dish.stock }
              : item
          );
        }
        return prevCart.map((item) =>
          item.dish.id === dish.id
            ? { ...item, quantity: newQuantity }
            : item
        );
      }
      // Validar que la cantidad no exceda el stock disponible
      if (quantity > dish.stock) {
        showToast(t('cart.stockExceeded', { 
          dishName: dish.name, 
          available: dish.stock,
          requested: quantity 
        }) || `No se pueden agregar ${quantity} unidades de ${dish.name}. Solo hay ${dish.stock} disponibles.`, 'error');
        // Agregar solo la cantidad disponible
        shouldLimitQuantity = true;
        limitedQuantity = dish.stock;
        return [...prevCart, { dish, quantity: dish.stock }];
      }
      return [...prevCart, { dish, quantity }];
    });
    
    return true; // Se agregó exitosamente
  };

  const addToCart = (dish, quantity) => {
    addDishToCart(dish, quantity);
  };

  const removeFromCart = (dishId) => {
    setCart((prevCart) => prevCart.filter((item) => item.dish.id !== dishId));
  };

  const updateCartQuantity = (dishId, quantity) => {
    if (quantity <= 0) {
      removeFromCart(dishId);
    } else {
      setCart((prevCart) => {
        const item = prevCart.find((item) => item.dish.id === dishId);
        if (item) {
          // Validar que la cantidad no exceda el stock disponible
          if (quantity > item.dish.stock) {
            showToast(t('cart.stockExceeded', { 
              dishName: item.dish.name, 
              available: item.dish.stock,
              requested: quantity 
            }) || `No se pueden agregar ${quantity} unidades de ${item.dish.name}. Solo hay ${item.dish.stock} disponibles.`, 'error');
            // Limitar la cantidad al stock disponible
            return prevCart.map((cartItem) =>
              cartItem.dish.id === dishId
                ? { ...cartItem, quantity: item.dish.stock }
                : cartItem
            );
          }
          return prevCart.map((cartItem) =>
            cartItem.dish.id === dishId
              ? { ...cartItem, quantity }
              : cartItem
          );
        }
        return prevCart;
      });
    }
  };

  const handleAddToCartAndGoToChef = (dish, quantity) => {
    if (!dish) return;
    const wasAdded = addDishToCart(dish, quantity);
    // Solo navegar al chef si el plato se agregó exitosamente
    if (wasAdded) {
      setCartOpenTrigger((prev) => prev + 1);
      if (dish.chefId) {
        window.location.hash = `#/chef/${dish.chefId}`;
      }
    }
  };

  const getCartTotal = () => {
    return cart.reduce((total, item) => total + (item.dish.price * item.quantity), 0);
  };

  // Funciones de manejo de eventos
  const handleChefClick = (chefId) => {
    window.location.hash = `#/chef/${chefId}`;
  };

  const handleDishClick = (dishId) => {
    window.location.hash = `#/dish/${dishId}`;
  };

  const handleOrder = () => {
    // Validar que el usuario esté autenticado
    if (!user) {
      alert('Debes iniciar sesión para realizar un pedido');
      window.location.hash = '#/login';
      return;
    }

    // Validar que el carrito no esté vacío
    if (!cart || cart.length === 0) {
      alert('Tu carrito está vacío');
      return;
    }

    // Obtener el chefId del primer plato y validar que todos los platos sean del mismo chef
    const firstDish = cart[0].dish;
    const chefId = firstDish.chefId || firstDish.chef?.id;

    if (!chefId) {
      alert('Error: No se pudo identificar el chef de los platos');
      return;
    }

    // Validar que todos los platos sean del mismo chef
    const allSameChef = cart.every(item => {
      const itemChefId = item.dish.chefId || item.dish.chef?.id;
      return itemChefId === chefId;
    });

    if (!allSameChef) {
      alert('Todos los platos del carrito deben ser del mismo chef. Por favor, realiza pedidos separados para diferentes chefs.');
      return;
    }

    // Cerrar el carrito y abrir el modal de checkout
    setShouldCloseCart(true);
    setCheckoutChefId(chefId);
    setShowCheckoutModal(true);
    // Resetear el flag después de un breve delay para que el efecto se ejecute
    setTimeout(() => setShouldCloseCart(false), 100);
  };

  const handleConfirmOrder = async (paymentMethod) => {
    if (!cart || cart.length === 0) {
      alert('Tu carrito está vacío');
      setShowCheckoutModal(false);
      return;
    }

    const firstDish = cart[0].dish;
    const chefId = firstDish.chefId || firstDish.chef?.id;

    if (!chefId) {
      alert('Error: No se pudo identificar el chef de los platos');
      setShowCheckoutModal(false);
      return;
    }

    // Extraer dishIds y quantities
    const dishIds = cart.map(item => item.dish.id);
    const quantities = cart.map(item => item.quantity);

    try {
      // Crear la orden con el método de pago
      const order = await apiService.createOrder(chefId, dishIds, quantities, paymentMethod);

      // Mostrar mensaje de éxito
      alert(`¡Pedido realizado con éxito! Tu pedido #${order.id || order.idOrder || 'N/A'} ha sido creado.`);

      // Cerrar el modal
      setShowCheckoutModal(false);

      // Limpiar el carrito
      setCart([]);

      // Opcional: redirigir a la página de pedidos o a la página principal
      // window.location.hash = '#/orders';
    } catch (error) {
      console.error('Error al crear el pedido:', error);
      const errorMessage = error?.response?.data?.error ||
        error?.response?.data?.message ||
        error?.message ||
        'No se pudo realizar el pedido. Por favor, intenta nuevamente.';
      alert(`Error: ${errorMessage}`);
    }
  };

  const handleGoHome = () => {
    window.location.hash = '#/';
  };

  const handleShare = (dish) => {
    if (navigator.share) {
      navigator.share({
        title: dish.name,
        text: `Mira este delicioso plato: ${dish.name}`,
        url: window.location.href
      });
    } else {
      navigator.clipboard.writeText(window.location.href);
      alert('Enlace copiado al portapapeles');
    }
  };

  const handleSeeMoreDishes = (chefId) => {
    window.location.hash = `#/chef/${chefId}`;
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

  const handleSignup = (userData) => {
    setUser(userData);
    // El servicio de autenticación ya maneja el almacenamiento
    // Redirigir a la página principal
    window.location.hash = '#/';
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
              style={{ color: 'white', fontFamily: "'Bitter', Georgia, Times, 'Times New Roman', serif" }}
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
              style={{ color: 'white', fontFamily: "'Bitter', Georgia, Times, 'Times New Roman', serif" }}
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
              Reintentar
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
            onClick={(e) => { e.preventDefault(); window.location.hash = '#/'; }}
            style={{ color: 'white', fontFamily: "'Bitter', Georgia, Times, 'Times New Roman', serif" }}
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
                      Login
                    </a>
                  </li>
                  <li className="nav-item">
                    <a className="nav-link" href="#/signup" onClick={(e) => { e.preventDefault(); window.location.hash = '#/signup'; }} style={{ color: 'white' }}>
                      Sign up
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

        {currentView === 'chef-detail' && (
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

        {currentView === 'dish-detail' && selectedDish && (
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

        {currentView === 'reviews' && (() => {
          // Obtener chefId de la URL si selectedChef no está disponible
          const hash = window.location.hash;
          let chefId = null;
          let chefName = 'Chef';

          if (hash.startsWith('#/chef/') && hash.includes('/reviews')) {
            const parts = hash.split('/');
            chefId = parseInt(parts[2]);
          }

          if (selectedChef) {
            chefId = selectedChef.id;
            if (selectedChef.firstName && selectedChef.lastName) {
              chefName = `${selectedChef.firstName} ${selectedChef.lastName}`;
            }
          }

          return chefId ? (
            <Reviews
              chefId={chefId}
              chefName={chefName}
              onClose={() => window.location.hash = `#/chef/${chefId}`}
            />
          ) : (
            <div className="loading">Cargando información del chef...</div>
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
        onClose={() => setShowCheckoutModal(false)}
        cart={cart}
        chefId={checkoutChefId}
        onConfirmOrder={handleConfirmOrder}
      />

      {toast && (
        <Toast
          message={toast.message}
          type={toast.type}
          onClose={() => setToast(null)}
        />
      )}
    </div>
  );
};

export default App;
