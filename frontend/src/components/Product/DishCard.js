import React from 'react';
import { useTranslation } from 'react-i18next';

const DishCard = ({ dish, onAddToCart }) => {
  const { t } = useTranslation();
  const handleAddToCart = () => {
    const quantity = parseInt(document.getElementById(`quantity-${dish.id}`).value) || 1;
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
    <div className="dish-card">
      <div className="dish-image">
        <img 
          src={dish.image || "/media/plato.png"} 
          alt={dish.name}
          onError={(e) => {
            e.target.src = "/media/plato.png";
          }}
        />
        {dish.categoryName && (
          <span className="dish-category-badge">
            {dish.categoryName}
          </span>
        )}
      </div>
      <div className="dish-info">
        <h4>{dish.name}</h4>
        <p className="dish-price">{formatPrice(dish.price)}</p>
        <div className="dish-actions">
          <input 
            type="number" 
            min="1" 
            max={dish.stock}
            defaultValue="1"
            className="quantity-input"
            id={`quantity-${dish.id}`}
          />
          <button 
            className="add-btn"
            onClick={handleAddToCart}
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
