import React from 'react';
import ChefCard from './ChefCard';

const ChefList = ({ chefs, onChefClick }) => {
  if (!chefs || chefs.length === 0) {
    return (
      <div className="no-chefs">
        <h3>No hay chefs disponibles</h3>
      </div>
    );
  }

  return (
    <div className="chefs-grid">
      {chefs.map((chef) => (
        <ChefCard 
          key={chef.id} 
          chef={chef} 
          onChefClick={onChefClick}
        />
      ))}
    </div>
  );
};

export default ChefList;
