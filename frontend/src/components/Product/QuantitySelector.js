import React from 'react';
import { useTranslation } from 'react-i18next';

const QuantitySelector = ({ quantity, onQuantityChange, maxStock, disabled = false }) => {
  const { t } = useTranslation();
  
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
        aria-label={t('common.decreaseQuantity')}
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
        aria-label={t('common.increaseQuantity')}
      >
        +
      </button>
    </div>
  );
};

export default QuantitySelector;
