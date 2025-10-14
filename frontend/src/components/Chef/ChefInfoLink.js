import React from 'react';
import ChefImage from './ChefImage';
import { fixEncoding } from '../../utils/encodingUtils';

const ChefInfoLink = ({ chef, onChefClick }) => {
  const handleClick = () => {
    if (onChefClick) {
      onChefClick(chef.id);
    } else {
      window.location.hash = `#/chef/${chef.id}`;
    }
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
        <span className="chef-location">📍 {fixEncoding(chef.neighborhoodName)}</span>
      </div>
    </div>
  );
};

export default ChefInfoLink;
