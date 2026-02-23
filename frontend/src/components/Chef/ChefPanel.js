import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  Clock, CreditCard, ChefHat, Ban, Package, ClipboardList,
  Search, X, Plus, ArrowLeft, ArrowRight, DollarSign, UtensilsCrossed
} from 'lucide-react';
import './ChefPanel.css';
import CachedImage from '../Common/CachedImage';
import Toast from '../UI/Toast';
import { apiService } from '../../services/apiService';
import { translateCategory } from '../../utils/categoryUtils';
import {
  getChefIdFromUri,
  getDishIdFromUri,
  extractIdFromUri,
  getResourceUri,
  getOrderNumber,
  ensureChefUri,
  resolveUserId,
  resolveDishId,
  normalizeDishUri,
  toApiPath,
  API_BASE
} from '../../utils/resourceHelpers';
import { ORDER_STATUS_FILTER, ORDER_STATUS_VALUES, ORDER_STATUS, isValidOrderStatus } from '../../constants/orderStatus';
import { PAYMENT_METHOD, normalizePaymentMethod } from '../../constants/paymentMethod';
import { PAYMENT_ACTION } from '../../constants/paymentAction';
import { STEP, STEP_CODE_TO_NAME, STEP_NAME_TO_CODE, STEP_CODE_TO_KEY } from '../../constants/step';

const DISHES_PAGE_SIZE = 10;

const statusBadgeClass = {
  PENDING_CONFIRMATION: 'warning',
  PENDING_PAYMENT: 'info',
  PAYMENT_MADE: 'success',
  READY_FOR_PICKUP: 'primary',
  REJECTED: 'danger',
  DELIVERED: 'success'
};

const categoryColorClasses = [
  'category-1',
  'category-2',
  'category-3',
  'category-4',
  'category-5',
  'category-6'
];

const stepColorClasses = {
  [STEP.ENTRADA.name]: 'step-entrada',
  [STEP.PRINCIPAL.name]: 'step-principal',
  [STEP.POSTRE.name]: 'step-postre'
};

const stepToValue = {
  [STEP.ENTRADA.name]: String(STEP.ENTRADA.code),
  [STEP.PRINCIPAL.name]: String(STEP.PRINCIPAL.code),
  [STEP.POSTRE.name]: String(STEP.POSTRE.code)
};

const valueToStep = {
  [String(STEP.ENTRADA.code)]: STEP.ENTRADA.name,
  [String(STEP.PRINCIPAL.code)]: STEP.PRINCIPAL.name,
  [String(STEP.POSTRE.code)]: STEP.POSTRE.name
};

const getDishKey = (dish) => getResourceUri(dish) || dish?.name || Math.random().toString(36);
const getSaleKey = (sale) => getResourceUri(sale) || sale?.order || Math.random().toString(36);
const getCategoryIdFromEntity = (category) =>
  extractIdFromUri(getResourceUri(category), 'categories');

const getSaleOrderUri = (sale) => {
  if (!sale) return null;
  const orderUri = getResourceUri(sale);
  if (orderUri) {
    if (orderUri.includes('/orders/')) {
      return orderUri;
    }
    if (orderUri.includes('/sales/')) {
      return orderUri.replace('/sales/', '/orders/');
    }
    return orderUri;
  }
  if (sale.order) return sale.order;
  return null;
};

const getSaleOrderNumber = (sale) => {
  const orderUri = getSaleOrderUri(sale);
  return orderUri ? getOrderNumber({ self: orderUri }) : null;
};

const formatCurrency = (value) => {
  if (value === undefined || value === null || Number.isNaN(value)) return '—';
  try {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(value);
  } catch {
    return `$${value}`;
  }
};

const formatDateTime = (dateValue, locale = 'es-AR') => {
  if (!dateValue) return '—';

  try {
    // Esperamos que dateValue sea un string ISO 8601 (AAAA-MM-DDThh:mm:ss)
    let date;
    
    if (typeof dateValue === 'string') {
      // Normalizar formato ISO: reemplazar espacio por T si es necesario
      const isoString = dateValue.includes(' ') && !dateValue.includes('T') 
        ? dateValue.replace(' ', 'T') 
        : dateValue;
      date = new Date(isoString);
    } else if (dateValue instanceof Date) {
      date = dateValue;
    } else {
      // Si no es string ni Date, intentar convertir
      date = new Date(dateValue);
    }

    if (isNaN(date.getTime())) {
      console.warn('Invalid date value:', dateValue);
      return String(dateValue);
    }

    return new Intl.DateTimeFormat(locale, {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      timeZone: 'America/Argentina/Buenos_Aires'
    }).format(date);
  } catch (error) {
    console.error('Error parsing date:', dateValue, error);
    return String(dateValue);
  }
};

const getPaymentMethodBadgeClass = (paymentMethod) => {
  if (!paymentMethod) return 'neutral';
  const method = typeof paymentMethod === 'string'
    ? paymentMethod
    : paymentMethod.name || paymentMethod.toString();

  const normalizedMethod = normalizePaymentMethod(method);
  if (normalizedMethod === PAYMENT_METHOD.CASH) return 'success';
  if (normalizedMethod === PAYMENT_METHOD.TRANSFER) return 'info';
  return 'neutral';
};


const getOrderStatus = (status) => {
  if (!status) return null;

  if (typeof status === 'string') {
    if (isValidOrderStatus(status)) {
      return status;
    }
    return status;
  }

  if (typeof status === 'object' && status !== null) {
    if (status.name) return status.name;
    if (status.key) return status.key;

    const enumKeys = Object.keys(status);
    for (const key of enumKeys) {
      if (isValidOrderStatus(key)) {
        return key;
      }
    }

    for (const key of Object.keys(status)) {
      const value = status[key];
      if (typeof value === 'string' && isValidOrderStatus(value)) {
        return value;
      }
    }

    const stringValue = String(status);
    if (stringValue && stringValue !== '[object Object]') {
      // Crear regex pattern dinámicamente desde ORDER_STATUS_VALUES
      const pattern = new RegExp(`(${ORDER_STATUS_VALUES.join('|')})`);
      const match = stringValue.match(pattern);
      if (match) return match[1];
    }
  }

  const stringStatus = String(status);
  // Crear regex pattern dinámicamente desde ORDER_STATUS_VALUES
  const pattern = new RegExp(`(${ORDER_STATUS_VALUES.join('|')})`);
  const match = stringStatus.match(pattern);
  return match ? match[1] : stringStatus;
};

const ChefPanel = ({ user, onBack }) => {
  const { t, i18n } = useTranslation();
  const locale = useMemo(() => {
    const lang = i18n.resolvedLanguage || i18n.language || 'es';
    return lang.startsWith('en') ? 'en-US' : 'es-AR';
  }, [i18n.resolvedLanguage, i18n.language]);

  const getPaymentMethodLabel = (paymentMethod) => {
    if (!paymentMethod) return null;
    const method = typeof paymentMethod === 'string'
      ? paymentMethod
      : paymentMethod.name || paymentMethod.toString();

    const normalizedMethod = normalizePaymentMethod(method);
    if (normalizedMethod === PAYMENT_METHOD.CASH) return t('checkout.cash');
    if (normalizedMethod === PAYMENT_METHOD.TRANSFER) return t('checkout.transfer');
    return method;
  };


  const isChef = user?.chef === true || user?.isChef === true;
  const [chefData, setChefData] = useState(null);
  let chefResource = null;

  if (isChef) {
    const userId = resolveUserId(user);
    if (userId) {
      chefResource = ensureChefUri(userId);
    }
  }

  useEffect(() => {
    const fetchChefData = async () => {
      if (!chefResource) return;
      try {
        const chef = await apiService.getCurrentChef();
        setChefData(chef);
      } catch (error) {
        console.error('Error fetching chef data:', error);
      }
    };
    fetchChefData();
  }, [chefResource]);
  const stepOptions = [
    { value: String(STEP.ENTRADA.code), label: t('chefPanel.dishForm.stepOptions.starter') },
    { value: String(STEP.PRINCIPAL.code), label: t('chefPanel.dishForm.stepOptions.main') },
    { value: String(STEP.POSTRE.code), label: t('chefPanel.dishForm.stepOptions.dessert') }
  ];

  const availabilityFilters = [
    { value: 'all', label: t('chefPanel.filters.all') },
    { value: 'active', label: t('chefPanel.filters.active') },
    { value: 'paused', label: t('chefPanel.filters.paused') },
    { value: 'out', label: t('chefPanel.filters.outOfStock') }
  ];

  // saleStatusOptions: id y backendCode usan los códigos reales del enum OrderStatus
  const saleStatusOptions = [
    { id: ORDER_STATUS_FILTER.PENDING_CONFIRMATION, label: t('chefPanel.orderStatus.toConfirm'), icon: <Clock size={18} />, backendCode: ORDER_STATUS_FILTER.PENDING_CONFIRMATION },
    { id: ORDER_STATUS_FILTER.PENDING_PAYMENT, label: t('chefPanel.orderStatus.pendingPayment'), icon: <CreditCard size={18} />, backendCode: ORDER_STATUS_FILTER.PENDING_PAYMENT },
    { id: ORDER_STATUS_FILTER.PAYMENT_MADE, label: t('chefPanel.orderStatus.inPreparation'), icon: <ChefHat size={18} />, backendCode: ORDER_STATUS_FILTER.PAYMENT_MADE },
    { id: ORDER_STATUS_FILTER.REJECTED, label: t('chefPanel.orderStatus.rejected'), icon: <Ban size={18} />, backendCode: ORDER_STATUS_FILTER.REJECTED },
    { id: ORDER_STATUS_FILTER.READY_FOR_PICKUP, label: t('chefPanel.orderStatus.readyForPickup'), icon: <Package size={18} />, backendCode: ORDER_STATUS_FILTER.READY_FOR_PICKUP }
  ];

  const statusLabels = {
    PENDING_CONFIRMATION: t('chefPanel.orderStatus.pendingConfirmation'),
    PENDING_PAYMENT: t('chefPanel.orderStatus.pendingPayment'),
    PAYMENT_MADE: t('chefPanel.orderStatus.inPreparation'),
    READY_FOR_PICKUP: t('chefPanel.orderStatus.readyForPickup'),
    REJECTED: t('chefPanel.orderStatus.rejected'),
    DELIVERED: t('chefPanel.orderStatus.delivered')
  };

  const [activeTab, setActiveTab] = useState('dishes');
  const [categories, setCategories] = useState([]);
  const [dishes, setDishes] = useState([]);
  const [dishesLoading, setDishesLoading] = useState(false);
  const [dishesError, setDishesError] = useState(null);
  const [dishesPage, setDishesPage] = useState(1);
  const [dishFilters, setDishFilters] = useState({
    search: '',
    category: '',
    step: '',
    availability: 'all'
  });
  const [stockDrafts, setStockDrafts] = useState({});
  const [updatingStockId, setUpdatingStockId] = useState(null);
  const [updatingAvailabilityId, setUpdatingAvailabilityId] = useState(null);

  const initialCreateForm = {
    name: '',
    description: '',
    category: '',
    step: '',
    stock: '',
    price: '',
    image: null,
    available: true
  };

  const [createForm, setCreateForm] = useState(initialCreateForm);
  const [createErrors, setCreateErrors] = useState({});
  const [createFeedback, setCreateFeedback] = useState(null);
  const [createLoading, setCreateLoading] = useState(false);
  const [imagePreview, setImagePreview] = useState(null);
  const fileInputRef = useRef(null);
  const [editingDish, setEditingDish] = useState(null);

  // Estados para el modal de edición (separados del formulario de crear)
  const [showEditModal, setShowEditModal] = useState(false);
  const [editForm, setEditForm] = useState(initialCreateForm);
  const [editErrors, setEditErrors] = useState({});
  const [editLoading, setEditLoading] = useState(false);
  const [editImagePreview, setEditImagePreview] = useState(null);
  const editFileInputRef = useRef(null);

  const [salesStatus, setSalesStatus] = useState(ORDER_STATUS_FILTER.PENDING_CONFIRMATION);
  const [sales, setSales] = useState([]);
  const [salesLoading, setSalesLoading] = useState(false);
  const [salesError, setSalesError] = useState(null);
  const [salesPage, setSalesPage] = useState(1);
  const [salesPagination, setSalesPagination] = useState({
    totalPages: 1,
    totalCount: 0,
    pageSize: 10
  });
  const [orderActionLoading, setOrderActionLoading] = useState({});
  const [statusTotals, setStatusTotals] = useState({});
  const [viewingReceipt, setViewingReceipt] = useState(null);
  const [previousBodyOverflow, setPreviousBodyOverflow] = useState('');
  const [dishNames, setDishNames] = useState({});
  const dishFetchTracker = useRef({});
  const [viewingDish, setViewingDish] = useState(null);

  const [deliveredOrders, setDeliveredOrders] = useState([]);
  const [deliveredLoading, setDeliveredLoading] = useState(false);
  const [deliveredError, setDeliveredError] = useState(null);
  const [deliveredPage, setDeliveredPage] = useState(1);
  const [deliveredPagination, setDeliveredPagination] = useState({
    totalPages: 1,
    totalCount: 0,
    pageSize: 10
  });

  // Bloquear scroll de fondo cuando el modal de recibo está abierto
  useEffect(() => {
    if (viewingReceipt) {
      setPreviousBodyOverflow(document.body.style.overflow);
      document.body.style.overflow = 'hidden';
      document.body.classList.add('modal-open');
      document.documentElement.classList.add('modal-open');
    } else {
      document.body.style.overflow = previousBodyOverflow || '';
      document.body.classList.remove('modal-open');
      document.documentElement.classList.remove('modal-open');
    }
    return () => {
      document.body.style.overflow = previousBodyOverflow || '';
      document.body.classList.remove('modal-open');
      document.documentElement.classList.remove('modal-open');
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [viewingReceipt]);

  const fetchCategories = useCallback(async () => {
    try {
      const data = await apiService.getCategories();
      setCategories(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error(t('messages.errorLoadingCategories'), error);
    }
  }, [t]);

  const fetchDishes = useCallback(async () => {
    const chefRef = chefData || chefResource;
    if (!chefRef) return;
    setDishesLoading(true);
    setDishesError(null);
    try {
      const data = await apiService.getDishesByChef(chefRef);
      setDishes(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error(error);
      setDishesError(t('chefPanel.dishes.loadingError'));
    } finally {
      setDishesLoading(false);
    }
  }, [chefData, chefResource, t]);

  const fetchSales = useCallback(
    async (statusParam, pageParam, noCache = false) => {
      const salesEndpoint = chefData || chefResource;
      if (!salesEndpoint) return;
      setSalesLoading(true);
      setSalesError(null);
      try {
        const response = await apiService.getChefSales(
          salesEndpoint,
          statusParam,
          pageParam,
          10,
          noCache
        );
        const data = Array.isArray(response.data) ? response.data : [];
        const totalPages =
          parseInt(response.headers['x-total-pages'] || '1', 10) || 1;
        const totalCount =
          parseInt(response.headers['x-total-count'] || data.length || '0', 10) ||
          0;
        const pageSize =
          parseInt(response.headers['x-page-size'] || '10', 10) || 10;


        setSales(data);
        setSalesPagination({
          totalPages,
          totalCount,
          pageSize
        });
        setStatusTotals((prev) => ({
          ...prev,
          [statusParam]: totalCount
        }));
      } catch (error) {
        console.error(error);
        setSalesError(t('chefPanel.sales.loadingError'));
        setSales([]);
      } finally {
        setSalesLoading(false);
      }
    },
    [chefResource]
  );

  useEffect(() => {
    fetchCategories();
  }, [fetchCategories]);

  useEffect(() => {
    if (activeTab === 'dishes') {
      fetchDishes();
    }
  }, [activeTab, fetchDishes]);

  const fetchSalesCounts = useCallback(async () => {
    const salesEndpoint = chefData || chefResource;
    if (!salesEndpoint) return;
    try {
      const response = await apiService.getChefSalesCounts(salesEndpoint);
      const counts = response.data || {};
      // API now returns enum names (e.g., "PENDING_CONFIRMATION") instead of codes
      setStatusTotals({
        [ORDER_STATUS_FILTER.PENDING_CONFIRMATION]: counts[ORDER_STATUS.PENDING_CONFIRMATION] || 0,
        [ORDER_STATUS_FILTER.PENDING_PAYMENT]: counts[ORDER_STATUS.PENDING_PAYMENT] || 0,
        [ORDER_STATUS_FILTER.PAYMENT_MADE]: counts[ORDER_STATUS.PAYMENT_MADE] || 0,
        [ORDER_STATUS_FILTER.REJECTED]: counts[ORDER_STATUS.REJECTED] || 0,
        [ORDER_STATUS_FILTER.READY_FOR_PICKUP]: counts[ORDER_STATUS.READY_FOR_PICKUP] || 0,
        [ORDER_STATUS_FILTER.DELIVERED]: counts[ORDER_STATUS.DELIVERED] || 0
      });
    } catch (error) {
      console.error('Error fetching sales counts:', error);
    }
  }, [chefResource, chefData]);

  useEffect(() => {
    if (activeTab === 'sales') {
      fetchSalesCounts();
      fetchSales(salesStatus, salesPage);
    }
  }, [activeTab, salesStatus, salesPage, fetchSales, fetchSalesCounts]);

  const fetchDeliveredOrders = useCallback(
    async (pageParam) => {
      const salesEndpoint = chefData || chefResource;
      if (!salesEndpoint) return;
      setDeliveredLoading(true);
      setDeliveredError(null);
      try {
        const response = await apiService.getChefSales(
          salesEndpoint,
          ORDER_STATUS_FILTER.DELIVERED,
          pageParam,
          10
        );
        const data = Array.isArray(response.data) ? response.data : [];
        const totalPages =
          parseInt(response.headers['x-total-pages'] || '1', 10) || 1;
        const totalCount =
          parseInt(response.headers['x-total-count'] || data.length || '0', 10) ||
          0;
        const pageSize =
          parseInt(response.headers['x-page-size'] || '10', 10) || 10;

        setDeliveredOrders(data);
        setDeliveredPagination({
          totalPages,
          totalCount,
          pageSize
        });
      } catch (error) {
        console.error(error);
        setDeliveredError(t('chefPanel.delivered.loadingError'));
        setDeliveredOrders([]);
      } finally {
        setDeliveredLoading(false);
      }
    },
    [chefResource, chefData]
  );

  useEffect(() => {
    if (activeTab === 'delivered') {
      fetchDeliveredOrders(deliveredPage);
    }
  }, [activeTab, deliveredPage, fetchDeliveredOrders]);

  useEffect(() => {
    const allSales = [...sales, ...deliveredOrders];
    const dishRefs = allSales
      .flatMap((sale) => (sale.items || []).map((item) => item.dish))
      .filter((dishRef) => dishRef != null);

    const dishUrisToFetch = dishRefs
      .map((dishRef) => {
        const dishUri = normalizeDishUri(getResourceUri(dishRef));
        return { dishRef, dishUri };
      })
      .filter(({ dishUri }) => dishUri && !dishNames[dishUri] && !dishFetchTracker.current[dishUri]);


    dishUrisToFetch.forEach(({ dishRef, dishUri }) => {
      if (!dishUri) {
        console.warn('ChefPanel - No dish URI available:', { dishRef });
        return;
      }

      dishFetchTracker.current[dishUri] = true;

      // Fetch dish info (browser will handle HTTP caching automatically)
      apiService.getDishById(dishRef)
        .then((dish) => {
          if (dish && dish.name) {
            setDishNames((prev) => {
              const updated = { ...prev, [dishUri]: dish.name };
              return updated;
            });
          } else {
            console.warn('ChefPanel - Dish fetched but no name:', { dishUri, dish });
          }
        })
        .catch((err) => {
          console.error('ChefPanel - Error fetching dish info:', {
            dishUri,
            dishRef,
            error: err,
            errorMessage: err?.message || err?.toString(),
            errorResponse: err?.response?.data,
            errorStatus: err?.response?.status
          });
          delete dishFetchTracker.current[dishUri];
        });
    });
  }, [sales, deliveredOrders]);

  const dishStats = useMemo(() => {
    const total = dishes.length;
    const active = dishes.filter((dish) => dish.available).length;
    const paused = dishes.filter((dish) => !dish.available).length;
    const outOfStock = dishes.filter((dish) => dish.stock === 0).length;
    const lowStock = dishes.filter(
      (dish) => dish.stock > 0 && dish.stock <= 5
    ).length;

    return { total, active, paused, outOfStock, lowStock };
  }, [dishes]);

  const filteredDishes = useMemo(() => {
    return dishes.filter((dish) => {
      const dishCategoryUri = dish.category ? getResourceUri(dish.category) : null;
      const matchesSearch = dishFilters.search
        ? dish.name?.toLowerCase().includes(dishFilters.search.toLowerCase())
        : true;

      const matchesCategory = dishFilters.category
        ? dishCategoryUri === dishFilters.category
        : true;

      const matchesStep = dishFilters.step
        ? stepToValue[dish.step] === dishFilters.step
        : true;

      let matchesAvailability = true;
      if (dishFilters.availability === 'active') {
        matchesAvailability = dish.available;
      } else if (dishFilters.availability === 'paused') {
        matchesAvailability = !dish.available;
      } else if (dishFilters.availability === 'out') {
        matchesAvailability = dish.stock === 0;
      }

      return matchesSearch && matchesCategory && matchesStep && matchesAvailability;
    });
  }, [dishes, dishFilters]);

  const dishesTotalPages = useMemo(() => {
    if (filteredDishes.length === 0) return 1;
    return Math.ceil(filteredDishes.length / DISHES_PAGE_SIZE);
  }, [filteredDishes.length]);

  const paginatedDishes = useMemo(() => {
    if (filteredDishes.length === 0) return [];
    const safePage = Math.min(dishesPage, Math.max(1, Math.ceil(filteredDishes.length / DISHES_PAGE_SIZE)));
    const startIndex = (safePage - 1) * DISHES_PAGE_SIZE;
    return filteredDishes.slice(startIndex, startIndex + DISHES_PAGE_SIZE);
  }, [filteredDishes, dishesPage]);

  const handleFilterChange = (field, value) => {
    setDishFilters((prev) => ({
      ...prev,
      [field]: value
    }));
    setDishesPage(1);
  };

  const handleStockDraftChange = (dishKey, value) => {
    if (value === '') {
      setStockDrafts((prev) => {
        const updated = { ...prev };
        delete updated[dishKey];
        return updated;
      });
      return;
    }

    const numValue = parseInt(value);
    if (/^\d+$/.test(value) && numValue >= 0) {
      setStockDrafts((prev) => ({
        ...prev,
        [dishKey]: value
      }));
    }
  };

  const handleUpdateStock = async (dish) => {
    const dishKey = getDishKey(dish);
    const draftValue = stockDrafts[dishKey];
    const newStock = draftValue !== undefined ? parseInt(draftValue, 10) : dish.stock;
    if (Number.isNaN(newStock) || newStock < 0) return;

    setUpdatingStockId(dishKey);
    try {
      await apiService.updateDishStock(dish.self || resolveDishId(dish) || dishKey, newStock);
      setDishes((prev) =>
        prev.map((item) =>
          getDishKey(item) === dishKey ? { ...item, stock: newStock } : item
        )
      );
      setStockDrafts((prev) => {
        const updated = { ...prev };
        delete updated[dishKey];
        return updated;
      });
    } catch (error) {
      console.error(error);
      setDishesError(t('chefPanel.dishes.updateStockError'));
    } finally {
      setUpdatingStockId(null);
    }
  };

  const handleViewDish = (dish) => {
    setViewingDish(dish);
  };

  const handleToggleAvailability = async (dish) => {
    const newAvailability = !dish.available;
    const dishKey = getDishKey(dish);
    setUpdatingAvailabilityId(dishKey);
    try {
      await apiService.updateDishAvailability(dish.self || resolveDishId(dish) || dishKey, newAvailability);
      setDishes((prev) =>
        prev.map((item) =>
          getDishKey(item) === dishKey ? { ...item, available: newAvailability } : item
        )
      );
    } catch (error) {
      console.error(error);
      setDishesError(t('chefPanel.dishes.updateAvailabilityError'));
    } finally {
      setUpdatingAvailabilityId(null);
    }
  };

  const handleCreateInputChange = (field, value) => {
    setCreateForm((prev) => ({
      ...prev,
      [field]: value
    }));
  };

  const handlePriceChange = (e) => {
    const inputValue = e.target.value;
    // Si está vacío, permitir que se borre
    if (inputValue === '' || inputValue === null || inputValue === undefined) {
      handleCreateInputChange('price', '');
      return;
    }
    // Remover cualquier carácter que no sea dígito
    const cleanedValue = inputValue.toString().replace(/[^0-9]/g, '');
    // Si después de limpiar hay algo, convertir a entero
    if (cleanedValue !== '') {
      const numValue = parseInt(cleanedValue, 10);
      if (!isNaN(numValue) && numValue >= 0) {
        handleCreateInputChange('price', numValue.toString());
      } else {
        handleCreateInputChange('price', '0');
      }
    } else {
      handleCreateInputChange('price', '');
    }
  };

  const handleFileChange = (file) => {
    handleCreateInputChange('image', file || null);
    if (file) {
      const reader = new FileReader();
      reader.onload = (event) => setImagePreview(event.target.result);
      reader.readAsDataURL(file);
    } else {
      setImagePreview(null);
    }
  };

  const validateCreateForm = () => {
    const errors = {};
    if (!createForm.name.trim()) errors.name = t('chefPanel.dishForm.errors.nameRequired');
    if (!createForm.description.trim()) errors.description = t('chefPanel.dishForm.errors.descriptionRequired');
    if (!createForm.category) errors.category = t('chefPanel.dishForm.errors.categoryRequired');
    if (!createForm.step) errors.step = t('chefPanel.dishForm.errors.stepRequired');
    if (!createForm.image) {
      errors.image = t('chefPanel.dishForm.errors.imageRequired');
    }

    const priceValue = parseInt(createForm.price, 10);
    if (!createForm.price || isNaN(priceValue) || priceValue <= 0 || priceValue !== parseFloat(createForm.price)) {
      errors.price = t('chefPanel.dishForm.errors.priceRequired');
    }

    const stockNum = Number(createForm.stock);
    if (createForm.stock === '' || createForm.stock === null || createForm.stock === undefined) {
      errors.stock = t('chefPanel.dishForm.errors.stockRequired');
    } else if (isNaN(stockNum) || stockNum < 0) {
      errors.stock = t('chefPanel.dishForm.errors.stockInvalid');
    }

    return errors;
  };

  // Funciones para el modal de edición
  const handleEditInputChange = (field, value) => {
    setEditForm((prev) => ({
      ...prev,
      [field]: value
    }));
  };

  const handleEditPriceChange = (e) => {
    const inputValue = e.target.value;
    if (inputValue === '' || inputValue === null || inputValue === undefined) {
      handleEditInputChange('price', '');
      return;
    }
    const cleanedValue = inputValue.toString().replace(/[^0-9]/g, '');
    if (cleanedValue !== '') {
      const numValue = parseInt(cleanedValue, 10);
      if (!isNaN(numValue) && numValue >= 0) {
        handleEditInputChange('price', numValue.toString());
      } else {
        handleEditInputChange('price', '0');
      }
    } else {
      handleEditInputChange('price', '');
    }
  };

  const handleEditFileChange = (file) => {
    handleEditInputChange('image', file || null);
    if (file) {
      const reader = new FileReader();
      reader.onload = (event) => setEditImagePreview(event.target.result);
      reader.readAsDataURL(file);
    }
  };

  const validateEditForm = () => {
    const errors = {};
    if (!editForm.name.trim()) errors.name = t('chefPanel.dishForm.errors.nameRequired');
    if (!editForm.description.trim()) errors.description = t('chefPanel.dishForm.errors.descriptionRequired');
    if (!editForm.category) errors.category = t('chefPanel.dishForm.errors.categoryRequired');
    if (!editForm.step) errors.step = t('chefPanel.dishForm.errors.stepRequired');

    const priceValue = parseInt(editForm.price, 10);
    if (!editForm.price || isNaN(priceValue) || priceValue <= 0 || priceValue !== parseFloat(editForm.price)) {
      errors.price = t('chefPanel.dishForm.errors.priceRequired');
    }

    const stockNum = Number(editForm.stock);
    if (editForm.stock === '' || editForm.stock === null || editForm.stock === undefined) {
      errors.stock = t('chefPanel.dishForm.errors.stockRequired');
    } else if (isNaN(stockNum) || stockNum < 0) {
      errors.stock = t('chefPanel.dishForm.errors.stockInvalid');
    }

    return errors;
  };

  const closeEditModal = () => {
    setShowEditModal(false);
    setEditingDish(null);
    setEditForm(initialCreateForm);
    setEditImagePreview(null);
    setEditErrors({});
  };

  // Bloquear scroll cuando el modal de edición está abierto
  useEffect(() => {
    if (showEditModal) {
      document.body.style.overflow = 'hidden';
      document.body.classList.add('modal-open');
      document.documentElement.classList.add('modal-open');
    } else if (!viewingReceipt) {
      document.body.style.overflow = '';
      document.body.classList.remove('modal-open');
      document.documentElement.classList.remove('modal-open');
    }
  }, [showEditModal, viewingReceipt]);

  const handleFormKeyDown = (e) => {
    if (e.key === 'Enter' && e.target.tagName !== 'TEXTAREA' && e.target.type !== 'submit') {
      e.preventDefault();
      const form = e.target.form;
      if (!form) return;

      const inputs = Array.from(form.querySelectorAll('input, select, textarea'));
      const currentIndex = inputs.indexOf(e.target);

      if (currentIndex < inputs.length - 1) {
        const nextInput = inputs[currentIndex + 1];
        nextInput.focus();
      }
    }
  };

  const handleEditDish = async (dish) => {
    try {
      const dishData = await apiService.getDishById(dish);

      // Mapeo de los nombres del enum Step del backend a los valores del stepOption
      const stepNameToValue = {
        [STEP.ENTRADA.name]: String(STEP.ENTRADA.code),
        [STEP.PRINCIPAL.name]: String(STEP.PRINCIPAL.code),
        [STEP.POSTRE.name]: String(STEP.POSTRE.code)
      };

      const stepValue = stepNameToValue[dishData.step] || '';

      const categoryUri = getResourceUri(dishData.category);

      setEditForm({
        name: dishData.name || '',
        description: dishData.description || '',
        category: categoryUri || '',
        step: stepValue,
        stock: dishData.stock?.toString() || '0',
        price: dishData.price?.toString() || '0',
        image: null,
        available: dishData.available !== undefined ? dishData.available : true
      });

      if (dishData.image) {
        const imageUri = getResourceUri(dishData.image);
        if (imageUri) {
          if (imageUri.startsWith('http://') || imageUri.startsWith('https://')) {
            setEditImagePreview(imageUri);
          } else {
            const apiPath = toApiPath(imageUri);
            if (apiPath) {
              const baseUrl = process.env.NODE_ENV === 'production'
                ? '/paw-2024a-03/api'
                : 'http://localhost:8081/api';
              setEditImagePreview(baseUrl + apiPath);
            }
          }
        }
      } else {
        setEditImagePreview(null);
      }

      setEditingDish(dish);
      setEditErrors({});
      setShowEditModal(true);
    } catch (error) {
      console.error('Error loading dish for editing:', error);
      setCreateFeedback({
        type: 'error',
        message: t('messages.dishLoadingError')
      });
    }
  };

  const handleEditSubmit = async (event) => {
    event.preventDefault();
    setCreateFeedback(null);
    const errors = validateEditForm();
    setEditErrors(errors);
    if (Object.keys(errors).length) return;

    let categoryId = editForm.category;
    if (categoryId) {
      if (typeof categoryId === 'string' && categoryId.includes('/categories/')) {
        const extractedId = extractIdFromUri(categoryId, 'categories');
        if (extractedId) {
          categoryId = extractedId;
        }
      }
      if (typeof categoryId !== 'number') {
        const parsed = parseInt(categoryId, 10);
        if (!isNaN(parsed)) {
          categoryId = parsed;
        }
      }
    }

    const stepNumber = parseInt(editForm.step, 10);
    if (isNaN(stepNumber)) {
      throw new Error(t('messages.invalidStep'));
    }

    const priceValue = parseInt(editForm.price, 10);
    if (isNaN(priceValue) || priceValue < 0) {
      throw new Error(t('chefPanel.dishForm.errors.priceRequired'));
    }

    const formData = new FormData();
    formData.append('name', editForm.name.trim());
    formData.append('description', editForm.description.trim());
    formData.append('category', categoryId);
    formData.append('step', stepNumber);
    formData.append('stock', editForm.stock || 0);
    formData.append('price', priceValue);
    formData.append('available', editForm.available !== undefined ? editForm.available : true);

    if (editForm.image) {
      formData.append('image', editForm.image);
    }

    setEditLoading(true);
    try {
      await apiService.updateDish(editingDish, formData);
      setCreateFeedback({
        type: 'success',
        translationKey: 'chefPanel.dishes.updateSuccess'
      });
      closeEditModal();
      fetchDishes();
    } catch (error) {
      console.error(error);
      const errorMessage = error?.response?.data?.error;
      if (errorMessage) {
        setCreateFeedback({ type: 'error', message: errorMessage });
      } else {
        setCreateFeedback({
          type: 'error',
          translationKey: 'chefPanel.dishForm.errors.updateFailed'
        });
      }
    } finally {
      setEditLoading(false);
    }
  };

  const handleCreateDish = async (event) => {
    event.preventDefault();
    setCreateFeedback(null);
    const errors = validateCreateForm();
    setCreateErrors(errors);
    if (Object.keys(errors).length) return;

    let categoryId = createForm.category;
    if (categoryId) {
      if (typeof categoryId === 'string' && categoryId.includes('/categories/')) {
        const extractedId = extractIdFromUri(categoryId, 'categories');
        if (extractedId) {
          categoryId = extractedId;
        }
      }
      if (typeof categoryId !== 'number') {
        const parsed = parseInt(categoryId, 10);
        if (!isNaN(parsed)) {
          categoryId = parsed;
        }
      }
    }

    const stepNumber = parseInt(createForm.step, 10);
    if (isNaN(stepNumber)) {
      throw new Error(t('messages.invalidStep'));
    }

    // Asegurar que el precio sea un entero
    const priceValue = parseInt(createForm.price, 10);
    if (isNaN(priceValue) || priceValue < 0) {
      throw new Error(t('chefPanel.dishForm.errors.priceRequired'));
    }

    const formData = new FormData();
    formData.append('name', createForm.name.trim());
    formData.append('description', createForm.description.trim());
    formData.append('category', categoryId);
    formData.append('step', stepNumber);
    formData.append('stock', createForm.stock || 0);
    formData.append('price', priceValue);
    formData.append('available', createForm.available !== undefined ? createForm.available : true);

    if (createForm.image) {
      formData.append('image', createForm.image);
    }

    setCreateLoading(true);
    try {
      await apiService.createDish(formData);
      setCreateFeedback({
        type: 'success',
        translationKey: 'chefPanel.dishes.createSuccess'
      });
      setCreateForm(initialCreateForm);
      setImagePreview(null);
      setCreateErrors({});
      setActiveTab('dishes');
      fetchDishes();
    } catch (error) {
      console.error(error);
      const errorMessage = error?.response?.data?.error;
      if (errorMessage) {
        setCreateFeedback({ type: 'error', message: errorMessage });
      } else {
        setCreateFeedback({
          type: 'error',
          translationKey: 'chefPanel.dishForm.errors.createFailed'
        });
      }
    } finally {
      setCreateLoading(false);
    }
  };

  const handleSalesStatusChange = (statusId) => {
    setSalesStatus(statusId);
    setSalesPage(1);
  };

  const handleChangeSalesPage = (direction) => {
    setSalesPage((prev) => {
      if (direction === 'prev') {
        return Math.max(1, prev - 1);
      }
      if (direction === 'next') {
        return Math.min(salesPagination.totalPages, prev + 1);
      }
      return prev;
    });
  };

  const setOrderActionState = (orderKey, actionOrNull) => {
    setOrderActionLoading((prev) => ({
      ...prev,
      [orderKey]: actionOrNull
    }));
  };

  const handleUpdateOrderStatus = async (orderId, newStatus) => {
    const actionKey = orderId || 'unknown-order';
    setOrderActionState(actionKey, newStatus);
    try {
      await apiService.updateOrderStatus(orderId, newStatus);
      // Forzar recarga sin cache para reflejar inmediatamente el nuevo estado
      fetchSales(salesStatus, salesPage, true);
      fetchSalesCounts();
    } catch (error) {
      console.error('Error actualizando estado del pedido:', error);
      setSalesError(t('chefPanel.sales.actions.updateFailed'));
    } finally {
      setOrderActionState(actionKey, null);
    }
  };

  const handleRejectPayment = async (orderId) => {
    const actionKey = orderId || 'unknown-order';
    setOrderActionState(actionKey, PAYMENT_ACTION.REJECT_PAYMENT);
    try {
      await apiService.rejectPayment(orderId);
      fetchSales(salesStatus, salesPage, true);
      fetchSalesCounts();
    } catch (error) {
      console.error('Error rechazando el pago:', error);
      setSalesError(t('chefPanel.sales.actions.rejectFailed'));
    } finally {
      setOrderActionState(actionKey, null);
    }
  };

  const buildImageUrl = (imageResource) => {
    if (!imageResource) return null;
    try {
      const imageStr = typeof imageResource === 'string' ? imageResource : imageResource.toString();
      if (!imageStr) return null;
      if (imageStr.startsWith('http://') || imageStr.startsWith('https://')) return imageStr;
      // if it's an API resource, convert to api path and prefix with API_BASE
      const apiPath = toApiPath(imageStr) || imageStr;
      const normalizedBase = API_BASE.replace(/\/+$/, '');
      if (apiPath.startsWith('/')) {
        return normalizedBase + apiPath;
      }
      // fallback: return as-is
      return apiPath;
    } catch (err) {
      console.error('Error building image url:', err);
      return null;
    }
  };

  const getCategoryClass = (categoryId) => {
    if (!categoryId && categoryId !== 0) return 'category-neutral';
    const index = Math.abs(parseInt(categoryId, 10)) % categoryColorClasses.length;
    return categoryColorClasses[index] || 'category-neutral';
  };

  const renderDishesTab = () => (
    <div className="panel-section">
      <div className="panel-section-header">
        <div>
          <h2>{t('chefPanel.dishes.myDishes')}</h2>
          <p>{t('chefPanel.dishes.subtitle')}</p>
        </div>
        <button className="panel-button" onClick={() => setActiveTab('create')}>
          <Plus size={16} /> {t('chefPanel.dishes.createNew')}
        </button>
      </div>

      <div className="metrics-grid">
        <div className="metric-card">
          <span className="metric-label">{t('chefPanel.stats.totalDishes')}</span>
          <span className="metric-value">{dishStats.total}</span>
        </div>
        <div className="metric-card">
          <span className="metric-label">{t('chefPanel.stats.active')}</span>
          <span className="metric-value success">{dishStats.active}</span>
        </div>
        <div className="metric-card">
          <span className="metric-label">{t('chefPanel.stats.paused')}</span>
          <span className="metric-value warning">{dishStats.paused}</span>
        </div>
        <div className="metric-card">
          <span className="metric-label">{t('chefPanel.stats.outOfStock')}</span>
          <span className="metric-value danger">{dishStats.outOfStock}</span>
        </div>
        <div className="metric-card">
          <span className="metric-label">{t('chefPanel.stats.lowStock')}</span>
          <span className="metric-value info">{dishStats.lowStock}</span>
        </div>
      </div>

      <div className="filters-card">
        <div className="filters-row search-row">
          <div className="filter-control search-control">
            <label htmlFor="dish-search">{t('common.search')}</label>
            <div className="search-input-wrapper">
              <Search size={18} className="search-icon" aria-hidden="true" />
              <input
                className="search-field"
                id="dish-search"
                type="text"
                value={dishFilters.search}
                onChange={(e) => handleFilterChange('search', e.target.value)}
                aria-label={t('chefPanel.dishes.filters.searchHint')}
              />
              {dishFilters.search && (
                <button
                  type="button"
                  className="clear-search"
                  onClick={() => handleFilterChange('search', '')}
                  aria-label={t('common.clear')}
                >
                  <X size={16} />
                </button>
              )}
            </div>
            <span className="field-hint">{t('chefPanel.dishes.filterHint')}</span>
          </div>
        </div>
        <div className="filters-row filters-grid">
          <div className="filter-control">
            <label>{t('chefPanel.dishes.filters.category')}</label>
            <select
              value={dishFilters.category}
              onChange={(e) => handleFilterChange('category', e.target.value)}
            >
              <option value="">{t('chefPanel.dishes.filters.allCategories')}</option>
              {categories.map((category, idx) => {
                const categoryUri = getResourceUri(category);
                const value = categoryUri || idx;
                const label = translateCategory(category.name, t);
                return (
                  <option key={categoryUri || idx} value={value}>
                    {label}
                  </option>
                );
              })}
            </select>
          </div>
          <div className="filter-control">
            <label>{t('chefPanel.dishes.filters.step')}</label>
            <select
              value={dishFilters.step}
              onChange={(e) => handleFilterChange('step', e.target.value)}
            >
              <option value="">{t('chefPanel.dishes.filters.allSteps')}</option>
              {stepOptions.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
          </div>
          <div className="filter-control">
            <label>{t('chefPanel.dishes.filters.status')}</label>
            <select
              value={dishFilters.availability}
              onChange={(e) => handleFilterChange('availability', e.target.value)}
            >
              {availabilityFilters.map((filter) => (
                <option key={filter.value} value={filter.value}>
                  {filter.label}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      <div className="panel-table-wrapper">
        {dishesLoading ? (
          <div className="panel-loader">{t('common.loading')}</div>
        ) : dishesError ? (
          <div className="panel-error">{dishesError}</div>
        ) : filteredDishes.length === 0 ? (
          <div className="panel-empty">
            <p>{t('chefPanel.dishes.noResults')}</p>
            <button
              className="panel-button ghost"
              onClick={() =>
                setDishFilters({
                  search: '',
                  category: '',
                  step: '',
                  availability: 'all'
                }) || setDishesPage(1)
              }
            >
              {t('chefPanel.dishes.clearFilters')}
            </button>
          </div>
        ) : (
          <>
          <table className="panel-table">
          <thead>
              <tr>
                <th>{t('chefPanel.table.dish')}</th>
                <th>{t('chefPanel.table.categoryAndStep')}</th>
                <th>{t('chefPanel.table.price')}</th>
                <th>{t('chefPanel.table.stock')}</th>
                <th>{t('chefPanel.table.status')}</th>
              </tr>
            </thead>
            <tbody>
              {paginatedDishes.map((dish, idx) => {
                const dishKey = getDishKey(dish) || idx;
                const dishCategoryId =
                  dish.categoryId ||
                  (dish.category ? getCategoryIdFromEntity(dish.category) : null);
                const categoryMatch = dish.category
                  ? categories.find(
                    (cat) => getResourceUri(cat) === getResourceUri(dish.category)
                  )
                  : null;
                const categoryLabel = dish.categoryName
                  ? translateCategory(dish.categoryName, t)
                  : categoryMatch
                    ? translateCategory(categoryMatch.name, t)
                    : t('chefPanel.dishes.table.noCategory');
                const stepValue = dish.step ? stepToValue[dish.step] : null;
                const translatedStep = stepValue
                  ? stepOptions.find((opt) => opt.value === stepValue)?.label || dish.step
                  : dish.step;
                const draftValue = stockDrafts[dishKey];
                const displayStock = draftValue !== undefined ? draftValue : dish.stock;
                const isUpdatingStock = updatingStockId === dishKey;
                const isUpdatingAvailability = updatingAvailabilityId === dishKey;

                return (
                  <tr key={dishKey}>
                    <td>
                      <div
                        className="dish-info-cell"
                        onClick={() => handleViewDish(dish)}
                        style={{ cursor: 'pointer' }}
                      >
                        <img
                          src={dish.image || '/media/plato.png'}
                          alt={dish.name}
                          onError={(e) => {
                            e.target.src = '/media/plato.png';
                          }}
                        />
                        <div>
                          <strong>{dish.name}</strong>
                          <p>{dish.description}</p>
                        </div>
                      </div>
                    </td>
                    <td>
                      <div className="tag-stack">
                        {dish.step && (
                          <span className={`tag step ${stepColorClasses[dish.step] || 'step-default'}`}>
                            {translatedStep}
                          </span>
                        )}
                        <span className={`tag category ${getCategoryClass(dishCategoryId)}`}>
                          {categoryLabel}
                        </span>
                      </div>
                    </td>
                    <td>{formatCurrency(dish.price)}</td>
                    <td>
                      <div className="stock-editor">
                        <input
                          type="number"
                          min="0"
                          value={displayStock}
                          onChange={(e) =>
                            handleStockDraftChange(dishKey, e.target.value)
                          }
                          onKeyDown={(e) => {
                            if (e.key === '-' || e.key === 'e' || e.key === 'E' || e.key === '+') {
                              e.preventDefault();
                            }
                          }}
                          onBlur={(e) => {
                            const value = parseInt(e.target.value);
                            if (isNaN(value) || value < 0) {
                              handleStockDraftChange(dishKey, String(dish.stock));
                            }
                          }}
                        />
                        <button
                          className={
                            draftValue !== undefined &&
                              String(draftValue) !== String(dish.stock)
                              ? 'panel-button'
                              : 'panel-button secondary'
                          }
                          onClick={() => handleUpdateStock(dish)}
                          disabled={
                            isUpdatingStock ||
                            draftValue === undefined ||
                            String(draftValue) === String(dish.stock)
                          }
                        >
                          {isUpdatingStock ? t('chefPanel.dishes.saving') : t('chefPanel.dishes.update')}
                        </button>
                      </div>
                    </td>
                    <td>
                        <div className="status-cell">
                        <span
                          className={`status-badge ${dish.available ? 'success' : 'warning'
                            }`}
                        >
                          {dish.available ? t('chefPanel.dishes.published') : t('chefPanel.dishes.paused')}
                        </span>
                        <div className="status-actions">
                          <button
                            className="panel-button ghost action-button"
                            onClick={() => handleEditDish(dish)}
                            title={t('chefPanel.dishes.edit')}
                          >
                            {t('chefPanel.dishes.edit')}
                          </button>
                          <button
                            className="panel-button ghost action-button"
                            onClick={() => handleToggleAvailability(dish)}
                            disabled={isUpdatingAvailability}
                          >
                            {isUpdatingAvailability
                              ? t('chefPanel.dishes.table.updating_status')
                              : dish.available
                                ? t('chefPanel.dishes.pause')
                                : t('chefPanel.dishes.table.publish')}
                          </button>
                        </div>
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>

          {filteredDishes.length > 0 && (
            <div className="panel-pagination">
              <button
                className="panel-button ghost"
                disabled={dishesPage === 1}
                onClick={() => setDishesPage(prev => Math.max(1, prev - 1))}
              >
                <ArrowLeft size={16} /> {t('common.previous')}
              </button>
              <span>
                {t('common.page')} {dishesPage} {t('common.of')} {dishesTotalPages}
              </span>
              <button
                className="panel-button ghost"
                disabled={dishesPage === dishesTotalPages}
                onClick={() => setDishesPage(prev => Math.min(dishesTotalPages, prev + 1))}
              >
                {t('common.next')} <ArrowRight size={16} />
              </button>
            </div>
          )}
          </>
        )}
      </div>
    </div>
  );

  const renderCreateTab = () => (
    <div className="panel-section panel-form-section">
      <div className="panel-section-header">
        <div>
          <h2>{t('chefPanel.dishes.createNew')}</h2>
          <p>{t('chefPanel.dishes.createSubtitle')}</p>
        </div>
        <button className="panel-button ghost" onClick={() => setActiveTab('dishes')}>
          <ArrowLeft size={16} /> {t('chefPanel.dishes.backToList')}
        </button>
      </div>


      <form className="create-dish-form" onSubmit={handleCreateDish} onKeyDown={handleFormKeyDown}>
        <div className="form-row multi compact">
          <div className="form-field name-field">
            <label>{t('chefPanel.dishForm.name')}</label>
            <input
              type="text"
              value={createForm.name}
              onChange={(e) => handleCreateInputChange('name', e.target.value)}
            />
            {createErrors.name && <span className="field-error">{createErrors.name}</span>}
          </div>
          <div className="form-field price-field">
            <label>{t('chefPanel.dishForm.price')}</label>
            <input
              type="number"
              min="0"
              step="1"
              value={createForm.price}
              onChange={handlePriceChange}
              onKeyDown={(e) => {
                if (e.key === '-' || e.key === 'e' || e.key === 'E' || e.key === '.' || e.key === ',' || e.key === '+') {
                  e.preventDefault();
                }
              }}
              onBlur={(e) => {
                const value = parseInt(e.target.value, 10);
                if (isNaN(value) || value < 0 || e.target.value === '') {
                  handleCreateInputChange('price', '0');
                } else {
                  handleCreateInputChange('price', value.toString());
                }
              }}
            />
            {createErrors.price && <span className="field-error">{createErrors.price}</span>}
          </div>
        </div>

        <div className="form-row multi">
          <div className="form-field">
            <label>{t('chefPanel.dishForm.stock')}</label>
            <input
              type="number"
              min="0"
              value={createForm.stock}
              onChange={(e) => handleCreateInputChange('stock', e.target.value)}
              onKeyDown={(e) => {
                if (e.key === '-' || e.key === 'e' || e.key === 'E' || e.key === '+' || e.key === '.') {
                  e.preventDefault();
                }
              }}
              onBlur={(e) => {
                const value = parseInt(e.target.value);
                if (isNaN(value) || value < 0) {
                  handleCreateInputChange('stock', '0');
                }
              }}
            />
            {createErrors.stock && <span className="field-error">{createErrors.stock}</span>}
          </div>
          <div className="form-field">
            <label>{t('chefPanel.dishForm.category')}</label>
            <select
              value={createForm.category}
              onChange={(e) => handleCreateInputChange('category', e.target.value)}
            >
              <option value="">{t('chefPanel.dishForm.selectCategory')}</option>
              {categories.map((category, idx) => {
                const categoryUri = getResourceUri(category);
                const value = categoryUri || idx;
                return (
                  <option key={categoryUri || idx} value={value}>
                    {translateCategory(category.name, t)}
                  </option>
                );
              })}
            </select>
            {createErrors.category && (
              <span className="field-error">{createErrors.category}</span>
            )}
          </div>
          <div className="form-field">
            <label>{t('chefPanel.dishForm.step')}</label>
            <select
              value={createForm.step}
              onChange={(e) => handleCreateInputChange('step', e.target.value)}
            >
              <option value="">{t('chefPanel.dishForm.selectOption')}</option>
              {stepOptions.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
            {createErrors.step && (
              <span className="field-error">{createErrors.step}</span>
            )}
          </div>
        </div>

        <div className="form-row single">
          <div className="form-field full-width">
            <label>{t('chefPanel.dishForm.description')}</label>
            <textarea
              value={createForm.description}
              onChange={(e) => handleCreateInputChange('description', e.target.value)}
              rows={4}
            />
            {createErrors.description && (
              <span className="field-error">{createErrors.description}</span>
            )}
          </div>
        </div>

        <div className="form-row image-row">
          <div className="form-field">
            <label>{t('chefPanel.dishForm.image')} <span className="required">*</span></label>
            <input
              type="file"
              accept="image/*"
              ref={fileInputRef}
              className="file-input-hidden"
              onChange={(e) => handleFileChange(e.target.files?.[0] || null)}
            />
            <span className="field-hint">
              {t('chefPanel.dishForm.imageHint')}
            </span>
            {createErrors.image && (
              <span className="field-error">{createErrors.image}</span>
            )}
          </div>
          <div className={`image-preview ${imagePreview ? '' : 'empty'}`}>
            <div className="image-preview-header">
              <span>{t('chefPanel.dishForm.preview')}</span>
            </div>
            {imagePreview ? (
              <CachedImage src={imagePreview} alt={t('messages.dishImagePreview')} />
            ) : (
              <div className="image-placeholder">{t('chefPanel.dishForm.noImage')}</div>
            )}
            <button
              type="button"
              className="panel-button secondary image-upload-trigger"
              onClick={() => fileInputRef.current?.click()}
            >
              {imagePreview ? t('chefPanel.dishForm.changeImage') : t('chefPanel.dishForm.selectImage')}
            </button>
          </div>
        </div>

        <div className="form-actions">
          <button
            type="submit"
            className="panel-button"
            disabled={createLoading}
          >
            {createLoading ? t('chefPanel.dishes.saving') : t('chefPanel.dishes.publish')}
          </button>
        </div>
      </form>
    </div>
  );

  const renderSalesTab = () => (
    <div className="panel-section">
      <div className="panel-section-header">
        <div>
          <h2>{t('chefPanel.sales.title')}</h2>
          <p>{t('chefPanel.sales.subtitle')}</p>
        </div>
        <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
          <div className="sales-summary">
            <span>{t('chefPanel.sales.totalOrders', { count: salesPagination.totalCount })}</span>
            <span>
              {t('common.page')} {salesPage} {t('common.of')} {salesPagination.totalPages}
            </span>
          </div>
          <button className="panel-button" onClick={() => setActiveTab('delivered')}>
            <ClipboardList size={16} /> {t('chefPanel.orders.viewDelivered')}
            {statusTotals[ORDER_STATUS_FILTER.DELIVERED] !== undefined && (
              <span> ({statusTotals[ORDER_STATUS_FILTER.DELIVERED]})</span>
            )}
          </button>
        </div>
      </div>

      <div className="sales-status-tabs">
        {saleStatusOptions.map((status) => {
          const isActive = salesStatus === status.id;
          const totalForStatus = statusTotals[status.id];
          return (
            <button
              key={status.id}
              className={`status-tab ${isActive ? 'active' : ''}`}
              onClick={() => handleSalesStatusChange(status.id)}
            >
              <span className="status-tab-icon">{status.icon}</span>
              <span className="status-tab-title">{status.label}</span>
              <span className="status-tab-count">
                {totalForStatus === undefined ? '—' : totalForStatus}
              </span>
            </button>
          );
        })}
      </div>

      <div className="panel-table-wrapper">
        {salesLoading ? (
          <div className="panel-loader">{t('chefPanel.sales.loading')}</div>
        ) : salesError ? (
          <div className="panel-error">{salesError}</div>
        ) : sales.length === 0 ? (
          <div className="panel-empty">
            <p>{t('chefPanel.sales.noOrders')}</p>
          </div>
        ) : (
          <table className="panel-table sales-table">
            <thead>
              <tr>
                <th>{t('chefPanel.sales.table.order')}</th>
                <th>{t('chefPanel.sales.table.dateTime')}</th>
                <th>{t('chefPanel.sales.table.status')}</th>
                <th>{t('chefPanel.sales.table.payment')}</th>
                <th>{t('chefPanel.sales.table.actions')}</th>
              </tr>
            </thead>
            <tbody>
              {sales.map((sale, idx) => {
                const saleKey = getSaleKey(sale) || idx;
                const orderUri = getSaleOrderUri(sale);
                const orderNumber = getSaleOrderNumber(sale) || '—';
                const actionKey = orderUri || saleKey;
                const loadingAction = orderActionLoading[actionKey];
                const isAnyLoading = !!loadingAction;

                return (
                  <tr key={saleKey}>
                    <td>
                      <strong>{t('chefPanel.sales.orderNumber', { number: orderNumber })}</strong>
                      <ul className="sale-items">
                        {sale.items?.length
                          ? sale.items.map((item, index) => {
                            const dishUri = normalizeDishUri(getResourceUri(item.dish));
                            const dishName = item.dishName || (dishUri ? dishNames[dishUri] : null);

                            if (!dishName && dishUri && dishFetchTracker.current[dishUri]) {
                            }
                            return (
                              <li key={`${saleKey}-${index}`}>
                                {dishName || `${t('messages.dishNumber')}${resolveDishId(item.dish) || '—'}`} · {item.quantity} {item.quantity === 1 ? t('messages.portion') : t('messages.portions')}
                              </li>
                            );
                          })
                          : <li>{t('messages.noDetailsAvailable')}</li>}
                      </ul>
                    </td>
                    <td>{formatDateTime(sale.date, locale)}</td>
                    <td>
                      <span
                        className={`status-badge ${statusBadgeClass[getOrderStatus(sale.status)] || 'neutral'
                          }`}
                      >
                        {statusLabels[getOrderStatus(sale.status)] || getOrderStatus(sale.status) || t('chefPanel.sales.noStatus')}
                      </span>
                    </td>
                    <td>
                      <div className="payment-status">
                        {sale.paymentMethod ? (
                          <span className={`status-badge ${getPaymentMethodBadgeClass(sale.paymentMethod)}`}>
                            {getPaymentMethodLabel(sale.paymentMethod)}
                          </span>
                        ) : (
                          <span className="status-badge neutral">—</span>
                        )}

                        {sale.paymentImage ? (() => {
                          const imgUrl = buildImageUrl(sale.paymentImage);
                          if (!imgUrl) return null;
                          return (
                            <div style={{ marginTop: '8px' }}>
                              <img
                                src={imgUrl}
                                alt="Comprobante"
                                className="payment-thumbnail"
                                onClick={() => setViewingReceipt(imgUrl)}
                                title={t('chefPanel.sales.actions.viewReceipt')}
                              />
                            </div>
                          );
                        })() : null}
                      </div>
                    </td>
                    <td>
                      <div className="actions-column sales-actions">
                        {(() => {
                          const orderStatus = getOrderStatus(sale.status);
                          return (
                            <>
                              {(orderStatus === ORDER_STATUS.PENDING_CONFIRMATION || salesStatus === ORDER_STATUS_FILTER.PENDING_CONFIRMATION) && (
                                <>
                                  <button
                                    className="panel-button secondary"
                                    onClick={() => handleUpdateOrderStatus(actionKey, ORDER_STATUS.PENDING_PAYMENT)}
                                    disabled={isAnyLoading}
                                  >
                                    {loadingAction === ORDER_STATUS.PENDING_PAYMENT ? t('orders.processing') : t('chefPanel.sales.actions.accept')}
                                  </button>
                                  <button
                                    className="panel-button secondary"
                                    onClick={() => handleUpdateOrderStatus(actionKey, ORDER_STATUS.REJECTED)}
                                    disabled={isAnyLoading}
                                  >
                                    {loadingAction === ORDER_STATUS.REJECTED ? t('orders.processing') : t('chefPanel.sales.actions.reject')}
                                  </button>
                                </>
                              )}
                              {orderStatus === ORDER_STATUS.PENDING_PAYMENT && (
                                <>
                                  {sale.paymentImage ? (
                                    <>
                                      <button
                                        type="button"
                                        className="panel-button secondary"
                                        onClick={() => {
                                          const imageUrl = typeof sale.paymentImage === 'string'
                                            ? sale.paymentImage
                                            : sale.paymentImage?.toString() || '';
                                          setViewingReceipt(imageUrl);
                                        }}
                                        disabled={isAnyLoading}
                                      >
                                        {t('chefPanel.sales.actions.viewReceipt')}
                                      </button>
                                      <button
                                        className="panel-button secondary"
                                        onClick={() => handleUpdateOrderStatus(actionKey, ORDER_STATUS.PAYMENT_MADE)}
                                        disabled={isAnyLoading}
                                      >
                                        {loadingAction === ORDER_STATUS.PAYMENT_MADE ? t('orders.processing') : t('chefPanel.sales.actions.acceptPayment')}
                                      </button>
                                      <button
                                        className="panel-button secondary"
                                        onClick={() => handleRejectPayment(actionKey)}
                                        disabled={isAnyLoading}
                                      >
                                        {loadingAction === PAYMENT_ACTION.REJECT_PAYMENT ? t('orders.processing') : t('chefPanel.sales.actions.rejectPayment')}
                                      </button>
                                    </>
                                  ) : (
                                    <span className="waiting-receipt-message">
                                      <Clock size={14} className="inline-icon" /> {t('chefPanel.sales.actions.waitingReceipt')}
                                    </span>
                                  )}
                                </>
                              )}
                              {orderStatus === ORDER_STATUS.PAYMENT_MADE && (
                                <>
                                  <button
                                    className="panel-button secondary"
                                    onClick={() => handleUpdateOrderStatus(actionKey, ORDER_STATUS.READY_FOR_PICKUP)}
                                    disabled={isAnyLoading}
                                  >
                                    {loadingAction === ORDER_STATUS.READY_FOR_PICKUP ? t('orders.processing') : t('chefPanel.sales.actions.markReady')}
                                  </button>
                                </>
                              )}
                              {orderStatus === ORDER_STATUS.READY_FOR_PICKUP && (
                                <>
                                  <button
                                    className="panel-button secondary"
                                    onClick={() => handleUpdateOrderStatus(actionKey, ORDER_STATUS.DELIVERED)}
                                    disabled={isAnyLoading}
                                  >
                                    {loadingAction === ORDER_STATUS.DELIVERED ? t('orders.processing') : t('chefPanel.sales.actions.delivered')}
                                  </button>
                                </>
                              )}
                            </>
                          );
                        })()}
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </div>

      {sales.length > 0 && (
        <div className="panel-pagination">
          <button
            className="panel-button ghost"
            disabled={salesPage === 1}
            onClick={() => handleChangeSalesPage('prev')}
          >
            <ArrowLeft size={16} /> {t('common.previous')}
          </button>
          <span>
            {t('common.page')} {salesPage} {t('common.of')} {salesPagination.totalPages}
          </span>
          <button
            className="panel-button ghost"
            disabled={salesPage === salesPagination.totalPages}
            onClick={() => handleChangeSalesPage('next')}
          >
            {t('common.next')} <ArrowRight size={16} />
          </button>
        </div>
      )}
    </div>
  );

  const renderDeliveredTab = () => (
    <div className="panel-section">
      <div className="panel-section-header">
        <div>
          <h2>{t('chefPanel.orders.delivered')}</h2>
          <p>{t('chefPanel.orders.deliveredSubtitle')}</p>
        </div>
        <button className="panel-button ghost" onClick={() => setActiveTab('sales')}>
          <ArrowLeft size={16} /> {t('chefPanel.delivered.backToSales')}
        </button>
      </div>

      <div className="panel-table-wrapper">
        {deliveredLoading ? (
          <div className="panel-loader">{t('common.loading')}...</div>
        ) : deliveredError ? (
          <div className="panel-error">{deliveredError}</div>
        ) : deliveredOrders.length === 0 ? (
          <div className="panel-empty">
            <p>{t('chefPanel.orders.noDelivered')}</p>
          </div>
        ) : (
          <table className="panel-table sales-table">
            <thead>
              <tr>
                <th>{t('chefPanel.sales.table.order')}</th>
                <th>{t('chefPanel.sales.table.dateTime')}</th>
                <th>{t('chefPanel.sales.table.status')}</th>
                <th>{t('chefPanel.sales.table.payment')}</th>
              </tr>
            </thead>
            <tbody>
              {deliveredOrders.map((sale, idx) => {
                const saleKey = getSaleKey(sale) || idx;
                const orderNumber = getSaleOrderNumber(sale) || '—';
                return (
                  <tr key={saleKey}>
                    <td>
                      <strong>{t('chefPanel.sales.orderNumber', { number: orderNumber })}</strong>
                      <ul className="sale-items">
                        {sale.items?.length
                          ? sale.items.map((item, index) => {
                            const dishUri = normalizeDishUri(getResourceUri(item.dish));
                            const dishName = item.dishName || (dishUri ? dishNames[dishUri] : null);
                            return (
                              <li key={`${saleKey}-${index}`}>
                                {dishName || `${t('messages.dishNumber')}${resolveDishId(item.dish) || '—'}`} · {item.quantity} {item.quantity === 1 ? t('messages.portion') : t('messages.portions')}
                              </li>
                            );
                          })
                          : <li>{t('messages.noDetailsAvailable')}</li>}
                      </ul>
                    </td>
                    <td>{formatDateTime(sale.date, locale)}</td>
                    <td>
                      <span
                        className={`status-badge ${statusBadgeClass[getOrderStatus(sale.status)] || 'neutral'
                          }`}
                      >
                        {statusLabels[getOrderStatus(sale.status)] || getOrderStatus(sale.status) || t('chefPanel.sales.noStatus')}
                      </span>
                    </td>
                    <td>
                      <div className="payment-status">
                        {sale.paymentMethod ? (
                          <span className={`status-badge ${getPaymentMethodBadgeClass(sale.paymentMethod)}`}>
                            {getPaymentMethodLabel(sale.paymentMethod)}
                          </span>
                        ) : (
                          <span className="status-badge neutral">—</span>
                        )}
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </div>

      {deliveredOrders.length > 0 && (
        <div className="panel-pagination">
          <button
            className="panel-button ghost"
            disabled={deliveredPage === 1}
            onClick={() => setDeliveredPage(prev => Math.max(1, prev - 1))}
          >
            <ArrowLeft size={16} /> {t('common.previous')}
          </button>
          <span>
            {t('common.page')} {deliveredPage} {t('common.of')} {deliveredPagination.totalPages}
          </span>
          <button
            className="panel-button ghost"
            disabled={deliveredPage === deliveredPagination.totalPages}
            onClick={() => setDeliveredPage(prev => Math.min(deliveredPagination.totalPages, prev + 1))}
          >
            {t('common.next')} <ArrowRight size={16} />
          </button>
        </div>
      )}
    </div>
  );

  if (!chefResource) {
    return (
      <div className="chef-panel-wrapper">
        <div className="chef-panel-container">
          <div className="chef-panel-header">
            <h1><ChefHat size={32} className="inline-icon" /> {t('chefPanel.title')}</h1>
            <p>
              {t('chefPanel.needsRegistration')}
            </p>
            <button
              className="panel-button"
              onClick={() => (window.location.hash = '#/become-chef')}
            >
              {t('chefPanel.registerAsChef')}
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <>
      {viewingReceipt && (
        <div className="receipt-modal-overlay" onClick={() => setViewingReceipt(null)}>
          <div className="receipt-modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="receipt-modal-header">
              <h3>{t('chefPanel.sales.actions.receipt')}</h3>
              <button
                className="receipt-modal-close"
                onClick={() => setViewingReceipt(null)}
                aria-label={t('common.close')}
              >
                <X size={24} />
              </button>
            </div>
            <div className="receipt-modal-body">
              <CachedImage src={viewingReceipt} alt={t('messages.paymentReceiptImage')} />
            </div>
          </div>
        </div>
      )}

      {viewingDish && (
        <div className="edit-dish-modal-overlay" onClick={() => setViewingDish(null)}>
          <div className="edit-dish-modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="edit-dish-modal-header">
              <div>
                <h2>{viewingDish.name}</h2>
                {viewingDish.step && (
                  <p>{viewingDish.step}</p>
                )}
              </div>
              <button
                className="edit-dish-modal-close"
                onClick={() => setViewingDish(null)}
                aria-label={t('common.close')}
              >
                <X size={24} />
              </button>
            </div>
            <div className="edit-dish-modal-body">
              <div className="dish-detail-header">
                <div className="dish-detail-image">
                  <CachedImage
                    src={buildImageUrl(viewingDish.image || viewingDish.imageUrl || viewingDish.imageUri)}
                    alt={viewingDish.name}
                  />
                </div>
                <div className="dish-detail-main">
                  <p>{viewingDish.description}</p>
                  <p><strong>{t('chefPanel.table.price')}:</strong> {formatCurrency(viewingDish.price)}</p>
                  <p><strong>{t('chefPanel.table.stock')}:</strong> {viewingDish.stock}</p>
                  {viewingDish.step && (
                    <p><strong>{t('chefPanel.dishes.filters.step')}:</strong> {viewingDish.step}</p>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>
      )}

      {showEditModal && (
        <div className="edit-dish-modal-overlay">
          <div className="edit-dish-modal-content">
            <div className="edit-dish-modal-header">
              <div>
                <h2>{t('chefPanel.dishes.editNew')}</h2>
                <p>{t('chefPanel.dishes.editSubtitle')}</p>
              </div>
              <button
                className="edit-dish-modal-close"
                onClick={closeEditModal}
                aria-label={t('common.close')}
              >
                <X size={24} />
              </button>
            </div>
            <div className="edit-dish-modal-body">
              <form className="create-dish-form" onSubmit={handleEditSubmit} onKeyDown={handleFormKeyDown}>
                <div className="form-row multi compact">
                  <div className="form-field name-field">
                    <label>{t('chefPanel.dishForm.name')}</label>
                    <input
                      type="text"
                      value={editForm.name}
                      onChange={(e) => handleEditInputChange('name', e.target.value)}
                    />
                    {editErrors.name && <span className="field-error">{editErrors.name}</span>}
                  </div>
                  <div className="form-field price-field">
                    <label>{t('chefPanel.dishForm.price')}</label>
                    <input
                      type="number"
                      min="0"
                      step="1"
                      value={editForm.price}
                      onChange={handleEditPriceChange}
                      onKeyDown={(e) => {
                        if (e.key === '-' || e.key === 'e' || e.key === 'E' || e.key === '.' || e.key === ',' || e.key === '+') {
                          e.preventDefault();
                        }
                      }}
                      onBlur={(e) => {
                        const value = parseInt(e.target.value, 10);
                        if (isNaN(value) || value < 0 || e.target.value === '') {
                          handleEditInputChange('price', '0');
                        } else {
                          handleEditInputChange('price', value.toString());
                        }
                      }}
                    />
                    {editErrors.price && <span className="field-error">{editErrors.price}</span>}
                  </div>
                </div>

                <div className="form-row multi">
                  <div className="form-field">
                    <label>{t('chefPanel.dishForm.stock')}</label>
                    <input
                      type="number"
                      min="0"
                      value={editForm.stock}
                      onChange={(e) => handleEditInputChange('stock', e.target.value)}
                      onKeyDown={(e) => {
                        if (e.key === '-' || e.key === 'e' || e.key === 'E' || e.key === '+' || e.key === '.') {
                          e.preventDefault();
                        }
                      }}
                      onBlur={(e) => {
                        const value = parseInt(e.target.value);
                        if (isNaN(value) || value < 0) {
                          handleEditInputChange('stock', '0');
                        }
                      }}
                    />
                    {editErrors.stock && <span className="field-error">{editErrors.stock}</span>}
                  </div>
                  <div className="form-field">
                    <label>{t('chefPanel.dishForm.category')}</label>
                    <select
                      value={editForm.category}
                      onChange={(e) => handleEditInputChange('category', e.target.value)}
                    >
                      <option value="">{t('chefPanel.dishForm.selectCategory')}</option>
                      {categories.map((category, idx) => {
                        const categoryUri = getResourceUri(category);
                        const value = categoryUri || idx;
                        return (
                          <option key={categoryUri || idx} value={value}>
                            {translateCategory(category.name, t)}
                          </option>
                        );
                      })}
                    </select>
                    {editErrors.category && (
                      <span className="field-error">{editErrors.category}</span>
                    )}
                  </div>
                  <div className="form-field">
                    <label>{t('chefPanel.dishForm.step')}</label>
                    <select
                      value={editForm.step}
                      onChange={(e) => handleEditInputChange('step', e.target.value)}
                    >
                      <option value="">{t('chefPanel.dishForm.selectOption')}</option>
                      {stepOptions.map((option) => (
                        <option key={option.value} value={option.value}>
                          {option.label}
                        </option>
                      ))}
                    </select>
                    {editErrors.step && (
                      <span className="field-error">{editErrors.step}</span>
                    )}
                  </div>
                </div>

                <div className="form-row single">
                  <div className="form-field full-width">
                    <label>{t('chefPanel.dishForm.description')}</label>
                    <textarea
                      value={editForm.description}
                      onChange={(e) => handleEditInputChange('description', e.target.value)}
                      rows={2}
                    />
                    {editErrors.description && (
                      <span className="field-error">{editErrors.description}</span>
                    )}
                  </div>
                </div>

                <div className="form-row image-row">
                  <div className="form-field">
                    <label>{t('chefPanel.dishForm.image')}</label>
                    <input
                      type="file"
                      accept="image/*"
                      ref={editFileInputRef}
                      className="file-input-hidden"
                      onChange={(e) => handleEditFileChange(e.target.files?.[0] || null)}
                    />
                    <span className="field-hint">
                      {t('chefPanel.dishForm.imageHint')}
                    </span>
                    {editErrors.image && (
                      <span className="field-error">{editErrors.image}</span>
                    )}
                  </div>
                  <div className={`image-preview ${editImagePreview ? '' : 'empty'}`}>
                    <div className="image-preview-header">
                      <span>{t('chefPanel.dishForm.preview')}</span>
                    </div>
                    {editImagePreview ? (
                      <CachedImage src={editImagePreview} alt={t('messages.dishImagePreview')} />
                    ) : (
                      <div className="image-placeholder">{t('chefPanel.dishForm.noImage')}</div>
                    )}
                    <button
                      type="button"
                      className="panel-button secondary image-upload-trigger"
                      onClick={() => editFileInputRef.current?.click()}
                    >
                      {editImagePreview ? t('chefPanel.dishForm.changeImage') : t('chefPanel.dishForm.selectImage')}
                    </button>
                  </div>
                </div>

                <div className="form-actions">
                  <button
                    type="button"
                    className="panel-button ghost"
                    onClick={closeEditModal}
                  >
                    {t('common.cancel')}
                  </button>
                  <button
                    type="submit"
                    className="panel-button"
                    disabled={editLoading}
                  >
                    {editLoading ? t('chefPanel.dishes.saving') : t('chefPanel.dishes.updateDish')}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}

      <div className="chef-panel-wrapper">
        <div className="chef-panel-container">
          <div className="chef-panel-header">
            <h1><ChefHat size={32} className="inline-icon" /> {t('chefPanel.title')}</h1>
            <p>
              {t('chefPanel.welcome', { name: user?.firstName || user?.name || 'chef' })}
            </p>
          </div>

          <div className="chef-panel-tabs">
            <button
              className={`panel-tab ${activeTab === 'dishes' ? 'active' : ''}`}
              onClick={() => setActiveTab('dishes')}
            >
              <span className="tab-icon"><UtensilsCrossed size={18} /></span>
              <span>{t('chefPanel.tabs.dishes')}</span>
            </button>
            <button
              className={`panel-tab ${activeTab === 'create' ? 'active' : ''}`}
              onClick={() => setActiveTab('create')}
            >
              <span className="tab-icon"><Plus size={18} /></span>
              <span>{t('chefPanel.dishes.create')}</span>
            </button>
            <button
              className={`panel-tab ${activeTab === 'sales' ? 'active' : ''}`}
              onClick={() => setActiveTab('sales')}
            >
              <span className="tab-icon"><DollarSign size={18} /></span>
              <span>{t('chefPanel.tabs.sales')}</span>
            </button>
          </div>

          <div className="chef-panel-content">
            {activeTab === 'dishes' && renderDishesTab()}
            {activeTab === 'create' && renderCreateTab()}
            {activeTab === 'sales' && renderSalesTab()}
            {activeTab === 'delivered' && renderDeliveredTab()}
          </div>
        </div>
      </div>

      {createFeedback && (
        <Toast
          message={createFeedback.translationKey ? t(createFeedback.translationKey) : createFeedback.message}
          type={createFeedback.type}
          onClose={() => setCreateFeedback(null)}
          duration={5000}
        />
      )}
    </>
  );
};

export default ChefPanel;
