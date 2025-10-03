import React from 'react';
import ChefCard from './ChefCard';

const ChefList = ({ chefs, onChefClick }) => {
  if (chefs.length === 0) {
    return (
      <div className="no-dishes">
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
          onClick={() => onChefClick(chef.id)}
        />
      ))}
    </div>
  );
};

export default ChefList;
