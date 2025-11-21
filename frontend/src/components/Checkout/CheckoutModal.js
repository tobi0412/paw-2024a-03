import React, { useState, useEffect } from 'react';
import './CheckoutModal.css';
import { apiService } from '../../services/apiService';

const CheckoutModal = ({ 
  isOpen, 
  onClose, 
  cart, 
  chefId, 
  onConfirmOrder 
}) => {
  const [chef, setChef] = useState(null);
  const [loadingChef, setLoadingChef] = useState(false);
  const [selectedPaymentMethod, setSelectedPaymentMethod] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (isOpen && chefId) {
      loadChefData();
    }
  }, [isOpen, chefId]);

  const loadChefData = async () => {
    if (!chefId) return;
    setLoadingChef(true);
    setError(null);
    try {
      const chefData = await apiService.getChefById(chefId);
      setChef(chefData);
      
      // Seleccionar automáticamente el primer método de pago disponible
      if (chefData.cash) {
        setSelectedPaymentMethod('CASH');
      } else if (chefData.transfer) {
        setSelectedPaymentMethod('TRANSFER');
      }
    } catch (err) {
      console.error('Error loading chef data:', err);
      setError('No se pudo cargar la información del chef');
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
      setError('Por favor, selecciona un método de pago');
      return;
    }
    onConfirmOrder(selectedPaymentMethod);
  };

  if (!isOpen) return null;

  const availablePaymentMethods = [];
  if (chef?.cash) availablePaymentMethods.push({ code: 'CASH', name: 'Efectivo', label: 'Efectivo' });
  if (chef?.transfer) availablePaymentMethods.push({ code: 'TRANSFER', name: 'Transferencia bancaria', label: 'Transferencia bancaria' });

  return (
    <div className="checkout-modal-overlay" onClick={onClose}>
      <div className="checkout-modal-content" onClick={(e) => e.stopPropagation()}>
        <div className="checkout-modal-header">
          <h2>Confirmar pedido</h2>
          <button className="checkout-modal-close" onClick={onClose} aria-label="Cerrar">
            ×
          </button>
        </div>

        <div className="checkout-modal-body">
          {loadingChef ? (
            <div className="checkout-loading">Cargando información del chef...</div>
          ) : error ? (
            <div className="checkout-error">{error}</div>
          ) : (
            <>
              {/* Resumen del pedido */}
              <div className="checkout-section">
                <h3>Resumen del pedido</h3>
                <div className="checkout-items">
                  {cart.map((item) => (
                    <div key={item.dish.id} className="checkout-item">
                      <div className="checkout-item-info">
                        <span className="checkout-item-name">{item.dish.name}</span>
                        <span className="checkout-item-quantity">x{item.quantity}</span>
                      </div>
                      <span className="checkout-item-price">
                        {formatPrice(item.dish.price * item.quantity)}
                      </span>
                    </div>
                  ))}
                </div>
                <div className="checkout-total">
                  <strong>Total: {formatPrice(getCartTotal())}</strong>
                </div>
              </div>

              {/* Información del chef y dirección */}
              {chef && (
                <div className="checkout-section">
                  <h3>Dónde buscar tu pedido</h3>
                  <div className="chef-pickup-info">
                    <div className="chef-name">
                      <strong>👨‍🍳 {chef.firstName} {chef.lastName}</strong>
                    </div>
                    {chef.address && (
                      <div className="chef-address">
                        <span className="address-label">📍 Dirección:</span>
                        <span className="address-value">{chef.address}</span>
                      </div>
                    )}
                    {chef.neighborhoodName && (
                      <div className="chef-neighborhood">
                        <span className="neighborhood-label">🏘️ Barrio:</span>
                        <span className="neighborhood-value">{chef.neighborhoodName}</span>
                      </div>
                    )}
                    {chef.phone && (
                      <div className="chef-phone">
                        <span className="phone-label">📞 Teléfono:</span>
                        <span className="phone-value">{chef.phone}</span>
                      </div>
                    )}
                  </div>
                </div>
              )}

              {/* Métodos de pago */}
              <div className="checkout-section">
                <h3>Método de pago</h3>
                {availablePaymentMethods.length === 0 ? (
                  <div className="checkout-error">
                    El chef no tiene métodos de pago configurados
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
                          {method.label === 'Efectivo' ? '💵' : '🏦'} {method.label}
                        </span>
                      </label>
                    ))}
                  </div>
                )}
                
                {/* Mostrar CBU solo después de que el chef confirme el pedido */}
                {selectedPaymentMethod === 'TRANSFER' && (
                  <div className="cbu-info">
                    <div className="cbu-hint">
                      ⏳ El CBU se mostrará después de que el chef acepte tu pedido. 
                      Recibirás una notificación cuando esto ocurra.
                    </div>
                  </div>
                )}
              </div>

              {error && <div className="checkout-error">{error}</div>}
            </>
          )}
        </div>

        <div className="checkout-modal-footer">
          <button className="checkout-btn-cancel" onClick={onClose}>
            Cancelar
          </button>
          <button 
            className="checkout-btn-confirm" 
            onClick={handleConfirm}
            disabled={!selectedPaymentMethod || loadingChef || availablePaymentMethods.length === 0}
          >
            Confirmar pedido
          </button>
        </div>
      </div>
    </div>
  );
};

export default CheckoutModal;

