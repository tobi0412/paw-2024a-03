import React from 'react';
import { useTranslation } from 'react-i18next';

const AddToCartButton = ({ productId, quantity, onAddToCart, disabled = false, loading = false }) => {
  const { t } = useTranslation();
  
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
      aria-label={t('dishDetail.addToCartLabel')}
    >
      {loading ? (
        <>
          <span className="loading-spinner"></span>
          {t('dishDetail.adding')}
        </>
      ) : (
        t('dishDetail.addToCart')
      )}
    </button>
  );
};

export default AddToCartButton;
