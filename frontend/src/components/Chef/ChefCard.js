import React from 'react';
import { useTranslation } from 'react-i18next';
import ChefImage from './ChefImage';
import { MapPin, Star, UtensilsCrossed, Banknote, CreditCard } from 'lucide-react';
import { fixEncoding } from '../../utils/encodingUtils';
import { resolveChefId, resolveUserId } from '../../utils/resourceHelpers';
import authService from '../../services/authService';

const ChefCard = ({ chef, onChefClick }) => {
  const { t } = useTranslation();
  
  const isOwnChef = () => {
    const currentUser = authService.getCurrentUser();
    if (!currentUser || !(currentUser.isChef || currentUser.chef)) {
      return false;
    }
    const chefId = resolveChefId(chef);
    const userId = resolveUserId(currentUser);
    return chefId !== null && userId !== null && chefId === userId;
  };

  const handleClick = () => {
    if (isOwnChef()) {
      window.location.hash = '#/chef-panel';
      return;
    }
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
    return (
      <>
        {[...Array(fullStars)].map((_, i) => (
          <Star key={`full-${i}`} size={14} fill="currentColor" className="star-icon full" />
        ))}
        {[...Array(emptyStars)].map((_, i) => (
          <Star key={`empty-${i}`} size={14} className="star-icon empty" />
        ))}
      </>
    );
  };

  return (
    <div
      className="chef-card"
      onClick={handleClick}
    >
      <div className="chef-image">
        <ChefImage chef={chef} />
        {isOwnChef() && (
          <span className="own-chef-badge">
            {t('chefs.ownChef')}
          </span>
        )}
      </div>
      <div className="chef-info">
        <h3 className="chef-title">
          {chef?.firstName || t('chefs.defaultName')} {chef?.lastName || t('chefs.anonymous')}
        </h3>
        {chef?.description && (
          <p className="chef-description">{chef.description}</p>
        )}
        {chef?.neighborhoodName && (
          <p className="chef-location">
            <MapPin size={14} className="inline-icon" /> {fixEncoding(chef.neighborhoodName)}
          </p>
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
            <UtensilsCrossed size={14} className="dish-count-icon" />
            <span className="dish-count-text">
              {chef.dishCount} {chef.dishCount === 1 ? t('chefs.dishSingular') : t('chefs.dishPlural')}
            </span>
          </div>
        )}
        <div className="chef-payment">
          {chef?.cash && (
            <span className="payment-method"><Banknote size={14} className="inline-icon" /> {t('checkout.cash')}</span>
          )}
          {chef?.transfer && (
            <span className="payment-method"><CreditCard size={14} className="inline-icon" /> {t('checkout.transfer')}</span>
          )}
        </div>
      </div>
    </div>
  );
};

export default ChefCard;