import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { translateCategory } from '../../utils/categoryUtils';
import { getResourceKey } from '../../utils/resourceHelpers';

const DishCard = ({ dish, onAddToCart, onCardClick }) => {
  const { t } = useTranslation();
  const dishKey = useMemo(() => getResourceKey(dish), [dish]);
  const inputId = useMemo(
    () => `quantity-${dishKey.replace(/[^a-zA-Z0-9_-]/g, '-')}`,
    [dishKey]
  );
  const handleAddToCart = () => {
    const input = document.getElementById(inputId);
    let quantity = parseInt(input.value);
    
    // Validar cantidad
    if (isNaN(quantity) || quantity < 1) {
      quantity = 1;
      input.value = 1;
    } else if (quantity > dish.stock) {
      quantity = dish.stock;
      input.value = dish.stock;
    }
    
    onAddToCart(dish, quantity);
  };

  const formatPrice = (price) => {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(price);
  };

  return (
    <div className="dish-card" onClick={onCardClick}>
      <div className="dish-image">
        <img 
          src={dish.image || "/media/default-dish.png"} 
          alt={dish.name}
          onError={(e) => {
            e.target.src = "/media/default-dish.png";
          }}
        />
        {dish.categoryName && (
          <span className="dish-category-badge">
            {translateCategory(dish.categoryName, t)}
          </span>
        )}
      </div>
      <div className="dish-info">
        <h4 title={dish.name}>{dish.name}</h4>
        <p className="dish-price">{formatPrice(dish.price)}</p>
        <div className="dish-actions" onClick={(e) => e.stopPropagation()}>
          <input 
            type="number" 
            min="1" 
            max={dish.stock}
            defaultValue="1"
            className="quantity-input"
            id={inputId}
            onInput={(e) => {
              const value = parseInt(e.target.value);
              if (value < 1) e.target.value = 1;
              if (value > dish.stock) e.target.value = dish.stock;
            }}
            onBlur={(e) => {
              const value = parseInt(e.target.value);
              if (isNaN(value) || value < 1) {
                e.target.value = 1;
              } else if (value > dish.stock) {
                e.target.value = dish.stock;
              }
            }}
          />
          <button 
            className="add-btn"
            onClick={(e) => { e.stopPropagation(); handleAddToCart(); }}
            disabled={dish.stock === 0}
          >
            {t('dishes.card.addToCart')}
          </button>
        </div>
        <p className={`stock-info ${dish.stock === 0 ? 'out-of-stock' : ''}`}>
          {dish.stock === 0 ? t('dishes.card.outOfStock') : t('dishes.card.stockRemaining', { count: dish.stock })}
        </p>
      </div>
    </div>
  );
};

export default DishCard;
