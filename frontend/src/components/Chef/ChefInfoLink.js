import React from 'react';
import { useTranslation } from 'react-i18next';
import { Star, MapPin, Map } from 'lucide-react';
import ChefImage from './ChefImage';
import { fixEncoding } from '../../utils/encodingUtils';
import { ensureChefUri } from '../../utils/resourceHelpers';

const ChefInfoLink = ({ chef, onChefClick }) => {
  const { t } = useTranslation();

  const handleClick = () => {
    const chefRef = ensureChefUri(chef);
    if (!chefRef) return;
    if (onChefClick) {
      onChefClick(chefRef);
    } else {
      window.location.hash = `#/chef/${encodeURIComponent(chefRef)}`;
    }
  };

  // Función para renderizar estrellas basadas en el rating
  const renderStars = (rating) => {
    if (!rating || rating === 0) {
      return <span className="chef-no-rating">{t('chefs.noRating')}</span>;
    }

    return (
      <div className="chef-rating">
        <div className="chef-stars">
          {[...Array(5)].map((_, i) => (
            <Star
              key={i}
              size={14}
              fill={i < Math.round(rating) ? "currentColor" : "none"}
              className={i < Math.round(rating) ? "star-icon filled" : "star-icon empty"}
            />
          ))}
        </div>
        <span className="chef-rating-value">({rating.toFixed(1)})</span>
      </div>
    );
  };

  return (
    <div className="chef-info-link" onClick={handleClick}>
      <div className="chef-avatar-small">
        <ChefImage
          chef={chef}
          style={{ fontSize: '1.5rem' }}
        />
      </div>
      <div className="chef-details">
        <span className="chef-name">{chef.firstName} {chef.lastName}</span>
        {chef.rating !== undefined && renderStars(chef.rating)}
        {chef.address && (
          <span className="chef-address"><MapPin size={14} className="inline-icon" /> {fixEncoding(chef.address)}</span>
        )}
        {chef.neighborhoodName && (
          <span className="chef-location"><Map size={14} className="inline-icon" /> {fixEncoding(chef.neighborhoodName)}</span>
        )}
      </div>
    </div>
  );
};

export default ChefInfoLink;
