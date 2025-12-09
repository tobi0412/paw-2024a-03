import React from 'react';
import { useTranslation } from 'react-i18next';
import ChefCard from './ChefCard';
import { getResourceKey } from '../../utils/resourceHelpers';

const ChefList = ({ chefs, onChefClick }) => {
  const { t } = useTranslation();
  
  if (!chefs || chefs.length === 0) {
    return (
      <div className="no-chefs">
        <h3>{t('chefs.noResults')}</h3>
      </div>
    );
  }

  return (
    <div className="chefs-grid">
      {chefs.map((chef, idx) => (
        <ChefCard 
          key={getResourceKey(chef, `chef-${idx}`)} 
          chef={chef} 
          onChefClick={onChefClick}
        />
      ))}
    </div>
  );
};

export default ChefList;
