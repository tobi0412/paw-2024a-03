import React, { useState, useEffect, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { Star, Package, CheckCircle, Clock, Check } from 'lucide-react';
import './UserOrders.css';
import { apiService } from '../../services/apiService';
import {
  resolveDishId,
  getOrderNumber,
  toApiPath,
  getResourceUri,
  normalizeDishUri
} from '../../utils/resourceHelpers';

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

// statusLabels now defined inside component using t()

const statusBadgeClass = {
  PENDING_CONFIRMATION: 'warning',
  PENDING_PAYMENT: 'info',
  PAYMENT_MADE: 'success',
  READY_FOR_PICKUP: 'primary',
  REJECTED: 'danger'
};

const UserOrders = ({ user }) => {
  const { t } = useTranslation();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [page, setPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [totalCount, setTotalCount] = useState(0);
  const [uploadingReceipt, setUploadingReceipt] = useState({});
  const [selectedFile, setSelectedFile] = useState({});
  const [imagePreview, setImagePreview] = useState({});
  const [viewingReceipt, setViewingReceipt] = useState(null);
  const [uploadMessage, setUploadMessage] = useState({ show: false, type: '', text: '' });
  const [reviewModal, setReviewModal] = useState({ open: false, orderUri: null, chefName: '' });
  const [reviewRating, setReviewRating] = useState(0);
  const [reviewComment, setReviewComment] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);
  const [chefDetails, setChefDetails] = useState({});
  const [dishNames, setDishNames] = useState({});
  const fileInputRefs = useRef({});
  const chefFetchTracker = useRef({});
  const dishFetchTracker = useRef({});

  const statusMap = {
    PENDING_CONFIRMATION: t('orders.status.PENDING_CONFIRMATION'),
    PENDING_PAYMENT: t('orders.status.PENDING_PAYMENT'),
    PAYMENT_MADE: t('orders.status.PAYMENT_MADE'),
    READY_FOR_PICKUP: t('orders.status.READY_FOR_PICKUP'),
    REJECTED: t('orders.status.REJECTED'),
    DELIVERED: t('orders.status.DELIVERED')
  };

  const getOrderKey = (order) =>
    order?.self || order?.paymentImage || order?.chef || `order-${Math.random().toString(36).slice(2)}`;

  useEffect(() => {
    if (user && getResourceUri(user)) {
      fetchOrders();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, page]);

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
        .catch((err) => {
          console.error('Error fetching chef info:', err);
        });
    });
  }, [orders]);

  useEffect(() => {
    const dishRefs = orders
      .flatMap((order) => (order.items || []).map((item) => item.dish))
      .filter((dishRef) => dishRef != null);

    const dishUrisToFetch = dishRefs
      .map((dishRef) => {
        const dishUri = normalizeDishUri(getResourceUri(dishRef));
        return { dishRef, dishUri };
      })
      .filter(({ dishUri }) => dishUri && !dishNames[dishUri] && !dishFetchTracker.current[dishUri]);

    console.log('UserOrders - Fetching dish names:', {
      totalOrders: orders.length,
      totalDishRefs: dishRefs.length,
      dishUrisToFetch: dishUrisToFetch.length,
      dishUris: dishUrisToFetch.map(({ dishUri }) => dishUri)
    });

    dishUrisToFetch.forEach(({ dishRef, dishUri }) => {
      if (!dishUri) {
        console.warn('UserOrders - No dish URI available:', { dishRef });
        return;
      }

      dishFetchTracker.current[dishUri] = true;
      console.log('UserOrders - Fetching dish:', { dishRef, dishUri });
      apiService
        .getDishById(dishRef)
        .then((dish) => {
          console.log('UserOrders - Dish fetched successfully:', { dishUri, dishName: dish.name, dish });
          if (dish && dish.name) {
            setDishNames((prev) => {
              const updated = { ...prev, [dishUri]: dish.name };
              console.log('UserOrders - Updated dishNames:', updated);
              return updated;
            });
          } else {
            console.warn('UserOrders - Dish fetched but no name:', { dishUri, dish });
          }
        })
        .catch((err) => {
          console.error('UserOrders - Error fetching dish info:', {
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
  }, [orders]);

  const fetchOrders = async () => {
    if (!user) return;
    const userRef = getResourceUri(user);
    if (!userRef) return;
    setLoading(true);
    setError(null);
    try {
      const response = await apiService.getUserOrders(userRef, page, 10);
      console.log('Orders response full:', response);
      console.log('Orders response.data:', response.data);
      console.log('Orders response.data type:', typeof response.data);
      console.log('Orders response.data isArray:', Array.isArray(response.data));

      // Intentar diferentes formas de obtener los datos
      let data = [];
      if (Array.isArray(response.data)) {
        data = response.data;
      } else if (response.data && Array.isArray(response.data.data)) {
        data = response.data.data;
      } else if (response.data && typeof response.data === 'object') {
        // Si es un objeto, intentar convertir a array
        data = Object.values(response.data);
      }

      console.log('Orders data final:', data);
      setOrders(data);

      // Parse headers for pagination
      const totalPages = parseInt(response.headers['x-total-pages'] || '1', 10) || 1;
      const totalCount = parseInt(response.headers['x-total-count'] || data.length || '0', 10) || 0;

      setTotalPages(totalPages);
      setTotalCount(totalCount);
    } catch (err) {
      console.error('Error fetching orders:', err);
      setError(t('orders.loadError'));
      setOrders([]);
    } finally {
      setLoading(false);
    }
  };

  const getOrderTotal = (order) => {
    if (!order.items || order.items.length === 0) return 0;
    return order.items.reduce((total, item) => {
      const itemPrice = Number(item.price) || 0;
      const itemQuantity = Number(item.quantity) || 0;
      return total + (itemPrice * itemQuantity);
    }, 0);
  };

  const handleFileSelect = (orderRef, event) => {
    const file = event.target.files[0];
    if (file) {
      setSelectedFile(prev => ({ ...prev, [orderRef]: file }));
      // Crear vista previa de la imagen
      const reader = new FileReader();
      reader.onload = (e) => {
        setImagePreview(prev => ({ ...prev, [orderRef]: e.target.result }));
      };
      reader.readAsDataURL(file);
    }
  };

  const handleUploadReceipt = async (orderRef) => {
    const orderKey = orderRef;
    const file = selectedFile[orderKey];
    if (!file) {
      setUploadMessage({ show: true, type: 'error', text: t('orders.selectFileError') });
      setTimeout(() => setUploadMessage({ show: false, type: '', text: '' }), 3000);
      return;
    }

    setUploadingReceipt(prev => ({ ...prev, [orderKey]: true }));
    try {
      await apiService.uploadPaymentReceipt(orderRef, file);
      // Recargar los pedidos sin cache para obtener el estado actualizado
      await fetchOrdersWithoutCache();
      setSelectedFile(prev => {
        const updated = { ...prev };
        delete updated[orderKey];
        return updated;
      });
      setImagePreview(prev => {
        const updated = { ...prev };
        delete updated[orderKey];
        return updated;
      });
      setUploadMessage({ show: true, type: 'success', text: t('orders.uploadSuccess') });
      setTimeout(() => setUploadMessage({ show: false, type: '', text: '' }), 3000);
    } catch (err) {
      console.error('Error subiendo comprobante:', err);
      setUploadMessage({ show: true, type: 'error', text: t('orders.uploadError') });
      setTimeout(() => setUploadMessage({ show: false, type: '', text: '' }), 5000);
    } finally {
      setUploadingReceipt(prev => ({ ...prev, [orderKey]: false }));
    }
  };

  const fetchOrdersWithoutCache = async () => {
    if (!user) return;
    const userRef = getResourceUri(user);
    if (!userRef) return;
    setLoading(true);
    setError(null);
    try {
      const response = await apiService.getUserOrders(userRef, page, 10, true);
      const data = Array.isArray(response.data) ? response.data : [];
      setOrders(data);

      // Parse headers for pagination
      const totalPages = parseInt(response.headers['x-total-pages'] || '1', 10) || 1;
      const totalCount = parseInt(response.headers['x-total-count'] || data.length || '0', 10) || 0;

      setTotalPages(totalPages);
      setTotalCount(totalCount);
    } catch (err) {
      console.error('Error fetching orders:', err);
      setError(t('orders.loadError'));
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
    <>
      {/* Notificación de subida de comprobante */}
      {uploadMessage.show && (
        <div className={`upload-notification ${uploadMessage.type}`}>
          <span>{uploadMessage.text}</span>
          <button
            className="upload-notification-close"
            onClick={() => setUploadMessage({ show: false, type: '', text: '' })}
            aria-label="Cerrar"
          >
            <CheckCircle size={14} />
          </button>
        </div>
      )}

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

      {/* Modal para dejar review */}
      {reviewModal.open && (
        <div className="review-modal-overlay" onClick={() => !submittingReview && setReviewModal({ open: false, orderUri: null, chefName: '' })}>
          <div className="review-modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="review-modal-header">
              <h3>{t('orders.leaveReview')}</h3>
              <button
                className="review-modal-close"
                onClick={() => !submittingReview && setReviewModal({ open: false, orderUri: null, chefName: '' })}
                aria-label="Cerrar"
                disabled={submittingReview}
              >
                ×
              </button>
            </div>
            <div className="review-modal-body">
              <p className="review-modal-subtitle">
                {t('orders.rating')} {reviewModal.chefName && `- ${reviewModal.chefName}`}
              </p>

              <div className="review-rating-stars">
                {[1, 2, 3, 4, 5].map((star) => (
                  <button
                    key={star}
                    type="button"
                    className={`star-button ${reviewRating >= star ? 'active' : ''}`}
                    onClick={() => setReviewRating(star)}
                    disabled={submittingReview}
                    aria-label={`${star} estrella${star !== 1 ? 's' : ''}`}
                  >
                    <Star size={20} fill={reviewRating >= star ? "currentColor" : "none"} />
                  </button>
                ))}
                {reviewRating > 0 && (
                  <span className="rating-value">{reviewRating}/5</span>
                )}
              </div>

              <div className="review-comment-field">
                <label htmlFor="review-comment">{t('orders.comment')}</label>
                <textarea
                  id="review-comment"
                  className="review-comment-textarea"
                  value={reviewComment}
                  onChange={(e) => setReviewComment(e.target.value)}
                  placeholder={t('orders.commentPlaceholder')}
                  rows="4"
                  disabled={submittingReview}
                />
              </div>

              <div className="review-modal-actions">
                <button
                  type="button"
                  className="review-submit-button"
                  onClick={async () => {
                    if (reviewRating === 0) {
                      alert(t('orders.ratingRequired'));
                      return;
                    }

                    setSubmittingReview(true);
                    try {
                      await apiService.rateOrder(reviewModal.orderUri, reviewRating, reviewComment);
                      setReviewModal({ open: false, orderUri: null, chefName: '' });
                      setReviewRating(0);
                      setReviewComment('');
                      setUploadMessage({ show: true, type: 'success', text: t('orders.reviewSuccess') });
                      setTimeout(() => setUploadMessage({ show: false, type: '', text: '' }), 3000);
                      // Recargar los pedidos para actualizar el estado
                      await fetchOrdersWithoutCache();
                    } catch (err) {
                      console.error('Error submitting review:', err);
                      setUploadMessage({ show: true, type: 'error', text: t('orders.reviewError') });
                      setTimeout(() => setUploadMessage({ show: false, type: '', text: '' }), 5000);
                    } finally {
                      setSubmittingReview(false);
                    }
                  }}
                  disabled={submittingReview || reviewRating === 0}
                >
                  {submittingReview ? t('orders.submittingReview') : t('orders.submitReview')}
                </button>
                <button
                  type="button"
                  className="review-cancel-button"
                  onClick={() => setReviewModal({ open: false, orderUri: null, chefName: '' })}
                  disabled={submittingReview}
                >
                  {t('orders.cancel')}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      <div className="user-orders-section">
        <div className="user-orders-header">
          <h2><Package size={24} className="inline-icon" /> {t('orders.title')}</h2>
          <p>{t('orders.subtitle')}</p>
        </div>

        {loading ? (
          <div className="user-orders-loading">{t('common.loading')}...</div>
        ) : error ? (
          <div className="user-orders-error">{error}</div>
        ) : orders.length === 0 ? (
          <div className="user-orders-empty">
            <p>{t('orders.noOrders')}</p>
          </div>
        ) : (
          <>
            <div className="user-orders-list">
              {orders.map((order, idx) => {
                const orderKey = getOrderKey(order) || idx;
                const orderNumber = getOrderNumber(order) || '—';
                const chefUri = order.chef;
                const chefData = chefUri ? chefDetails[chefUri] : null;
                const chefDisplayName = chefData
                  ? `${chefData.firstName || ''} ${chefData.lastName || ''}`.trim() || null
                  : null;

                return (
                  <div key={orderKey} className="user-order-card">
                    <div className="user-order-header">
                      <div className="user-order-id">
                        <strong>{t('orders.orderId')} #{orderNumber}</strong>
                        <span className="user-order-date">{formatDateTime(order.date)}</span>
                      </div>
                      <span
                        className={`user-order-status ${statusBadgeClass[order.status] || 'neutral'}`}
                      >
                        {statusMap[order.status] || order.status}
                      </span>
                    </div>

                    {order.items && order.items.length > 0 ? (
                      <div className="user-order-items">
                        <strong>{t('orders.dishes')}</strong>
                        <ul>
                          {order.items.map((item, index) => {
                            const itemPrice = Number(item.price) || 0;
                            const itemQuantity = Number(item.quantity) || 0;
                            const itemTotal = itemPrice * itemQuantity;
                            const dishUri = normalizeDishUri(getResourceUri(item.dish));
                            const dishName = item.dishName || (dishUri ? dishNames[dishUri] : null);
                            if (!dishName && dishUri) {
                              console.log('UserOrders - Rendering item without name:', {
                                dishUri,
                                itemDish: item.dish,
                                availableNames: Object.keys(dishNames),
                                dishNamesValue: dishNames[dishUri]
                              });
                            }
                            return (
                              <li key={index}>
                                {dishName || `${t('common.dish')} #${resolveDishId(item.dish) || '—'}`} · {itemQuantity} {itemQuantity === 1 ? t('orders.portion') : t('orders.portions')} · {formatCurrency(itemTotal)}
                              </li>
                            );
                          })}
                        </ul>
                        <div className="user-order-total">
                          <strong>{t('common.total')}: {formatCurrency(getOrderTotal(order))}</strong>
                        </div>
                      </div>
                    ) : (
                      <div className="user-order-items">
                        <p style={{ color: '#999', fontStyle: 'italic' }}>{t('orders.noDetails')}</p>
                      </div>
                    )}

                    {chefDisplayName && (
                      <div className="user-order-chef">
                        <strong>{t('orders.chef')}:</strong> {chefDisplayName}
                      </div>
                    )}

                    <div className="user-order-footer">
                      <div className="user-order-payment-info">
                        <span className={`payment-badge ${order.paid ? 'success' : 'warning'}`}>
                          {order.paid ? <><CheckCircle size={14} className="inline-icon" /> {t('orders.paymentConfirmed')}</> : <><Clock size={14} className="inline-icon" /> {t('orders.paymentPending')}</>}
                        </span>
                        {order.confirmed && (
                          <span className="confirmed-badge"><Check size={14} className="inline-icon" /> {t('orders.confirmed')}</span>
                        )}
                        {!order.confirmed && (
                          <span className="pending-badge"><Clock size={14} className="inline-icon" /> {t('orders.awaitingChefConfirmation')}</span>
                        )}
                      </div>

                      {/* Mostrar CBU y upload cuando el pedido está en PENDING_PAYMENT */}
                      {(() => {
                        try {
                          // Normalizar el estado (puede venir como string o como objeto)
                          const orderStatus = typeof order.status === 'string'
                            ? order.status
                            : order.status?.name || String(order.status || '');
                          const isPendingPayment = orderStatus === 'PENDING_PAYMENT';
                          const isConfirmed = order.confirmed;
                          const hasCbu = chefData?.cbu;

                          // Solo mostrar si está en PENDING_PAYMENT, confirmado y tiene CBU
                          if (!isPendingPayment || !isConfirmed || !hasCbu) {
                            return null;
                          }

                          const cbuValue = chefData?.cbu;
                          // Verificar si hay comprobante: paymentImage debe existir y no ser null, y no contener "null" en la URL
                          const paymentImageStr = order.paymentImage ? String(order.paymentImage) : '';
                          const hasPaymentImage = paymentImageStr &&
                            paymentImageStr.trim() !== '' &&
                            !paymentImageStr.includes('/null') &&
                            !paymentImageStr.includes('null');

                          return (
                            <div className="user-order-payment-section">
                              {/* CBU siempre visible en PENDING_PAYMENT */}
                              <div className="user-order-cbu">
                                <strong>CBU para transferencia:</strong>
                                <span className="cbu-value">{cbuValue}</span>
                              </div>

                              {/* Selector de comprobante solo si no hay comprobante subido */}
                              {!hasPaymentImage ? (
                                <div className="user-order-upload-section">
                                  <div className="form-row image-row">
                                    <div className="form-field">
                                      <label>Comprobante de pago</label>
                                      <input
                                        type="file"
                                        accept="image/*"
                                        ref={(el) => {
                                          if (el) {
                                            fileInputRefs.current[orderKey] = el;
                                          }
                                        }}
                                        className="file-input-hidden"
                                        onChange={(e) => handleFileSelect(order.self || orderKey, e)}
                                        disabled={uploadingReceipt[orderKey]}
                                      />
                                      <span className="field-hint">
                                        Recomendado: JPG o PNG, máximo 2MB.
                                      </span>
                                    </div>
                                    <div className={`image-preview ${imagePreview[orderKey] ? '' : 'empty'}`}>
                                      <div className="image-preview-header">
                                        <span>{t('orders.preview')}</span>
                                      </div>
                                      {imagePreview[orderKey] ? (
                                        <img src={imagePreview[orderKey]} alt="Vista previa del comprobante" />
                                      ) : (
                                        <div className="image-placeholder">{t('orders.noReceipt')}</div>
                                      )}
                                      <button
                                        type="button"
                                        className="panel-button secondary image-upload-trigger"
                                        onClick={() => {
                                          if (fileInputRefs.current[orderKey]) {
                                            fileInputRefs.current[orderKey].click();
                                          }
                                        }}
                                        disabled={uploadingReceipt[orderKey]}
                                      >
                                        {imagePreview[orderKey] ? 'Cambiar comprobante' : 'Seleccionar comprobante'}
                                      </button>
                                      {selectedFile[orderKey] && (
                                        <button
                                          type="button"
                                          className="panel-button submit-receipt-button"
                                          onClick={() => handleUploadReceipt(order.self || orderKey)}
                                          disabled={uploadingReceipt[orderKey]}
                                          style={{ marginTop: '8px' }}
                                        >
                                          {uploadingReceipt[orderKey]
                                            ? 'Subiendo...'
                                            : t('orders.uploadReceipt')}
                                        </button>
                                      )}
                                    </div>
                                  </div>
                                </div>
                              ) : (
                                <div className="user-order-receipt-uploaded">
                                  <span><CheckCircle size={14} className="inline-icon" /> Comprobante subido</span>
                                  <button
                                    type="button"
                                    className="view-receipt-link"
                                    onClick={() => {
                                      const imageUrl = typeof order.paymentImage === 'string'
                                        ? order.paymentImage
                                        : order.paymentImage?.toString() || '';
                                      setViewingReceipt(imageUrl);
                                    }}
                                  >
                                    {t('orders.viewReceipt')}
                                  </button>
                                </div>
                              )}
                            </div>
                          );
                        } catch (err) {
                          console.error('Error rendering payment section:', err);
                          return null;
                        }
                      })()}
                      {order.confirmed && chefData && (
                        <div className="user-order-pickup-info">
                          <strong>Retirar en:</strong>
                          <span>{chefData.address || 'Dirección no disponible'}</span>
                          {chefData.phone && (
                            <span>Tel: {chefData.phone}</span>
                          )}
                        </div>
                      )}

                      {/* Botón para dejar review - solo para órdenes completadas y no calificadas */}
                      {(() => {
                        const orderStatus = typeof order.status === 'string'
                          ? order.status
                          : order.status?.name || String(order.status || '');
                        const canRate = (orderStatus === 'READY_FOR_PICKUP' || orderStatus === 'DELIVERED') && !order.rated;

                        if (!canRate) return null;

                        const chefName = chefDisplayName || t('orders.chef');

                        return (
                          <div className="user-order-review-section">
                            {order.rated ? (
                              <span className="rated-badge"><CheckCircle size={14} className="inline-icon" /> {t('orders.alreadyRated')}</span>
                            ) : (
                              <button
                                type="button"
                                className="rate-order-button"
                                onClick={() => {
                                  setReviewModal({
                                    open: true,
                                    orderUri: order.self || orderKey,
                                    chefName: chefName
                                  });
                                  setReviewRating(0);
                                  setReviewComment('');
                                }}
                              >
                                <Star size={14} className="inline-icon" /> {t('orders.leaveReview')}
                              </button>
                            )}
                          </div>
                        );
                      })()}
                    </div>
                  </div>
                )
              })}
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
                  {t('common.page')} {page} {t('common.of')} {totalPages} ({totalCount} {t('orders.orders')})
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
    </>
  );
};

export default UserOrders;
