import React from 'react';

const DishList = ({ dishes }) => {
  if (dishes.length === 0) {
    return (
      <div className="no-dishes">
        <h3>No hay platos disponibles</h3>
      </div>
    );
  }

  return (
    <div className="dishes-grid">
      {dishes.map((dish) => (
        <div key={dish.id} className="dish-card">
          <h3>{dish.name}</h3>
          {dish.description && (
            <p className="dish-description">{dish.description}</p>
          )}
          {dish.price && (
            <p className="dish-price">${dish.price}</p>
          )}
        </div>
      ))}
    </div>
  );
};

export default DishList;
