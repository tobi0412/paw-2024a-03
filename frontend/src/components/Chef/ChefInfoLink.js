import React from 'react';
import { useTranslation } from 'react-i18next';
import ChefImage from './ChefImage';
import { fixEncoding } from '../../utils/encodingUtils';
import { ensureChefUri } from '../../utils/resourceHelpers';

const ChefInfoLink = ({ chef, onChefClick }) => {
  const { t } = useTranslation();
  console.log('ChefInfoLink - Chef recibido:', chef);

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

    const stars = [];
    const fullStars = Math.floor(rating);
    const hasHalfStar = rating % 1 >= 0.5;

    // Estrellas llenas
    for (let i = 0; i < fullStars; i++) {
      stars.push(<span key={`full-${i}`} className="star star-full">★</span>);
    }

    // Media estrella
    if (hasHalfStar && fullStars < 5) {
      stars.push(<span key="half" className="star star-half">★</span>);
    }

    // Estrellas vacías
    const emptyStars = 5 - Math.ceil(rating);
    for (let i = 0; i < emptyStars; i++) {
      stars.push(<span key={`empty-${i}`} className="star star-empty">☆</span>);
    }

    return (
      <div className="chef-rating">
        <div className="chef-stars">{stars}</div>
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
          <span className="chef-address">📍 {fixEncoding(chef.address)}</span>
        )}
        {chef.neighborhoodName && (
          <span className="chef-location">🏘️ {fixEncoding(chef.neighborhoodName)}</span>
        )}
      </div>
    </div>
  );
};

export default ChefInfoLink;
