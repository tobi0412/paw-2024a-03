import React, { useState, useEffect, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { X, ChefHat, MapPin, Map, Phone, Banknote, CreditCard, Clock } from 'lucide-react';
import './CheckoutModal.css';
import { apiService } from '../../services/apiService';
import { getResourceKey } from '../../utils/resourceHelpers';
import { PAYMENT_METHOD } from '../../constants/paymentMethod';

const CheckoutModal = ({
  isOpen,
  onClose,
  cart,
  chefRef,
  onConfirmOrder
}) => {
  const { t } = useTranslation();
  const [chef, setChef] = useState(null);
  const [loadingChef, setLoadingChef] = useState(false);
  const [selectedPaymentMethod, setSelectedPaymentMethod] = useState(null);
  const [error, setError] = useState(null);
  const [previousBodyOverflow, setPreviousBodyOverflow] = useState('');
  const [isProcessing, setIsProcessing] = useState(false);
  const modalBodyRef = useRef(null);

  useEffect(() => {
    if (isOpen && chefRef) {
      loadChefData();
    }
  }, [isOpen, chefRef]);

  useEffect(() => {
    if (isOpen) {
      setPreviousBodyOverflow(document.body.style.overflow);
      document.body.style.overflow = 'hidden';
      document.body.classList.add('modal-open');
      document.documentElement.classList.add('modal-open');
    } else {
      document.body.style.overflow = previousBodyOverflow || '';
      document.body.classList.remove('modal-open');
      document.documentElement.classList.remove('modal-open');
      // Reset processing state when modal closes
      setIsProcessing(false);
    }

    return () => {
      document.body.style.overflow = previousBodyOverflow || '';
      document.body.classList.remove('modal-open');
      document.documentElement.classList.remove('modal-open');
    };
  }, [isOpen, previousBodyOverflow]);

  const handleOverlayWheel = (event) => {
    const bodyEl = modalBodyRef.current;
    if (!bodyEl) return;

    const delta = event.deltaY;
    const maxScroll = bodyEl.scrollHeight - bodyEl.clientHeight;
    const nextScroll = Math.min(Math.max(bodyEl.scrollTop + delta, 0), maxScroll);

    if (nextScroll !== bodyEl.scrollTop) {
      event.preventDefault();
      bodyEl.scrollTop = nextScroll;
    }
  };

  const loadChefData = async () => {
    if (!chefRef) return;
    setLoadingChef(true);
    setError(null);
    try {
      const chefData = await apiService.getChefById(chefRef);
      setChef(chefData);

      if (chefData.cash) {
        setSelectedPaymentMethod(PAYMENT_METHOD.CASH);
      } else if (chefData.transfer) {
        setSelectedPaymentMethod(PAYMENT_METHOD.TRANSFER);
      }
    } catch (err) {
      console.error('Error loading chef data:', err);
      setError(t('messages.errorLoadingChef'));
    } finally {
      setLoadingChef(false);
    }
  };

  const formatPrice = (price) => {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(price);
  };

  const getCartTotal = () => {
    return cart.reduce((total, item) => total + (item.dish.price * item.quantity), 0);
  };

  const handleConfirm = () => {
    if (!selectedPaymentMethod) {
      setError(t('checkout.errors.paymentMethodRequired'));
      return;
    }
    if (isProcessing) {
      return; // Prevent multiple submissions
    }
    setIsProcessing(true);
    onConfirmOrder(selectedPaymentMethod);
  };


  if (!isOpen) return null;

  const availablePaymentMethods = [];
  if (chef?.cash) availablePaymentMethods.push({ code: PAYMENT_METHOD.CASH, name: t('checkout.cash'), label: t('checkout.cash') });
  if (chef?.transfer) availablePaymentMethods.push({ code: PAYMENT_METHOD.TRANSFER, name: t('checkout.transfer'), label: t('checkout.transfer') });

  return (
    <div className="checkout-modal-overlay" onClick={onClose} onWheel={handleOverlayWheel}>
      <div className="checkout-modal-content" onClick={(e) => e.stopPropagation()}>
        <div className="checkout-modal-header">
          <h2>{t('checkout.title')}</h2>
          <button className="checkout-modal-close" onClick={onClose} aria-label={t('common.close')}>
            <X size={24} />
          </button>
        </div>

        <div className="checkout-modal-body" ref={modalBodyRef}>
          {error ? (
            <div className="checkout-error">{error}</div>
          ) : (
            <>
              {loadingChef && !chef && (
                <div className="checkout-loading">{t('checkout.loadingChefInfo')}...</div>
              )}
              {/* Resumen del pedido */}
              <div className="checkout-section">
                <h3>{t('checkout.orderSummary')}</h3>
                <div className="checkout-items">
                  {cart.map((item, idx) => {
                    const dishKey = getResourceKey(item.dish, `checkout-item-${idx}`);
                    return (
                      <div key={dishKey} className="checkout-item">
                        <div className="checkout-item-info">
                          <span className="checkout-item-name">{item.dish.name}</span>
                          <span className="checkout-item-quantity">x{item.quantity}</span>
                        </div>
                        <span className="checkout-item-price">
                          {formatPrice(item.dish.price * item.quantity)}
                        </span>
                      </div>
                    );
                  })}
                </div>
                <div className="checkout-total">
                  <strong>{t('checkout.total')}: {formatPrice(getCartTotal())}</strong>
                </div>
              </div>

              {/* Información del chef y dirección */}
              {chef && (
                <div className="checkout-section">
                  <h3>{t('checkout.pickupLocation')}</h3>
                  <div className="chef-pickup-info">
                    <div className="chef-name">
                      <strong><ChefHat size={16} className="inline-icon" /> {chef.firstName} {chef.lastName}</strong>
                    </div>
                    {chef.address && (
                      <div className="chef-address">
                        <span className="address-label"><MapPin size={16} className="inline-icon" /> {t('checkout.address')}:</span>
                        <span className="address-value">{chef.address}</span>
                      </div>
                    )}
                    {chef.neighborhoodName && (
                      <div className="chef-neighborhood">
                        <span className="neighborhood-label"><Map size={16} className="inline-icon" /> {t('checkout.neighborhood')}:</span>
                        <span className="neighborhood-value">{chef.neighborhoodName}</span>
                      </div>
                    )}
                    {chef.phone && (
                      <div className="chef-phone">
                        <span className="phone-label"><Phone size={16} className="inline-icon" /> {t('checkout.phone')}:</span>
                        <span className="phone-value">{chef.phone}</span>
                      </div>
                    )}
                  </div>
                </div>
              )}

              {/* Métodos de pago */}
              <div className="checkout-section">
                <h3>{t('checkout.paymentMethod')}</h3>
                {loadingChef ? (
                  <div className="checkout-loading">{t('checkout.loadingChefInfo')}...</div>
                ) : availablePaymentMethods.length === 0 ? (
                  <div className="checkout-error">
                    {t('checkout.noPaymentMethods')}
                  </div>
                ) : (
                  <div className="payment-methods-list">
                    {availablePaymentMethods.map((method) => (
                      <label key={method.code} className="payment-method-option">
                        <input
                          type="radio"
                          name="paymentMethod"
                          value={method.code}
                          checked={selectedPaymentMethod === method.code}
                          onChange={() => setSelectedPaymentMethod(method.code)}
                        />
                        <span className="payment-method-label">
                          {method.code === PAYMENT_METHOD.CASH ? <Banknote size={16} className="inline-icon" /> : <CreditCard size={16} className="inline-icon" />} {method.label}
                        </span>
                      </label>
                    ))}
                  </div>
                )}

                {/* Mostrar CBU solo después de que el chef confirme el pedido */}
                {selectedPaymentMethod === PAYMENT_METHOD.TRANSFER && (
                  <div className="cbu-info">
                    <div className="cbu-hint">
                      <Clock size={16} className="inline-icon" /> {t('checkout.cbuHint')}
                      {' '}{t('checkout.cbuNotification')}
                    </div>
                  </div>
                )}
              </div>

              {error && <div className="checkout-error">{error}</div>}
            </>
          )}
        </div>

        <div className="checkout-modal-footer">
          <button className="checkout-btn-cancel" onClick={onClose} disabled={isProcessing}>
            {t('checkout.cancel')}
          </button>
          <button
            className="checkout-btn-confirm"
            onClick={handleConfirm}
            disabled={!selectedPaymentMethod || loadingChef || availablePaymentMethods.length === 0 || isProcessing}
          >
            {isProcessing ? t('checkout.processing') : t('checkout.confirm')}
          </button>
        </div>
      </div>
    </div>
  );
};

export default CheckoutModal;

