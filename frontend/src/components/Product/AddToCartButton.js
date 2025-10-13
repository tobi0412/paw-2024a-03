import React from 'react';

const AddToCartButton = ({ productId, quantity, onAddToCart, disabled = false, loading = false }) => {
  const handleClick = () => {
    if (!disabled && !loading && quantity > 0) {
      onAddToCart(productId, quantity);
    }
  };

  return (
    <button 
      className={`add-to-cart-btn ${disabled ? 'add-to-cart-btn--disabled' : ''} ${loading ? 'add-to-cart-btn--loading' : ''}`}
      onClick={handleClick}
      disabled={disabled || loading}
      aria-label="Añadir al carrito"
    >
      {loading ? (
        <>
          <span className="loading-spinner"></span>
          Añadiendo...
        </>
      ) : (
        'Añadir al Carrito'
      )}
    </button>
  );
};

export default AddToCartButton;
