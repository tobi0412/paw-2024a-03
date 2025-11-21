import React, { useState, useEffect } from 'react';
import './OrdersNotification.css';
import { apiService } from '../../services/apiService';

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

const formatDate = (dateString) => {
  if (!dateString) return '—';
  try {
    const date = new Date(dateString);
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const year = date.getFullYear();
    return `${month}-${day}-${year}`;
  } catch {
    return dateString;
  }
};

const OrdersNotification = ({ user }) => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (user && user.id) {
      fetchCurrentOrders();
    }
  }, [user]);

  const fetchCurrentOrders = async () => {
    if (!user || !user.id) return;
    setLoading(true);
    try {
      const response = await apiService.getUserOrders(user.id, 1, 5);
      const data = Array.isArray(response.data) ? response.data : [];
      // Mostrar solo pedidos en progreso (no completados)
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
    if (method === 'CASH') return 'Efectivo';
    if (method === 'TRANSFER') return 'Transferencia';
    return '—';
  };

  const getStatusLabel = (status) => {
    const labels = {
      PENDING_CONFIRMATION: 'Pendiente de confirmación',
      PENDING_PAYMENT: 'Pendiente de pago',
      PAYMENT_MADE: 'Pago realizado',
      READY_FOR_PICKUP: 'Listo para entrega',
      REJECTED: 'Rechazado'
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
        <span className="notification-icon">📦</span>
        <span className="notification-count">{orders.length}</span>
      </div>
      {orders.length > 0 && (
        <div className="orders-notification-tooltip">
          <div className="tooltip-header">Pedidos en progreso</div>
          {orders.slice(0, 3).map((order) => {
            const dishCount = getDishCount(order);
            return (
              <div key={order.id || order.idOrder} className="tooltip-order-item">
                <div className="tooltip-order-header">
                  <span className="tooltip-chef-name">{order.chefName || `Chef #${order.chefId}`}</span>
                  <span className="tooltip-order-date">{formatDate(order.date)}</span>
                </div>
                <div className="tooltip-order-info">
                  {dishCount} {dishCount === 1 ? 'plato' : 'platos'} · {formatCurrency(getOrderTotal(order))}
                </div>
              </div>
            );
          })}
          {orders.length > 3 && (
            <div className="tooltip-footer">Ver todos los pedidos →</div>
          )}
        </div>
      )}
    </div>
  );
};

export default OrdersNotification;

