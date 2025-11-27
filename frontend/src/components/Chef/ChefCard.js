import React from 'react';
import { useTranslation } from 'react-i18next';
import ChefImage from './ChefImage';
import { fixEncoding } from '../../utils/encodingUtils';
import { resolveChefId } from '../../utils/resourceHelpers';

const ChefCard = ({ chef, onChefClick }) => {
  const { t } = useTranslation();
  const handleClick = () => {
    if (!onChefClick) return;
    const chefId = resolveChefId(chef);
    if (chefId) {
      onChefClick(chefId);
    }
  };

  const formatRating = (rating) => {
    return rating ? rating.toFixed(1) : '0.0';
  };

  const getRatingStars = (rating) => {
    const fullStars = Math.floor(rating || 0);
    const emptyStars = 5 - fullStars;
    return '★'.repeat(fullStars) + '☆'.repeat(emptyStars);
  };

  return (
    <div 
      className="chef-card"
      onClick={handleClick}
    >
      <div className="chef-image">
        <ChefImage chef={chef} />
      </div>
      <div className="chef-info">
        <h3 className="chef-title">
          {chef?.firstName || t('chefs.defaultName')} {chef?.lastName || t('chefs.anonymous')}
        </h3>
        {chef?.description && (
          <p className="chef-description">{chef.description}</p>
        )}
        {chef?.neighborhoodName && (
          <p className="chef-location">📍 {fixEncoding(chef.neighborhoodName)}</p>
        )}
        <div className="chef-rating">
          <span className="rating-stars">
            {getRatingStars(chef?.rating)}
          </span>
          <span className="rating-value">({formatRating(chef?.rating)})</span>
          <span className="rating-count">({chef?.ratingQty || 0})</span>
        </div>
        {chef?.dishCount !== undefined && (
          <div className="chef-dish-count">
            <span className="dish-count-icon">🍽️</span>
            <span className="dish-count-text">
              {chef.dishCount} {chef.dishCount === 1 ? t('chefs.dishSingular') : t('chefs.dishPlural')}
            </span>
          </div>
        )}
        <div className="chef-payment">
          {chef?.cash && (
            <span className="payment-method">💵 {t('checkout.cash')}</span>
          )}
          {chef?.transfer && (
            <span className="payment-method">💳 {t('checkout.transfer')}</span>
          )}
        </div>
      </div>
    </div>
  );
};

export default ChefCard;