import React, { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

const Cart = ({ cart, onRemoveFromCart, onOrder, openTrigger = 0, shouldClose = false }) => {
  const { t } = useTranslation();
  const [isExpanded, setIsExpanded] = useState(false);

  const getCartTotal = () => {
    return cart.reduce((total, item) => total + (item.dish.price * item.quantity), 0);
  };

  const formatPrice = (price) => {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(price);
  };

  useEffect(() => {
    if (openTrigger > 0 && cart.length > 0) {
      setIsExpanded(true);
    }
  }, [openTrigger, cart.length]);

  useEffect(() => {
    if (cart.length === 0) {
      setIsExpanded(false);
    }
  }, [cart.length]);

  useEffect(() => {
    if (shouldClose) {
      setIsExpanded(false);
    }
  }, [shouldClose]);

  if (cart.length === 0) {
    return null;
  }

  const totalItems = cart.reduce((total, item) => total + item.quantity, 0);

  return (
    <>
      {/* Botón flotante del carrito */}
      <button 
        className="cart-toggle-btn"
        onClick={() => setIsExpanded(!isExpanded)}
        aria-label="Ver carrito"
      >
        <div className="cart-toggle-content">
          <span className="cart-icon">🛒</span>
          <div className="cart-toggle-info">
            <span className="cart-badge">{totalItems}</span>
            <span className="cart-toggle-total">{formatPrice(getCartTotal())}</span>
          </div>
        </div>
      </button>

      {/* Overlay cuando está expandido */}
      {isExpanded && (
        <div 
          className="cart-overlay"
          onClick={() => setIsExpanded(false)}
        />
      )}

      {/* Panel del carrito */}
      <div className={`cart-sidebar ${isExpanded ? 'expanded' : ''}`}>
        <div className="cart-header">
          <h3>{t('cart.title')}</h3>
          <button 
            className="cart-close-btn"
            onClick={() => setIsExpanded(false)}
            aria-label="Cerrar carrito"
          >
            ×
          </button>
        </div>
        
        {/* Contenido scrolleable */}
        <div className="cart-content">
          {cart.map((item) => (
            <div key={item.dish.id} className="cart-item">
              <div className="cart-item-info">
                <div className="cart-item-name">{item.dish.name}</div>
                <div className="cart-item-quantity">{t('cart.quantityLabel')}: {item.quantity}</div>
              </div>
              <div className="cart-item-price">
                {formatPrice(item.dish.price * item.quantity)}
              </div>
              <button 
                className="cart-item-remove"
                onClick={() => onRemoveFromCart(item.dish.id)}
                aria-label="Eliminar del carrito"
              >
                ×
              </button>
            </div>
          ))}
        </div>

        <div className="cart-total">
          <strong>{t('common.total')}: {formatPrice(getCartTotal())}</strong>
        </div>
        <button className="order-btn" onClick={onOrder}>
          {t('cart.checkout')}
        </button>
      </div>
    </>
  );
};

export default Cart;
