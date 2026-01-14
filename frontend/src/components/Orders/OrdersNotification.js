import React, { useState, useEffect, useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { Package } from 'lucide-react';
import './OrdersNotification.css';
import { apiService } from '../../services/apiService';
import {
  getOrderNumber,
  toApiPath,
  getResourceUri
} from '../../utils/resourceHelpers';
import { PAYMENT_METHOD, normalizePaymentMethod } from '../../constants/paymentMethod';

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

const formatDate = (dateValue, locale = 'es-AR') => {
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
      year: 'numeric',
      month: 'short',
      day: '2-digit',
      timeZone: 'America/Argentina/Buenos_Aires'
    }).format(date);
  } catch (error) {
    console.error('Error parsing date:', dateValue, error);
    return String(dateValue);
  }
};

const OrdersNotification = ({ user }) => {
  const { t, i18n } = useTranslation();
  const locale = useMemo(() => {
    const lang = i18n.resolvedLanguage || i18n.language || 'es';
    return lang.startsWith('en') ? 'en-US' : 'es-AR';
  }, [i18n.language, i18n.resolvedLanguage]);
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const [chefDetails, setChefDetails] = useState({});
  const chefFetchTracker = React.useRef({});

  useEffect(() => {
    if (user && getResourceUri(user)) {
      fetchCurrentOrders();
    }
  }, [user]);

  useEffect(() => {
    const chefUris = orders
      .map((order) => order.chef)
      .filter((uri) => uri && !chefDetails[uri] && !chefFetchTracker.current[uri]);

    chefUris.forEach((uri) => {
      chefFetchTracker.current[uri] = true;
      apiService
        .request({ method: 'GET', url: toApiPath(uri) })
        .then((res) => {
          setChefDetails((prev) => ({ ...prev, [uri]: res.data }));
        })
        .catch((err) => console.error('Error fetching chef info:', err));
    });
  }, [orders]);

  const fetchCurrentOrders = async () => {
    if (!user) return;
    setLoading(true);
    try {
      const response = await apiService.getUserOrders(user, 1, 5);
      const data = Array.isArray(response.data) ? response.data : [];
      // Mostrar solo pedidos en progreso
      setOrders(data.filter(order =>
        order.status !== 'READY_FOR_PICKUP' && order.status !== 'REJECTED'
      ));
    } catch (err) {
      console.error('Error fetching orders:', err);
      setOrders([]);
    } finally {
      setLoading(false);
    }
  };

  const getOrderTotal = (order) => {
    if (!order.items || order.items.length === 0) return 0;
    return order.items.reduce((total, item) => {
      const itemPrice = item.price || 0;
      const itemQuantity = item.quantity || 0;
      return total + (itemPrice * itemQuantity);
    }, 0);
  };

  const getDishCount = (order) => {
    if (!order.items || order.items.length === 0) return 0;
    return order.items.reduce((total, item) => total + (item.quantity || 0), 0);
  };

  const getPaymentMethodLabel = (method) => {
    const normalizedMethod = normalizePaymentMethod(method);
    if (normalizedMethod === PAYMENT_METHOD.CASH) return t('checkout.cash');
    if (normalizedMethod === PAYMENT_METHOD.TRANSFER) return t('checkout.transfer');
    return '—';
  };

  const getStatusLabel = (status) => {
    const labels = {
      PENDING_CONFIRMATION: t('messages.pendingConfirmation'),
      PENDING_PAYMENT: t('messages.pendingPaymentStatus'),
      PAYMENT_MADE: t('messages.paymentMadeStatus'),
      READY_FOR_PICKUP: t('messages.readyForPickupStatus'),
      REJECTED: t('messages.rejectedStatus')
    };
    return labels[status] || status;
  };

  if (!user || loading) {
    return null;
  }

  if (orders.length === 0) {
    return null;
  }

  const handleNotificationClick = () => {
    window.location.hash = '#/orders';
  };

  return (
    <div className="orders-notification-container" onClick={handleNotificationClick}>
      <div className="orders-notification-badge">
        <Package size={20} className="notification-icon" />
        <span className="notification-count">{orders.length}</span>
      </div>
      {orders.length > 0 && (
        <div className="orders-notification-tooltip">
          <div className="tooltip-header">{t('messages.inProgressOrders')}</div>
          {orders.slice(0, 3).map((order, idx) => {
            const dishCount = getDishCount(order);
            const chefUri = order.chef;
            const chefData = chefUri ? chefDetails[chefUri] : null;
            const chefName = chefData
              ? `${chefData.firstName || ''} ${chefData.lastName || ''}`.trim() || 'Chef'
              : 'Chef';
            const orderKey = order.self || idx;
            const orderNumber = getOrderNumber(order) || '—';
            return (
              <div key={orderKey} className="tooltip-order-item">
                <div className="tooltip-order-header">
                  <span className="tooltip-chef-name">{chefName}</span>
                  <span className="tooltip-order-date">
                    #{orderNumber} · {formatDate(order.date, locale)}
                  </span>
                </div>
                <div className="tooltip-order-info">
                  {dishCount} {dishCount === 1 ? t('messages.dish') : t('messages.dishes')} · {formatCurrency(getOrderTotal(order))}
                </div>
              </div>
            );
          })}
          {orders.length > 3 && (
            <div className="tooltip-footer">{t('messages.viewAllOrders')}</div>
          )}
        </div>
      )}
    </div>
  );
};

export default OrdersNotification;

