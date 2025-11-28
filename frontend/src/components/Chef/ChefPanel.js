import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import './ChefPanel.css';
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
  normalizeDishUri
} from '../../utils/resourceHelpers';

// These will be populated using t() inside the component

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
  Entrada: 'step-entrada',
  'Plato principal': 'step-principal',
  Postre: 'step-postre'
};

const getDishKey = (dish) => getResourceUri(dish) || dish?.name || Math.random().toString(36);
const getSaleKey = (sale) => getResourceUri(sale) || sale?.order || Math.random().toString(36);
const getCategoryIdFromEntity = (category) =>
  extractIdFromUri(getResourceUri(category), 'categories');

const getSaleOrderUri = (sale) => {
  if (!sale) return null;
  // OrderDto tiene self apuntando directamente a /api/orders/{id}
  const orderUri = getResourceUri(sale);
  if (orderUri) {
    // Si ya es una URI de orders, usarla directamente
    if (orderUri.includes('/orders/')) {
      return orderUri;
    }
    // Si es una URI de sales (compatibilidad hacia atrás), convertirla
    if (orderUri.includes('/sales/')) {
      return orderUri.replace('/sales/', '/orders/');
    }
    // Si no tiene /sales/ ni /orders/, asumir que es de orders
    return orderUri;
  }
  // Compatibilidad: si tiene sale.order (para compatibilidad hacia atrás)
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

const formatDateTime = (dateValue) => {
  if (!dateValue) return '—';
  
  try {
    let date;
    
    // Si es un array (formato LocalDateTime de Jackson: [año, mes, día, hora, minuto, segundo, nanosegundos])
    if (Array.isArray(dateValue)) {
      const [year, month, day, hour = 0, minute = 0, second = 0] = dateValue;
      // Los meses en LocalDateTime son 1-12, pero Date usa 0-11
      date = new Date(year, month - 1, day, hour, minute, second);
    }
    // Si es un string ISO (2025-11-21T16:05:12 o 2025-11-21T16:05:12.084)
    else if (typeof dateValue === 'string') {
      // Si no tiene 'T', agregarlo para formato ISO
      let isoString = dateValue;
      if (isoString.includes(' ') && !isoString.includes('T')) {
        isoString = isoString.replace(' ', 'T');
      }
      // Si no tiene zona horaria, tratarlo como local (sin conversión UTC)
      if (!isoString.includes('Z') && !isoString.includes('+') && !isoString.includes('-', 10)) {
        // Parsear como fecha local
        const parts = isoString.split(/[-T:.]/);
        if (parts.length >= 3) {
          const year = parseInt(parts[0], 10);
          const month = parseInt(parts[1], 10) - 1; // Date usa 0-11
          const day = parseInt(parts[2], 10);
          const hour = parts[3] ? parseInt(parts[3], 10) : 0;
          const minute = parts[4] ? parseInt(parts[4], 10) : 0;
          const second = parts[5] ? parseInt(parts[5], 10) : 0;
          date = new Date(year, month, day, hour, minute, second);
        } else {
          date = new Date(isoString);
        }
      } else {
        date = new Date(isoString);
      }
    }
    // Si es un número (timestamp)
    else if (typeof dateValue === 'number') {
      date = new Date(dateValue);
    }
    // Si ya es un objeto Date
    else if (dateValue instanceof Date) {
      date = dateValue;
    }
    else {
      // Intentar parsear como string
      date = new Date(dateValue);
    }
    
    // Validar que la fecha sea válida
    if (isNaN(date.getTime())) {
      return String(dateValue);
    }
    
    return new Intl.DateTimeFormat('es-AR', {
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

const getPaymentMethodLabel = (paymentMethod) => {
  if (!paymentMethod) return null;
  // Puede venir como string o como objeto
  const method = typeof paymentMethod === 'string' 
    ? paymentMethod 
    : paymentMethod.name || paymentMethod.toString();
  
  if (method === 'CASH' || method === 'cash') return 'Efectivo';
  if (method === 'TRANSFER' || method === 'transfer') return 'Transferencia';
  return method;
};

const getPaymentMethodBadgeClass = (paymentMethod) => {
  if (!paymentMethod) return 'neutral';
  // Puede venir como string o como objeto
  const method = typeof paymentMethod === 'string' 
    ? paymentMethod 
    : paymentMethod.name || paymentMethod.toString();
  
  if (method === 'CASH' || method === 'cash') return 'success'; // Verde para Efectivo
  if (method === 'TRANSFER' || method === 'transfer') return 'info'; // Azul para Transferencia
  return 'neutral';
};

// Helper para determinar si se puede cancelar el pedido
const canCancelOrder = (paymentMethod, orderStatus) => {
  if (!paymentMethod || !orderStatus) return false;
  
  const method = typeof paymentMethod === 'string' 
    ? paymentMethod 
    : paymentMethod.name || paymentMethod.toString();
  
  // Para efectivo: se puede cancelar durante todo el flujo
  if (method === 'CASH' || method === 'cash') {
    return orderStatus === 'PENDING_CONFIRMATION' ||
           orderStatus === 'PENDING_PAYMENT' ||
           orderStatus === 'PAYMENT_MADE' ||
           orderStatus === 'READY_FOR_PICKUP';
  }
  
  // Para transferencia: se puede cancelar hasta que se acepte el comprobante (hasta PAYMENT_MADE)
  if (method === 'TRANSFER' || method === 'transfer') {
    return orderStatus === 'PENDING_CONFIRMATION' ||
           orderStatus === 'PENDING_PAYMENT';
  }
  
  return false;
};

// Helper para normalizar el estado del pedido (puede venir como string o como objeto)
const getOrderStatus = (status) => {
  if (!status) return null;
  
  // Si es un string, devolverlo directamente
  if (typeof status === 'string') {
    // Verificar si es un nombre de enum válido
    const validStatuses = ['PENDING_CONFIRMATION', 'PENDING_PAYMENT', 'PAYMENT_MADE', 'READY_FOR_PICKUP', 'REJECTED', 'DELIVERED'];
    if (validStatuses.includes(status)) {
      return status;
    }
    // Si no es un nombre válido, intentar mapearlo
    return status;
  }
  
  // Si es un objeto (enum serializado por Jackson)
  if (typeof status === 'object' && status !== null) {
    // Jackson puede serializar enums de diferentes maneras:
    // 1. Como objeto con propiedades name, code, status
    if (status.name) return status.name;
    if (status.key) return status.key;
    
    // 2. Como objeto con la propiedad del enum mismo
    // Intentar obtener todas las claves posibles del enum
    const enumKeys = Object.keys(status);
    for (const key of enumKeys) {
      if (['PENDING_CONFIRMATION', 'PENDING_PAYMENT', 'PAYMENT_MADE', 'READY_FOR_PICKUP', 'REJECTED', 'DELIVERED'].includes(key)) {
        return key;
      }
    }
    
    // 3. Si tiene una propiedad 'status' o cualquier otra que contenga el nombre
    for (const key of Object.keys(status)) {
      const value = status[key];
      if (typeof value === 'string' && ['PENDING_CONFIRMATION', 'PENDING_PAYMENT', 'PAYMENT_MADE', 'READY_FOR_PICKUP', 'REJECTED', 'DELIVERED'].includes(value)) {
        return value;
      }
    }
    
    // 4. Intentar desde toString() - Jackson a veces serializa como "PENDING_CONFIRMATION"
    const stringValue = String(status);
    if (stringValue && stringValue !== '[object Object]') {
      const match = stringValue.match(/(PENDING_CONFIRMATION|PENDING_PAYMENT|PAYMENT_MADE|READY_FOR_PICKUP|REJECTED|DELIVERED)/);
      if (match) return match[1];
    }
  }
  
  // Como último recurso, convertir a string y buscar el patrón
  const stringStatus = String(status);
  const match = stringStatus.match(/(PENDING_CONFIRMATION|PENDING_PAYMENT|PAYMENT_MADE|READY_FOR_PICKUP|REJECTED|DELIVERED)/);
  return match ? match[1] : stringStatus;
};

const ChefPanel = ({ user, onBack }) => {
  const { t } = useTranslation();
  
  // El UserDto tiene 'chef' como boolean, no como URI
  // Si el usuario es chef, construimos la URI del chef usando su ID
  const isChef = user?.chef === true || user?.isChef === true;
  const [chefData, setChefData] = useState(null);
  let chefResource = null;
  
  if (isChef) {
    // Obtener el ID del usuario desde su URI
    const userId = resolveUserId(user);
    if (userId) {
      // Construir la URI del chef (el chef tiene el mismo ID que el usuario)
      chefResource = ensureChefUri(userId);
    }
  }

  // Obtener los datos completos del chef para acceder a la URI de sales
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
    { value: '1', label: t('chefPanel.dishForm.stepOptions.starter') },
    { value: '2', label: t('chefPanel.dishForm.stepOptions.main') },
    { value: '3', label: t('chefPanel.dishForm.stepOptions.dessert') }
  ];

  const availabilityFilters = [
    { value: 'all', label: t('chefPanel.filters.all') },
    { value: 'active', label: t('chefPanel.filters.active') },
    { value: 'paused', label: t('chefPanel.filters.paused') },
    { value: 'out', label: t('chefPanel.filters.outOfStock') }
  ];

  const saleStatusOptions = [
    { id: 1, label: t('chefPanel.orderStatus.toConfirm'), icon: '⏳', backendCode: 1 },
    { id: 2, label: t('chefPanel.orderStatus.pendingPayment'), icon: '💳', backendCode: 3 },
    { id: 3, label: t('chefPanel.orderStatus.inPreparation'), icon: '👨‍🍳', backendCode: 4 },
    { id: 4, label: t('chefPanel.orderStatus.rejected'), icon: '🚫', backendCode: 2 },
    { id: 5, label: t('chefPanel.orderStatus.readyForPickup'), icon: '📦', backendCode: 5 }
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

  const [salesStatus, setSalesStatus] = useState(1);
  const [sales, setSales] = useState([]);
  const [salesLoading, setSalesLoading] = useState(false);
  const [salesError, setSalesError] = useState(null);
  const [salesPage, setSalesPage] = useState(1);
  const [salesPagination, setSalesPagination] = useState({
    totalPages: 1,
    totalCount: 0,
    pageSize: 10
  });
  const [statusTotals, setStatusTotals] = useState({});
  const [viewingReceipt, setViewingReceipt] = useState(null);
  const [dishNames, setDishNames] = useState({});
  const dishFetchTracker = useRef({});
  
  // Estados para pedidos entregados
  const [deliveredOrders, setDeliveredOrders] = useState([]);
  const [deliveredLoading, setDeliveredLoading] = useState(false);
  const [deliveredError, setDeliveredError] = useState(null);
  const [deliveredPage, setDeliveredPage] = useState(1);
  const [deliveredPagination, setDeliveredPagination] = useState({
    totalPages: 1,
    totalCount: 0,
    pageSize: 10
  });

  const fetchCategories = useCallback(async () => {
    try {
      const data = await apiService.getCategories();
      setCategories(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Error al cargar categorías:', error);
    }
  }, []);

  const fetchDishes = useCallback(async () => {
    if (!chefResource) return;
    setDishesLoading(true);
    setDishesError(null);
    try {
      const data = await apiService.getDishesByChef(chefResource);
      setDishes(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error(error);
      setDishesError('No pudimos cargar tus platos. Intenta nuevamente.');
    } finally {
      setDishesLoading(false);
    }
  }, [chefResource]);

  const fetchSales = useCallback(
    async (statusParam, pageParam, noCache = false) => {
      // Usar la URI de sales del chef si está disponible, sino usar chefResource
      const salesEndpoint = chefData?.sales || chefResource;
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

        // Debug: verificar qué datos llegan
        console.log('Sales data received:', {
          statusParam,
          dataLength: data.length,
          firstSale: data[0]
            ? {
                order: getSaleOrderNumber(data[0]),
                status: data[0].status,
                statusType: typeof data[0].status,
                normalizedStatus: data[0] ? getOrderStatus(data[0].status) : null
              }
            : null
        });
        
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
        setSalesError('No pudimos cargar tus ventas. Intenta nuevamente.');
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
    // Usar la URI de sales del chef si está disponible, sino usar chefResource
    const salesEndpoint = chefData?.sales || chefResource;
    if (!salesEndpoint) return;
    try {
      const response = await apiService.getChefSalesCounts(salesEndpoint);
      const counts = response.data || {};
      // Mapear los totales recibidos del backend
      setStatusTotals({
        1: counts[1] || 0, // Por confirmar
        2: counts[2] || 0, // Pendiente de pago
        3: counts[3] || 0, // En preparación
        4: counts[4] || 0, // Rechazados
        5: counts[5] || 0  // Listo para entrega
      });
    } catch (error) {
      console.error('Error fetching sales counts:', error);
    }
  }, [chefResource, chefData]);

  useEffect(() => {
    if (activeTab === 'sales') {
      // Cargar todos los totales al entrar en la pestaña
      fetchSalesCounts();
      fetchSales(salesStatus, salesPage);
    }
  }, [activeTab, salesStatus, salesPage, fetchSales, fetchSalesCounts]);

  const fetchDeliveredOrders = useCallback(
    async (pageParam) => {
      // Usar la URI de sales del chef si está disponible, sino usar chefResource
      const salesEndpoint = chefData?.sales || chefResource;
      if (!salesEndpoint) return;
      setDeliveredLoading(true);
      setDeliveredError(null);
      try {
        const response = await apiService.getChefSales(
          salesEndpoint,
          6, // Estado 6 = DELIVERED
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
        setDeliveredError('No pudimos cargar los pedidos entregados. Intenta nuevamente.');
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

  // Obtener nombres de platos cuando no estén disponibles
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

    console.log('Fetching dish names:', {
      totalSales: allSales.length,
      totalDishRefs: dishRefs.length,
      dishUrisToFetch: dishUrisToFetch.length,
      dishUrisToFetch: dishUrisToFetch.map(({ dishUri }) => dishUri)
    });

    dishUrisToFetch.forEach(({ dishRef, dishUri }) => {
      if (!dishUri) {
        console.warn('ChefPanel - No dish URI available:', { dishRef });
        return;
      }
      
      dishFetchTracker.current[dishUri] = true;
      console.log('ChefPanel - Fetching dish:', { dishRef, dishUri });
      apiService
        .getDishById(dishRef)
        .then((dish) => {
          console.log('ChefPanel - Dish fetched successfully:', { dishUri, dishName: dish.name, dish });
          if (dish && dish.name) {
            setDishNames((prev) => {
              const updated = { ...prev, [dishUri]: dish.name };
              console.log('ChefPanel - Updated dishNames:', updated);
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
    // eslint-disable-next-line react-hooks/exhaustive-deps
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
        ? dish.step === stepOptions.find((opt) => opt.value === dishFilters.step)?.label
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

  const handleFilterChange = (field, value) => {
    setDishFilters((prev) => ({
      ...prev,
      [field]: value
    }));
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

    // Solo permitir números positivos (incluye 0)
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
      setDishesError('No pudimos actualizar la disponibilidad. Intenta nuevamente.');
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
    // La imagen solo es obligatoria al crear, no al editar
    if (!editingDish && !createForm.image) {
      errors.image = t('chefPanel.dishForm.errors.imageRequired');
    }

    if (!createForm.price || Number(createForm.price) <= 0) {
      errors.price = t('chefPanel.dishForm.errors.priceRequired');
    }

    if (createForm.stock === '' || Number(createForm.stock) < 0) {
      errors.stock = t('chefPanel.dishForm.errors.stockInvalid');
    }

    return errors;
  };

  const handleEditDish = async (dish) => {
    try {
      // Cargar los datos completos del plato
      const dishData = await apiService.getDishById(dish);
      
      // Encontrar el step correspondiente
      const stepOption = stepOptions.find(opt => opt.label === dishData.step);
      
      // Obtener la URI de la categoría
      const categoryUri = getResourceUri(dishData.category);
      
      // Cargar los datos en el formulario
      setCreateForm({
        name: dishData.name || '',
        description: dishData.description || '',
        category: categoryUri || '',
        step: stepOption?.value || '',
        stock: dishData.stock?.toString() || '0',
        price: dishData.price?.toString() || '0',
        image: null, // No cargamos el archivo, solo la preview
        available: dishData.available !== undefined ? dishData.available : true
      });
      
      // Cargar la imagen existente como preview
      if (dishData.image) {
        const imageUri = getResourceUri(dishData.image);
        if (imageUri) {
          // Si es una URI completa, usarla directamente; si no, construir la URL
          if (imageUri.startsWith('http://') || imageUri.startsWith('https://')) {
            setImagePreview(imageUri);
          } else {
            const apiPath = toApiPath(imageUri);
            if (apiPath) {
              // Construir la URL completa usando la base del API
              const baseUrl = process.env.NODE_ENV === 'production' 
                ? '/paw-2024a-03/api' 
                : 'http://localhost:8081/api';
              setImagePreview(baseUrl + apiPath);
            }
          }
        }
      } else {
        setImagePreview(null);
      }
      
      setEditingDish(dish);
      setCreateErrors({});
      setCreateFeedback(null);
      setActiveTab('create');
    } catch (error) {
      console.error('Error loading dish for editing:', error);
      setCreateFeedback({
        type: 'error',
        message: 'No se pudieron cargar los datos del plato para editar.'
      });
    }
  };

  const handleCreateDish = async (event) => {
    event.preventDefault();
    setCreateFeedback(null);
    const errors = validateCreateForm();
    setCreateErrors(errors);
    if (Object.keys(errors).length) return;

    // Extraer el ID de la categoría si viene como URI
    let categoryId = createForm.category;
    if (categoryId) {
      // Si es una URI, extraer el ID
      if (typeof categoryId === 'string' && categoryId.includes('/categories/')) {
        const extractedId = extractIdFromUri(categoryId, 'categories');
        if (extractedId) {
          categoryId = extractedId;
        }
      }
      // Si no es un número, intentar parsearlo
      if (typeof categoryId !== 'number') {
        const parsed = parseInt(categoryId, 10);
        if (!isNaN(parsed)) {
          categoryId = parsed;
        }
      }
    }
    
    // Convertir step a número (viene como string '1', '2', '3')
    const stepNumber = parseInt(createForm.step, 10);
    if (isNaN(stepNumber)) {
      throw new Error('Step inválido');
    }
    
    const formData = new FormData();
    formData.append('name', createForm.name.trim());
    formData.append('description', createForm.description.trim());
    formData.append('category', categoryId);
    formData.append('step', stepNumber);
    formData.append('stock', createForm.stock || 0);
    formData.append('price', createForm.price);
    formData.append('available', createForm.available !== undefined ? createForm.available : true);
    
    // Solo agregar la imagen si hay una nueva (en edición puede no haber)
    if (createForm.image) {
      formData.append('image', createForm.image);
    }

    setCreateLoading(true);
    try {
      if (editingDish) {
        // Actualizar plato existente
        await apiService.updateDish(editingDish, formData);
        setCreateFeedback({
          type: 'success',
          message: t('chefPanel.dishes.updateSuccess') || 'Plato actualizado correctamente'
        });
      } else {
        // Crear nuevo plato
        await apiService.createDish(formData);
        setCreateFeedback({
          type: 'success',
          message: t('chefPanel.dishes.createSuccess')
        });
      }
      setCreateForm(initialCreateForm);
      setImagePreview(null);
      setCreateErrors({});
      setEditingDish(null);
      setActiveTab('dishes');
      fetchDishes();
    } catch (error) {
      console.error(error);
      const message =
        error?.response?.data?.error ||
        (editingDish 
          ? 'No pudimos actualizar el plato. Revisa los datos e intenta nuevamente.'
          : 'No pudimos crear el plato. Revisa los datos e intenta nuevamente.');
      setCreateFeedback({ type: 'error', message });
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

  const handleUpdateOrderStatus = async (orderId, newStatus) => {
    try {
      await apiService.updateOrderStatus(orderId, newStatus);
      // Recargar las ventas después de actualizar el estado
      fetchSales(salesStatus, salesPage);
      // Refrescar los contadores de estado
      fetchSalesCounts();
    } catch (error) {
      console.error('Error actualizando estado del pedido:', error);
      setSalesError('No pudimos actualizar el estado del pedido. Intenta nuevamente.');
    }
  };

  const handleRejectPayment = async (orderId) => {
    try {
      await apiService.rejectPayment(orderId);
      // Recargar las ventas después de rechazar el pago (sin caché para evitar imagen vieja)
      fetchSales(salesStatus, salesPage, true);
      // Refrescar los contadores de estado
      fetchSalesCounts();
    } catch (error) {
      console.error('Error rechazando el pago:', error);
      setSalesError('No pudimos rechazar el pago. Intenta nuevamente.');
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
          ➕ {t('chefPanel.dishes.createNew')}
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
              <span className="search-icon" aria-hidden="true">🔍</span>
              <input
                className="search-field"
                id="dish-search"
                type="text"
                value={dishFilters.search}
                onChange={(e) => handleFilterChange('search', e.target.value)}
                aria-label="Buscar plato por nombre o descripción"
              />
              {dishFilters.search && (
                <button
                  type="button"
                  className="clear-search"
                  onClick={() => handleFilterChange('search', '')}
                  aria-label="Limpiar búsqueda"
                >
                  ×
                </button>
              )}
            </div>
            <span className="field-hint">{t('chefPanel.dishes.filterHint')}</span>
          </div>
        </div>
        <div className="filters-row filters-grid">
          <div className="filter-control">
            <label>Categoría</label>
            <select
              value={dishFilters.category}
              onChange={(e) => handleFilterChange('category', e.target.value)}
            >
              <option value="">Todas</option>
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
            <label>{t('chefPanel.dishForm.step')}</label>
            <select
              value={dishFilters.step}
              onChange={(e) => handleFilterChange('step', e.target.value)}
            >
              <option value="">{t('chefPanel.filters.all')}</option>
              {stepOptions.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
          </div>
          <div className="filter-control">
            <label>{t('chefPanel.dishForm.status')}</label>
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
          <div className="panel-loader">Cargando platos...</div>
        ) : dishesError ? (
          <div className="panel-error">{dishesError}</div>
        ) : filteredDishes.length === 0 ? (
          <div className="panel-empty">
            <p>No encontramos platos para este filtro.</p>
            <button
              className="panel-button ghost"
              onClick={() =>
                setDishFilters({
                  search: '',
                  category: '',
                  step: '',
                  availability: 'all'
                })
              }
            >
              Limpiar filtros
            </button>
          </div>
        ) : (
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
              {filteredDishes.map((dish, idx) => {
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
                const draftValue = stockDrafts[dishKey];
                const displayStock = draftValue !== undefined ? draftValue : dish.stock;
                const isUpdatingStock = updatingStockId === dishKey;
                const isUpdatingAvailability = updatingAvailabilityId === dishKey;

                return (
                <tr key={dishKey}>
                  <td>
                    <div className="dish-info-cell">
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
                          {dish.step}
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
                        className={`status-badge ${
                          dish.available ? 'success' : 'warning'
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
                            ? 'Actualizando...'
                            : dish.available
                            ? t('chefPanel.dishes.pause')
                            : 'Publicar'}
                        </button>
                      </div>
                    </div>
                  </td>
                </tr>
              );
              })}
            </tbody>
          </table>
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
          ← {t('chefPanel.dishes.backToList')}
        </button>
      </div>

      {createFeedback && (
        <div className={`alert ${createFeedback.type}`}>
          {createFeedback.message}
        </div>
      )}

      <form className="create-dish-form" onSubmit={handleCreateDish}>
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
              step="50"
              value={createForm.price}
              onChange={(e) => handleCreateInputChange('price', e.target.value)}
              onKeyDown={(e) => {
                if (e.key === '-' || e.key === 'e' || e.key === 'E') {
                  e.preventDefault();
                }
              }}
              onBlur={(e) => {
                const value = parseFloat(e.target.value);
                if (isNaN(value) || value < 0) {
                  handleCreateInputChange('price', '0');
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
            <label>{t('chefPanel.dishForm.image')} {!editingDish && <span className="required">*</span>}</label>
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
              <img src={imagePreview} alt="Vista previa del plato" />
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
            {createLoading 
              ? t('chefPanel.dishes.saving') 
              : editingDish 
                ? (t('chefPanel.dishes.updateDish') || 'Actualizar plato')
                : t('chefPanel.dishes.publish')}
          </button>
        </div>
      </form>
    </div>
  );

  const renderSalesTab = () => (
    <div className="panel-section">
      <div className="panel-section-header">
        <div>
          <h2>Mis ventas</h2>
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
            📋 {t('chefPanel.orders.viewDelivered')}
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
          <div className="panel-loader">Cargando ventas...</div>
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
                <th>Pedido</th>
                <th>Fecha y hora</th>
                <th>Estado</th>
                <th>Pago</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {sales.map((sale, idx) => {
                const saleKey = getSaleKey(sale) || idx;
                const orderUri = getSaleOrderUri(sale);
                const orderNumber = getSaleOrderNumber(sale) || '—';

                return (
                  <tr key={saleKey}>
                    <td>
                      <strong>Pedido #{orderNumber}</strong>
                      <ul className="sale-items">
                        {sale.items?.length
                          ? sale.items.map((item, index) => {
                              const dishUri = normalizeDishUri(getResourceUri(item.dish));
                              const dishName = item.dishName || (dishUri ? dishNames[dishUri] : null);
                              if (!dishName && dishUri) {
                                console.log('ChefPanel - Rendering item without name:', {
                                  dishUri,
                                  itemDish: item.dish,
                                  availableNames: Object.keys(dishNames),
                                  dishNamesValue: dishNames[dishUri],
                                  dishNamesObject: dishNames
                                });
                              }
                              // Si no hay nombre pero hay URI, mostrar "Cargando..." temporalmente
                              if (!dishName && dishUri && dishFetchTracker.current[dishUri]) {
                                // El plato se está cargando
                              }
                              return (
                                <li key={`${saleKey}-${index}`}>
                                  {dishName || `Plato #${resolveDishId(item.dish) || '—'}`} · {item.quantity} {item.quantity === 1 ? 'porción' : 'porciones'}
                                </li>
                              );
                            })
                          : <li>Sin detalles disponibles</li>}
                      </ul>
                    </td>
                    <td>{formatDateTime(sale.date)}</td>
                    <td>
                      <span
                        className={`status-badge ${
                          statusBadgeClass[getOrderStatus(sale.status)] || 'neutral'
                        }`}
                      >
                        {statusLabels[getOrderStatus(sale.status)] || getOrderStatus(sale.status) || 'Sin estado'}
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
                    <td>
                      <div className="actions-column sales-actions">
                        {(() => {
                          const orderStatus = getOrderStatus(sale.status);
                          // Debug para ver qué está pasando
                          if (salesStatus === 1) { // Solo cuando estamos en "Por confirmar"
                            console.log('Order action check:', {
                              saleId: orderNumber,
                              rawStatus: sale.status,
                              normalizedStatus: orderStatus,
                              isPendingConfirmation: orderStatus === 'PENDING_CONFIRMATION',
                              salesStatusFilter: salesStatus
                            });
                          }
                          const paymentMethod = sale.paymentMethod;
                          const canCancel = canCancelOrder(paymentMethod, orderStatus);
                          
                          return (
                            <>
                              {/* Mostrar botones de aceptar/rechazar si:
                                  1. El estado normalizado es PENDING_CONFIRMATION, O
                                  2. Estamos en la pestaña "Por confirmar" (status=1) - incluso si el backend devuelve estados incorrectos */}
                              {(orderStatus === 'PENDING_CONFIRMATION' || salesStatus === 1) && (
                                <>
                                  <button
                                    className="panel-button secondary"
                                    onClick={() => handleUpdateOrderStatus(orderUri || saleKey, 'PENDING_PAYMENT')}
                                  >
                                    Aceptar
                                  </button>
                                  <button
                                    className="panel-button secondary"
                                    onClick={() => handleUpdateOrderStatus(orderUri || saleKey, 'REJECTED')}
                                  >
                                    Rechazar
                                  </button>
                                </>
                              )}
                              {orderStatus === 'PENDING_PAYMENT' && (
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
                                      >
                                        Ver comprobante
                                      </button>
                                      <button
                                        className="panel-button secondary"
                                        onClick={() => handleUpdateOrderStatus(orderUri || saleKey, 'PAYMENT_MADE')}
                                      >
                                        Aceptar pago
                                      </button>
                                      <button
                                        className="panel-button secondary"
                                        onClick={() => handleRejectPayment(orderUri || saleKey)}
                                      >
                                        Rechazar pago
                                      </button>
                                    </>
                                  ) : (
                                    <span className="waiting-receipt-message">
                                      ⏳ Esperando comprobante de pago
                                    </span>
                                  )}
                                </>
                              )}
                              {orderStatus === 'PAYMENT_MADE' && (
                                <>
                                  <button
                                    className="panel-button secondary"
                                    onClick={() => handleUpdateOrderStatus(orderUri || saleKey, 'READY_FOR_PICKUP')}
                                  >
                                    Marcar como listo
                                  </button>
                                </>
                              )}
                              {orderStatus === 'READY_FOR_PICKUP' && (
                                <>
                                  <button
                                    className="panel-button secondary"
                                    onClick={() => handleUpdateOrderStatus(orderUri || saleKey, 'DELIVERED')}
                                  >
                                    Entregado
                                  </button>
                                </>
                              )}
                              {/* Botón de cancelar pedido - visible según método de pago y estado */}
                              {canCancel && (
                                <button
                                  className="panel-button secondary"
                                  onClick={() => handleUpdateOrderStatus(orderUri || saleKey, 'REJECTED')}
                                  style={{ marginTop: '8px' }}
                                >
                                  {t('chefPanel.orders.cancel')}
                                </button>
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
            ← {t('common.previous')}
          </button>
          <span>
            {t('common.page')} {salesPage} {t('common.of')} {salesPagination.totalPages}
          </span>
          <button
            className="panel-button ghost"
            disabled={salesPage === salesPagination.totalPages}
            onClick={() => handleChangeSalesPage('next')}
          >
            {t('common.next')} →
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
          ← Volver a mis ventas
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
                <th>Pedido</th>
                <th>Fecha y hora</th>
                <th>Estado</th>
                <th>Pago</th>
              </tr>
            </thead>
            <tbody>
              {deliveredOrders.map((sale, idx) => {
                const saleKey = getSaleKey(sale) || idx;
                const orderNumber = getSaleOrderNumber(sale) || '—';
                return (
                <tr key={saleKey}>
                  <td>
                    <strong>Pedido #{orderNumber}</strong>
                    <ul className="sale-items">
                      {sale.items?.length
                          ? sale.items.map((item, index) => {
                            const dishUri = normalizeDishUri(getResourceUri(item.dish));
                            const dishName = item.dishName || (dishUri ? dishNames[dishUri] : null);
                            return (
                              <li key={`${saleKey}-${index}`}>
                                {dishName || `Plato #${resolveDishId(item.dish) || '—'}`} · {item.quantity} {item.quantity === 1 ? 'porción' : 'porciones'}
                              </li>
                            );
                          })
                        : <li>Sin detalles disponibles</li>}
                    </ul>
                  </td>
                  <td>{formatDateTime(sale.date)}</td>
                  <td>
                    <span
                      className={`status-badge ${
                        statusBadgeClass[getOrderStatus(sale.status)] || 'neutral'
                      }`}
                    >
                      {statusLabels[getOrderStatus(sale.status)] || getOrderStatus(sale.status) || 'Sin estado'}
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
            ← Anterior
          </button>
          <span>
            {t('common.page')} {deliveredPage} {t('common.of')} {deliveredPagination.totalPages}
          </span>
          <button
            className="panel-button ghost"
            disabled={deliveredPage === deliveredPagination.totalPages}
            onClick={() => setDeliveredPage(prev => Math.min(deliveredPagination.totalPages, prev + 1))}
          >
            Siguiente →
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
            <h1>👨‍🍳 {t('chefPanel.title')}</h1>
            <p>
              Necesitás completar el registro de chef para acceder a estas herramientas.
            </p>
            <button
              className="panel-button"
              onClick={() => (window.location.hash = '#/become-chef')}
            >
              Registrarme como chef
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <>
      {/* Modal para ver comprobante */}
      {viewingReceipt && (
        <div className="receipt-modal-overlay" onClick={() => setViewingReceipt(null)}>
          <div className="receipt-modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="receipt-modal-header">
              <h3>Comprobante de pago</h3>
              <button
                className="receipt-modal-close"
                onClick={() => setViewingReceipt(null)}
                aria-label="Cerrar"
              >
                ×
              </button>
            </div>
            <div className="receipt-modal-body">
              <img src={viewingReceipt} alt="Comprobante de pago" />
            </div>
          </div>
        </div>
      )}

      <div className="chef-panel-wrapper">
      <div className="chef-panel-container">
        <div className="chef-panel-header">
          <h1>👨‍🍳 {t('chefPanel.title')}</h1>
              <p>
                {t('chefPanel.welcome', { name: user?.firstName || user?.name || 'chef' })}
              </p>
        </div>

      <div className="chef-panel-tabs">
        <button
          className={`panel-tab ${activeTab === 'dishes' ? 'active' : ''}`}
          onClick={() => setActiveTab('dishes')}
        >
          <span className="tab-icon">🍽️</span>
            <span>{t('chefPanel.tabs.dishes')}</span>
        </button>
        <button
          className={`panel-tab ${activeTab === 'create' ? 'active' : ''}`}
          onClick={() => setActiveTab('create')}
        >
          <span className="tab-icon">➕</span>
            <span>{t('chefPanel.dishes.create')}</span>
        </button>
        <button
          className={`panel-tab ${activeTab === 'sales' ? 'active' : ''}`}
          onClick={() => setActiveTab('sales')}
        >
          <span className="tab-icon">💰</span>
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
    </>
  );
};

export default ChefPanel;
