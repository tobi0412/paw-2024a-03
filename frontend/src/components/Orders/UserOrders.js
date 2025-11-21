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
  const [uploadingReceipt, setUploadingReceipt] = useState({});
  const [selectedFile, setSelectedFile] = useState({});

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

  const handleFileSelect = (orderId, event) => {
    const file = event.target.files[0];
    if (file) {
      setSelectedFile(prev => ({ ...prev, [orderId]: file }));
    }
  };

  const handleUploadReceipt = async (orderId) => {
    const file = selectedFile[orderId];
    if (!file) {
      alert('Por favor selecciona un archivo');
      return;
    }

    setUploadingReceipt(prev => ({ ...prev, [orderId]: true }));
    try {
      await apiService.uploadPaymentReceipt(orderId, file);
      // Recargar los pedidos sin cache para obtener el estado actualizado
      await fetchOrdersWithoutCache();
      setSelectedFile(prev => {
        const updated = { ...prev };
        delete updated[orderId];
        return updated;
      });
      alert('Comprobante subido correctamente');
    } catch (err) {
      console.error('Error subiendo comprobante:', err);
      alert('Error al subir el comprobante. Intenta nuevamente.');
    } finally {
      setUploadingReceipt(prev => ({ ...prev, [orderId]: false }));
    }
  };

  const fetchOrdersWithoutCache = async () => {
    if (!user || !user.id) return;
    setLoading(true);
    setError(null);
    try {
      const response = await apiService.getUserOrders(user.id, page, 10, true);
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
                  
                  {/* Mostrar CBU y upload cuando el pedido está en PENDING_PAYMENT y es TRANSFER */}
                  {order.paymentMethod === 'TRANSFER' && 
                   order.status === 'PENDING_PAYMENT' && 
                   order.confirmed && 
                   order.chef && 
                   order.chef.cbu && (
                    <div className="user-order-payment-section">
                      <div className="user-order-cbu">
                        <strong>CBU para transferencia:</strong>
                        <span className="cbu-value">{order.chef.cbu}</span>
                      </div>
                      {!order.paymentImage ? (
                        <div className="user-order-upload-section">
                          <label className="upload-receipt-label">
                            <input
                              type="file"
                              accept="image/*"
                              onChange={(e) => handleFileSelect(order.id || order.idOrder, e)}
                              style={{ display: 'none' }}
                              disabled={uploadingReceipt[order.id || order.idOrder]}
                            />
                            <span className="upload-button">
                              {selectedFile[order.id || order.idOrder] 
                                ? `📎 ${selectedFile[order.id || order.idOrder].name}` 
                                : '📤 Seleccionar comprobante'}
                            </span>
                          </label>
                          {selectedFile[order.id || order.idOrder] && (
                            <button
                              className="submit-receipt-button"
                              onClick={() => handleUploadReceipt(order.id || order.idOrder)}
                              disabled={uploadingReceipt[order.id || order.idOrder]}
                            >
                              {uploadingReceipt[order.id || order.idOrder] 
                                ? 'Subiendo...' 
                                : 'Subir comprobante'}
                            </button>
                          )}
                        </div>
                      ) : (
                        <div className="user-order-receipt-uploaded">
                          <span>✅ Comprobante subido</span>
                          <a 
                            href={order.paymentImage} 
                            target="_blank" 
                            rel="noreferrer"
                            className="view-receipt-link"
                          >
                            Ver comprobante
                          </a>
                        </div>
                      )}
                    </div>
                  )}
                  {/* Mostrar CBU si ya está pagado (para referencia) */}
                  {order.paymentMethod === 'TRANSFER' && 
                   order.status !== 'PENDING_PAYMENT' && 
                   order.confirmed && 
                   order.chef && 
                   order.chef.cbu && (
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

