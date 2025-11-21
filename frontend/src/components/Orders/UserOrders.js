import React, { useState, useEffect } from 'react';
import './UserOrders.css';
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

const formatDateTime = (dateString) => {
  if (!dateString) return '—';
  try {
    const date = new Date(dateString);
    return new Intl.DateTimeFormat('es-AR', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
  } catch {
    return dateString;
  }
};

const statusLabels = {
  PENDING_CONFIRMATION: 'Pendiente de confirmación',
  PENDING_PAYMENT: 'Pendiente de pago',
  PAYMENT_MADE: 'Pago realizado',
  READY_FOR_PICKUP: 'Listo para entrega',
  REJECTED: 'Rechazado'
};

const statusBadgeClass = {
  PENDING_CONFIRMATION: 'warning',
  PENDING_PAYMENT: 'info',
  PAYMENT_MADE: 'success',
  READY_FOR_PICKUP: 'primary',
  REJECTED: 'danger'
};

const UserOrders = ({ user }) => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [page, setPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [totalCount, setTotalCount] = useState(0);

  useEffect(() => {
    if (user && user.id) {
      fetchOrders();
    }
  }, [user, page]);

  const fetchOrders = async () => {
    if (!user || !user.id) return;
    setLoading(true);
    setError(null);
    try {
      const response = await apiService.getUserOrders(user.id, page, 10);
      const data = Array.isArray(response.data) ? response.data : [];
      setOrders(data);
      
      // Parse headers for pagination
      const totalPages = parseInt(response.headers['x-total-pages'] || '1', 10) || 1;
      const totalCount = parseInt(response.headers['x-total-count'] || data.length || '0', 10) || 0;
      
      setTotalPages(totalPages);
      setTotalCount(totalCount);
    } catch (err) {
      console.error('Error fetching orders:', err);
      setError('No pudimos cargar tus pedidos. Intenta nuevamente.');
      setOrders([]);
    } finally {
      setLoading(false);
    }
  };

  const getDishIdFromUri = (uri) => {
    if (!uri) return null;
    const parts = uri.split('/');
    return parts[parts.length - 1] || null;
  };

  const getOrderTotal = (order) => {
    if (!order.items || order.items.length === 0) return 0;
    return order.items.reduce((total, item) => {
      const itemPrice = Number(item.price) || 0;
      const itemQuantity = Number(item.quantity) || 0;
      return total + (itemPrice * itemQuantity);
    }, 0);
  };

  if (!user) {
    return (
      <div className="user-orders-section">
        <p>Inicia sesión para ver tus pedidos</p>
      </div>
    );
  }

  return (
    <div className="user-orders-section">
      <div className="user-orders-header">
        <h2>📦 Mis pedidos</h2>
        <p>Gestiona y sigue el estado de tus pedidos</p>
      </div>

      {loading ? (
        <div className="user-orders-loading">Cargando pedidos...</div>
      ) : error ? (
        <div className="user-orders-error">{error}</div>
      ) : orders.length === 0 ? (
        <div className="user-orders-empty">
          <p>No tienes pedidos aún.</p>
        </div>
      ) : (
        <>
          <div className="user-orders-list">
            {orders.map((order) => (
              <div key={order.id || order.idOrder} className="user-order-card">
                <div className="user-order-header">
                  <div className="user-order-id">
                    <strong>Pedido #{order.id || order.idOrder}</strong>
                    <span className="user-order-date">{formatDateTime(order.date)}</span>
                  </div>
                  <span
                    className={`user-order-status ${statusBadgeClass[order.status] || 'neutral'}`}
                  >
                    {statusLabels[order.status] || order.status}
                  </span>
                </div>
                
                {order.items && order.items.length > 0 ? (
                  <div className="user-order-items">
                    <strong>Platos:</strong>
                    <ul>
                      {order.items.map((item, index) => {
                        const itemPrice = Number(item.price) || 0;
                        const itemQuantity = Number(item.quantity) || 0;
                        const itemTotal = itemPrice * itemQuantity;
                        return (
                          <li key={index}>
                            {item.dishName || `Plato #${getDishIdFromUri(item.dish)}`} · {itemQuantity} {itemQuantity === 1 ? 'porción' : 'porciones'} · {formatCurrency(itemTotal)}
                          </li>
                        );
                      })}
                    </ul>
                    <div className="user-order-total">
                      <strong>Total: {formatCurrency(getOrderTotal(order))}</strong>
                    </div>
                  </div>
                ) : (
                  <div className="user-order-items">
                    <p style={{ color: '#999', fontStyle: 'italic' }}>No hay detalles disponibles para este pedido</p>
                  </div>
                )}

                {order.chefName && (
                  <div className="user-order-chef">
                    <strong>Chef:</strong> {order.chefName}
                  </div>
                )}

                <div className="user-order-footer">
                  <div className="user-order-payment-info">
                    <span className={`payment-badge ${order.paid ? 'success' : 'warning'}`}>
                      {order.paid ? '✅ Pago acreditado' : '⏳ Pendiente de pago'}
                    </span>
                    {order.confirmed && (
                      <span className="confirmed-badge">✓ Confirmado</span>
                    )}
                    {!order.confirmed && (
                      <span className="pending-badge">⏳ Esperando confirmación del chef</span>
                    )}
                  </div>
                  
                  {order.paymentMethod === 'TRANSFER' && order.confirmed && order.chef && order.chef.cbu && (
                    <div className="user-order-cbu">
                      <strong>CBU para transferencia:</strong>
                      <span className="cbu-value">{order.chef.cbu}</span>
                    </div>
                  )}
                  {order.confirmed && order.chef && (
                    <div className="user-order-pickup-info">
                      <strong>Retirar en:</strong>
                      <span>{order.chef.address}</span>
                      {order.chef.phone && <span>Tel: {order.chef.phone}</span>}
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>

          {totalPages > 1 && (
            <div className="user-orders-pagination">
              <button
                className="pagination-btn"
                disabled={page === 1}
                onClick={() => setPage(page - 1)}
              >
                ← Anterior
              </button>
              <span>
                Página {page} de {totalPages} ({totalCount} pedidos)
              </span>
              <button
                className="pagination-btn"
                disabled={page === totalPages}
                onClick={() => setPage(page + 1)}
              >
                Siguiente →
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default UserOrders;

