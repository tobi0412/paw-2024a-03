import React, { useState, useEffect, useRef, useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { Star, Package, CheckCircle, Clock, Check, CreditCard, Banknote } from 'lucide-react';
import './UserOrders.css';
import CachedImage from '../Common/CachedImage';
import { apiService } from '../../services/apiService';
import { chefCache, dishCache, cachedFetch } from '../../utils/cacheUtils';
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

const formatDateTime = (dateValue, locale = 'es-AR') => {
  if (!dateValue) return '—';

  try {
    let date;

    if (Array.isArray(dateValue)) {
      const [year, month, day, hour = 0, minute = 0, second = 0, nano = 0] = dateValue;
      date = new Date(year, (month ?? 1) - 1, day ?? 1, hour, minute, second, Math.floor(nano / 1_000_000));
    }
    else if (typeof dateValue === 'string' && dateValue.includes(',')) {
      const parts = dateValue.split(',').map((p) => parseInt(p.trim(), 10));
      if (parts.length >= 3 && !parts.some(isNaN)) {
        const [year, month, day, hour = 0, minute = 0, second = 0, nano = 0] = parts;
        date = new Date(year, (month ?? 1) - 1, day ?? 1, hour, minute, second, Math.floor(nano / 1_000_000));
      }
    }
    else if (dateValue && typeof dateValue === 'object' && ('year' in dateValue)) {
      const year = dateValue.year;
      const month = dateValue.monthValue ?? dateValue.month ?? 1;
      const day = dateValue.dayOfMonth ?? dateValue.day ?? 1;
      const hour = dateValue.hour ?? 0;
      const minute = dateValue.minute ?? 0;
      const second = dateValue.second ?? 0;
      const nano = dateValue.nano ?? 0;
      date = new Date(year, month - 1, day, hour, minute, second, Math.floor(nano / 1_000_000));
    }
    else if (typeof dateValue === 'string') {
      let isoString = dateValue;
      if (isoString.includes(' ') && !isoString.includes('T')) {
        isoString = isoString.replace(' ', 'T');
      }
      if (!isoString.includes('Z') && !isoString.includes('+') && !isoString.includes('-', 10)) {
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
    else if (typeof dateValue === 'number') {
      date = new Date(dateValue);
    }
    else if (dateValue instanceof Date) {
      date = dateValue;
    }
    else {
      date = new Date(dateValue);
    }

    if (isNaN(date.getTime())) {
      return String(dateValue);
    }

    return new Intl.DateTimeFormat(locale, {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      hour12: true
    }).format(date);
  } catch (error) {
    console.error('Error parsing date:', dateValue, error);
    return String(dateValue);
  }
};


const statusBadgeClass = {
  PENDING_CONFIRMATION: 'warning',
  PENDING_PAYMENT: 'info',
  PAYMENT_MADE: 'success',
  READY_FOR_PICKUP: 'primary',
  REJECTED: 'danger'
};

const UserOrders = ({ user }) => {
  const { t, i18n } = useTranslation();
  const locale = useMemo(() => {
    const lang = i18n.resolvedLanguage || i18n.language || 'es';
    return lang.startsWith('en') ? 'en-US' : 'es-AR';
  }, [i18n.resolvedLanguage, i18n.language]);
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [page, setPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [totalCount, setTotalCount] = useState(0);
  const [statusFilter, setStatusFilter] = useState(0); // 0 = ALL
  const [uploadingReceipt, setUploadingReceipt] = useState({});
  const [selectedFile, setSelectedFile] = useState({});
  const [imagePreview, setImagePreview] = useState({});
  const [viewingReceipt, setViewingReceipt] = useState(null);
  const [uploadMessage, setUploadMessage] = useState({ show: false, type: '', text: '' });
  const [reviewModal, setReviewModal] = useState({ open: false, orderUri: null, chefName: '' });
  const [reviewRating, setReviewRating] = useState(0);
  const [reviewComment, setReviewComment] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);
  const [previousBodyOverflow, setPreviousBodyOverflow] = useState('');
  const [chefDetails, setChefDetails] = useState({});
  const [dishNames, setDishNames] = useState({});
  const fileInputRefs = useRef({});
  const chefFetchTracker = useRef({});
  const dishFetchTracker = useRef({});

  const getPaymentMethodCode = (method) => {
    if (!method) return null;
    if (typeof method === 'string') return method;
    if (typeof method === 'object') return method.name || method.code || method.toString();
    return String(method);
  };

  const getPaymentMethodLabel = (code) => {
    if (!code) return null;
    if (code.includes('CASH')) return t('checkout.cash');
    if (code.includes('TRANSFER')) return t('checkout.transfer');
    return code;
  };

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
  }, [user, page, statusFilter]); // Add statusFilter dependency

  // Bloquear scroll de fondo cuando hay modal de review o recibo
  useEffect(() => {
    const anyModalOpen = reviewModal.open || !!viewingReceipt;
    if (anyModalOpen) {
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
  }, [reviewModal.open, viewingReceipt]);

  useEffect(() => {
    const chefUris = orders
      .map((order) => order.chef)
      .filter((uri) => uri && !chefDetails[uri] && !chefFetchTracker.current[uri]);

    chefUris.forEach((uri) => {
      chefFetchTracker.current[uri] = true;

      // Use cached fetch to avoid duplicate requests
      cachedFetch(chefCache, uri, () =>
        apiService.request({ method: 'GET', url: toApiPath(uri) })
          .then((res) => res.data)
      )
        .then((chefData) => {
          setChefDetails((prev) => ({ ...prev, [uri]: chefData }));
        })
        .catch((err) => {
          console.error('Error fetching chef info:', err);
          delete chefFetchTracker.current[uri];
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


    dishUrisToFetch.forEach(({ dishRef, dishUri }) => {
      if (!dishUri) {
        console.warn('UserOrders - No dish URI available:', { dishRef });
        return;
      }

      dishFetchTracker.current[dishUri] = true;

      // Use cached fetch to avoid duplicate requests
      cachedFetch(dishCache, dishUri, () =>
        apiService.getDishById(dishRef)
      )
        .then((dish) => {
          if (dish && dish.name) {
            setDishNames((prev) => {
              const updated = { ...prev, [dishUri]: dish.name };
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
  }, [orders]);

  const handleStatusFilterChange = (newStatus) => {
    setStatusFilter(newStatus);
    setPage(1); // Reset to page 1 when filter changes
  };

  const fetchOrders = async () => {
    if (!user) return;
    const userRef = getResourceUri(user);
    if (!userRef) return;
    setLoading(true);
    setError(null);
    try {
      const response = await apiService.getUserOrders(userRef, page, 10, statusFilter, true);

      let data = [];
      if (Array.isArray(response.data)) {
        data = response.data;
      } else if (response.data && Array.isArray(response.data.data)) {
        data = response.data.data;
      } else if (response.data && typeof response.data === 'object') {
        data = Object.values(response.data);
      }

      setOrders(data);

      // Handle both lowercase and uppercase headers (some browsers/proxies normalize differently)
      const totalPagesHeader = response.headers['x-total-pages'] || response.headers['X-Total-Pages'];
      const totalCountHeader = response.headers['x-total-count'] || response.headers['X-Total-Count'];

      const totalPages = parseInt(totalPagesHeader || '1', 10) || 1;
      const totalCount = parseInt(totalCountHeader || data.length || '0', 10) || 0;

      console.log('UserOrders - Pagination Debug:', {
        totalPagesHeader,
        totalCountHeader,
        totalPages,
        totalCount,
        dataLength: data.length,
        page,
        allHeaders: response.headers
      });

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
      console.error('Error uploading receipt:', err);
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
      const response = await apiService.getUserOrders(userRef, page, 10, statusFilter, true);

      let data = [];
      if (Array.isArray(response.data)) {
        data = response.data;
      } else if (response.data && Array.isArray(response.data.data)) {
        data = response.data.data;
      } else if (response.data && typeof response.data === 'object') {
        data = Object.values(response.data);
      }

      setOrders(data);

      // Handle both lowercase and uppercase headers
      const totalPagesHeader = response.headers['x-total-pages'] || response.headers['X-Total-Pages'];
      const totalCountHeader = response.headers['x-total-count'] || response.headers['X-Total-Count'];

      const totalPages = parseInt(totalPagesHeader || '1', 10) || 1;
      const totalCount = parseInt(totalCountHeader || data.length || '0', 10) || 0;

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
        <p>{t('orders.loginRequired')}</p>
      </div>
    );
  }

  return (
    <>
      {uploadMessage.show && (
        <div className={`upload-notification ${uploadMessage.type}`}>
          <span>{uploadMessage.text}</span>
          <button
            className="upload-notification-close"
            onClick={() => setUploadMessage({ show: false, type: '', text: '' })}
            aria-label={t('common.close')}
          >
            <CheckCircle size={14} />
          </button>
        </div>
      )}

      {viewingReceipt && (
        <div className="receipt-modal-overlay" onClick={() => setViewingReceipt(null)}>
          <div className="receipt-modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="receipt-modal-header">
              <h3>{t('messages.paymentReceiptImage')}</h3>
              <button
                className="receipt-modal-close"
                onClick={() => setViewingReceipt(null)}
                aria-label={t('messages.closeButton')}
              >
                ×
              </button>
            </div>
            <div className="receipt-modal-body">
              <CachedImage src={viewingReceipt} alt={t('messages.paymentReceiptImage')} />
            </div>
          </div>
        </div>
      )}

      {reviewModal.open && (
        <div className="review-modal-overlay" onClick={() => !submittingReview && setReviewModal({ open: false, orderUri: null, chefName: '' })}>
          <div className="review-modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="review-modal-header">
              <h3>{t('orders.leaveReview')}</h3>
              <button
                className="review-modal-close"
                onClick={() => !submittingReview && setReviewModal({ open: false, orderUri: null, chefName: '' })}
                aria-label={t('common.close')}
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
                    aria-label={t('orders.starLabel', { count: star })}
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
                      setUploadMessage({ show: true, type: 'error', text: t('orders.ratingRequired') });
                      setTimeout(() => setUploadMessage({ show: false, type: '', text: '' }), 3000);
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

        <div className="user-orders-filters">
          <button
            className={`filter-tab ${statusFilter === 0 ? 'active' : ''}`}
            onClick={() => handleStatusFilterChange(0)}
          >
            {t('orders.filters.all')}
          </button>
          <button
            className={`filter-tab ${statusFilter === 1 ? 'active' : ''}`}
            onClick={() => handleStatusFilterChange(1)}
          >
            {t('orders.status.PENDING_CONFIRMATION')}
          </button>
          <button
            className={`filter-tab ${statusFilter === 2 ? 'active' : ''}`}
            onClick={() => handleStatusFilterChange(2)}
          >
            {t('orders.status.PENDING_PAYMENT')}
          </button>
          <button
            className={`filter-tab ${statusFilter === 3 ? 'active' : ''}`}
            onClick={() => handleStatusFilterChange(3)}
          >
            {t('orders.status.PAYMENT_MADE')}
          </button>
          <button
            className={`filter-tab ${statusFilter === 5 ? 'active' : ''}`}
            onClick={() => handleStatusFilterChange(5)}
          >
            {t('orders.status.READY_FOR_PICKUP')}
          </button>
          <button
            className={`filter-tab ${statusFilter === 6 ? 'active' : ''}`}
            onClick={() => handleStatusFilterChange(6)}
          >
            {t('orders.status.DELIVERED')}
          </button>
          <button
            className={`filter-tab ${statusFilter === 4 ? 'active' : ''}`}
            onClick={() => handleStatusFilterChange(4)}
          >
            {t('orders.status.REJECTED')}
          </button>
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
                const orderStatus = typeof order.status === 'string'
                  ? order.status
                  : order.status?.name || String(order.status || '');
                const isRejected = orderStatus === 'REJECTED';
                const paymentMethodCode = getPaymentMethodCode(order.paymentMethod || order.payment_method);
                const paymentMethodLabel = getPaymentMethodLabel(paymentMethodCode);
                const PaymentIcon = paymentMethodCode === 'CASH' ? Banknote : CreditCard;

                return (
                  <div key={orderKey} className="user-order-card">
                    <div className="user-order-header">
                      <div className="user-order-id">
                        <strong>{t('orders.orderId')} #{orderNumber}</strong>
                        <span className="user-order-date">{formatDateTime(order.date, locale)}</span>
                      </div>
                      <span
                        className={`user-order-status ${statusBadgeClass[order.status] || 'neutral'}`}
                      >
                        {statusMap[order.status] || order.status}
                      </span>
                    </div>

                    {order.items && order.items.length > 0 ? (
                      <div className="user-order-items">
                        <strong>{t('orders.dishes')}:</strong>
                        <ul>
                          {order.items.map((item, index) => {
                            const itemPrice = Number(item.price) || 0;
                            const itemQuantity = Number(item.quantity) || 0;
                            const itemTotal = itemPrice * itemQuantity;
                            const dishUri = normalizeDishUri(getResourceUri(item.dish));
                            const dishName = item.dishName || (dishUri ? dishNames[dishUri] : null);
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
                      {paymentMethodLabel && (
                        <span className="payment-badge neutral payment-method-chip">
                          <PaymentIcon size={14} className="inline-icon" /> {paymentMethodLabel}
                        </span>
                      )}
                      {!isRejected && (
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
                      )}

                      {(() => {
                        try {
                          const isPendingPayment = orderStatus === 'PENDING_PAYMENT';
                          const isConfirmed = order.confirmed;
                          const hasCbu = chefData?.cbu;

                          if (!isPendingPayment || !isConfirmed || !hasCbu) {
                            return null;
                          }

                          const cbuValue = chefData?.cbu;
                          const paymentImageStr = order.paymentImage ? String(order.paymentImage) : '';
                          const hasPaymentImage = paymentImageStr &&
                            paymentImageStr.trim() !== '' &&
                            !paymentImageStr.includes('/null') &&
                            !paymentImageStr.includes('null');

                          return (
                            <div className="user-order-payment-section">
                              <div className="user-order-cbu">
                                <strong>{t('orders.cbuForTransfer')}:</strong>
                                <span className="cbu-value">{cbuValue}</span>
                              </div>

                              {!hasPaymentImage ? (
                                <div className="user-order-upload-section">
                                  <div className="form-row image-row">
                                    <div className="form-field">
                                      <label>{t('messages.paymentReceiptImage')}</label>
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
                                        {t('orders.receiptHint')}
                                      </span>
                                    </div>
                                    <div className={`image-preview ${imagePreview[orderKey] ? '' : 'empty'}`}>
                                      <div className="image-preview-header">
                                        <span>{t('orders.preview')}</span>
                                      </div>
                                      {imagePreview[orderKey] ? (
                                        <CachedImage src={imagePreview[orderKey]} alt={t('messages.paymentReceiptImage')} />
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
                                        {imagePreview[orderKey] ? t('messages.changeReceipt') : t('messages.selectReceipt')}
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
                                            ? t('orders.uploading')
                                            : t('orders.uploadReceipt')}
                                        </button>
                                      )}
                                    </div>
                                  </div>
                                </div>
                              ) : (
                                <div className="user-order-receipt-uploaded">
                                  <span><CheckCircle size={14} className="inline-icon" /> {t('orders.receiptUploaded')}</span>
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
                          <strong>{t('orders.pickupAt')}</strong>
                          <span>{chefData.address || t('messages.addressNotAvailable')}</span>
                          {chefData.phone && (
                            <span>Tel: {chefData.phone}</span>
                          )}
                        </div>
                      )}

                      {(() => {
                        const canRate = orderStatus === 'DELIVERED' && !order.rated;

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
                  ← {t('pagination.previous')}
                </button>
                <span>
                  {t('common.page')} {page} {t('common.of')} {totalPages} ({totalCount} {t('orders.orders')})
                </span>
                <button
                  className="pagination-btn"
                  disabled={page === totalPages}
                  onClick={() => setPage(page + 1)}
                >
                  {t('pagination.next')} →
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
