import React, { useEffect, useState } from 'react';
import { ShoppingCart, X, Minus, Plus } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { getResourceKey, resolveDishId, ensureDishUri } from '../../utils/resourceHelpers';

const Cart = ({ cart, onRemoveFromCart, onOrder, onUpdateQuantity, openTrigger = 0, shouldClose = false }) => {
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
        aria-label={t('cart.title')}
      >
        <div className="cart-toggle-content">
          <ShoppingCart size={24} className="cart-icon" />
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
            aria-label={t('common.close')}
          >
            <X size={24} />
          </button>
        </div>

        {/* Contenido scrolleable */}
        <div className="cart-content">
          {cart.map((item, idx) => {
            const dishKey = getResourceKey(item.dish, `cart-item-${idx}`);
            const dishRef = ensureDishUri(item.dish) || resolveDishId(item.dish) || dishKey;
            return (
              <div key={dishKey} className="cart-item">
                <div className="cart-item-info">
                  <div className="cart-item-name">{item.dish.name}</div>
                  <div className="cart-item-price-unit">{formatPrice(item.dish.price)} {t('common.cu')}</div>
                </div>
                <div className="cart-item-controls">
                  <div className="cart-item-quantity-controls">
                    <button
                      className="cart-quantity-btn cart-quantity-btn--decrement"
                      onClick={() => {
                        const newQuantity = item.quantity - 1;
                        if (newQuantity <= 0) {
                          onRemoveFromCart(dishRef);
                        } else {
                          onUpdateQuantity(dishRef, newQuantity);
                        }
                      }}
                      aria-label={t('common.decreaseQuantity')}
                    >
                      <Minus size={14} />
                    </button>
                    <span className="cart-item-quantity-display">{item.quantity}</span>
                    <button
                      className="cart-quantity-btn cart-quantity-btn--increment"
                      onClick={() => onUpdateQuantity(dishRef, item.quantity + 1)}
                      disabled={item.quantity >= item.dish.stock}
                      aria-label={t('common.increaseQuantity')}
                    >
                      <Plus size={14} />
                    </button>
                  </div>
                  <div className="cart-item-price-total">
                    {formatPrice(item.dish.price * item.quantity)}
                  </div>
                </div>
                <button
                  className="cart-item-remove"
                  onClick={() => onRemoveFromCart(dishRef)}
                  aria-label={t('common.removeFromCart')}
                  title={t('cart.remove')}
                >
                  <X size={18} />
                </button>
              </div>
            );
          })}
        </div>

        <div className="cart-total">
          <strong>{t('common.total')}: {formatPrice(getCartTotal())}</strong>
        </div>
        <button className="order-btn" onClick={onOrder}>
          <ShoppingCart size={18} className="inline-icon" /> {t('cart.checkout')}
        </button>
      </div>
    </>
  );
};

export default Cart;
