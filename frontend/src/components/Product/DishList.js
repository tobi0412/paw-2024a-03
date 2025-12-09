import React from 'react';
import { useTranslation } from 'react-i18next';
import {
  getResourceKey,
  resolveDishId,
  getResourceUri,
  resolveUserId,
  resolveChefId
} from '../../utils/resourceHelpers';
import authService from '../../services/authService';

const DishList = ({ dishes, onDishClick }) => {
  const { t } = useTranslation();

  if (dishes.length === 0) {
    return (
      <div className="no-dishes">
        <h3>{t('dishes.noResults')}</h3>
      </div>
    );
  }

  const getStockStatus = (stock) => {
    if (stock === 0) return 'out-of-stock';
    if (stock <= 5) return 'low-stock';
    return '';
  };

  const formatPrice = (price) => {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(price);
  };

  const isOwnDish = (dish) => {
    const currentUser = authService.getCurrentUser();

    if (!currentUser || !(currentUser.isChef || currentUser.chef)) {
      return false;
    }

    const dishChefId = resolveChefId(dish.chef);

    const userId = resolveUserId(currentUser);

    return dishChefId !== null && userId !== null && dishChefId === userId;
  };

  const handleDishClick = (dish, dishRef) => {
    if (isOwnDish(dish)) {
      window.location.hash = '#/chef-panel';
    } else {
      onDishClick && onDishClick(dishRef);
    }
  };

  if (dishes.length === 0) {
    return (
      <div className="no-dishes">
        <h3>{t('dishes.noResults')}</h3>
      </div>
    );
  }

  return (
    <div className="dishes-grid">
      {dishes.map((dish, idx) => {
        const dishKey = getResourceKey(dish, `dish-${idx}`);
        const dishId = resolveDishId(dish);
        const dishRef = getResourceUri(dish) || dishId || dishKey;
        const isOwn = isOwnDish(dish);

        return (
          <div
            key={dishKey}
            className={`dish-card clickable-dish-card ${getStockStatus(dish.stock)}`}
            onClick={() => handleDishClick(dish, dishRef)}
          >
            <div className="dish-image">
              <img
                src={dish.image || "/media/default-dish.png"}
                alt={dish.name}
                onError={(e) => {
                  e.target.src = "/media/default-dish.png";
                }}
              />
              {isOwn && (
                <span className="own-dish-badge">
                  {t('dishes.ownDish')}
                </span>
              )}
            </div>
            <div className="dish-info">
              <h3 className="dish-title" title={dish.name}>{dish.name}</h3>
              {dish.description && (
                <p className="dish-description">{dish.description}</p>
              )}
              <div className="dish-footer">
                {dish.price && (
                  <p className="dish-price">{formatPrice(dish.price)}</p>
                )}
                <p className="stock-info">
                  {dish.stock === 0 ? t('dishes.card.outOfStock') : t('dishDetail.stock.available', { count: dish.stock })}
                </p>
              </div>
            </div>
          </div>
        );
      })}
    </div>
  );
};

export default DishList;
