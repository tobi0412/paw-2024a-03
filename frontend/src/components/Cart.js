import React from 'react';

const Cart = ({ cart, onRemoveFromCart, onOrder }) => {
  const getCartTotal = () => {
    return cart.reduce((total, item) => total + (item.dish.price * item.quantity), 0);
  };

  if (cart.length === 0) {
    return null;
  }

  return (
    <div className="cart-sidebar">
      <h3>Mi carrito</h3>
      {cart.map((item) => (
        <div key={item.dish.id} className="cart-item">
          <span>{item.dish.name} x{item.quantity}</span>
          <span>${item.dish.price * item.quantity}</span>
          <button onClick={() => onRemoveFromCart(item.dish.id)}>×</button>
        </div>
      ))}
      <div className="cart-total">
        <strong>Total: ${getCartTotal().toFixed(2)}</strong>
      </div>
      <button className="order-btn" onClick={onOrder}>Pedir</button>
    </div>
  );
};

export default Cart;
