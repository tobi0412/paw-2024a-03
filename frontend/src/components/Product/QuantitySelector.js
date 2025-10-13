import React from 'react';

const QuantitySelector = ({ quantity, onQuantityChange, maxStock, disabled = false }) => {
  const handleIncrement = () => {
    if (quantity < maxStock) {
      onQuantityChange(quantity + 1);
    }
  };

  const handleDecrement = () => {
    if (quantity > 1) {
      onQuantityChange(quantity - 1);
    }
  };


  return (
    <div className="quantity-selector">
      <button 
        className="quantity-btn quantity-btn--decrement"
        onClick={handleDecrement}
        disabled={quantity <= 1 || disabled}
        aria-label="Disminuir cantidad"
      >
        −
      </button>
      <span className="quantity-display">
        {quantity}
      </span>
      <button 
        className="quantity-btn quantity-btn--increment"
        onClick={handleIncrement}
        disabled={quantity >= maxStock || disabled}
        aria-label="Aumentar cantidad"
      >
        +
      </button>
    </div>
  );
};

export default QuantitySelector;
