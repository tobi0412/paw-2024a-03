import React from 'react';
import ChefImage from './ChefImage';

const ChefCard = ({ chef, onChefClick }) => {
  const handleClick = () => {
    if (onChefClick) {
      onChefClick(chef.id);
    }
  };

  return (
    <div 
      className="chef-card"
      onClick={handleClick}
      style={{ cursor: 'pointer' }}
    >
      <div className="chef-image">
        <ChefImage chef={chef} />
      </div>
      <div className="chef-info">
        <h3>{chef?.firstName || 'Chef'} {chef?.lastName || 'Anónimo'}</h3>
        {chef?.description && (
          <p className="chef-description">{chef.description}</p>
        )}
        {chef?.neighborhoodName && (
          <p className="chef-location">📍 {chef.neighborhoodName}</p>
        )}
        <div className="chef-rating">
          <span className="rating-stars">
            {'★'.repeat(Math.floor(chef?.rating || 0))}
            {'☆'.repeat(5 - Math.floor(chef?.rating || 0))}
          </span>
          <span className="rating-value">({chef?.rating?.toFixed(1) || '0.0'})</span>
          <span className="rating-count">({chef?.ratingQty || 0})</span>
        </div>
        <div className="chef-payment">
          {chef?.cash && (
            <span className="payment-method">💵 Efectivo</span>
          )}
          {chef?.transfer && (
            <span className="payment-method">💳 Transferencia</span>
          )}
        </div>
      </div>
    </div>
  );
};

export default ChefCard;