import React from 'react';

const Cart = ({ cart, onRemoveFromCart, onOrder }) => {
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

  if (cart.length === 0) {
    return null;
  }

  return (
    <div className="cart-sidebar">
      <h3>Mi carrito</h3>
      {cart.map((item) => (
        <div key={item.dish.id} className="cart-item">
          <div className="cart-item-info">
            <div className="cart-item-name">{item.dish.name}</div>
            <div className="cart-item-quantity">Cantidad: {item.quantity}</div>
          </div>
          <div className="cart-item-price">
            {formatPrice(item.dish.price * item.quantity)}
          </div>
          <button onClick={() => onRemoveFromCart(item.dish.id)}>×</button>
        </div>
      ))}
      <div className="cart-total">
        <strong>Total: {formatPrice(getCartTotal())}</strong>
      </div>
      <button className="order-btn" onClick={onOrder}>
        Realizar pedido
      </button>
    </div>
  );
};

export default Cart;
