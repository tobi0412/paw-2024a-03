import React from 'react';

const DishList = ({ dishes, onDishClick }) => {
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
        <div 
          key={dish.id} 
          className="dish-card clickable-dish-card"
          onClick={() => onDishClick && onDishClick(dish.id)}
        >
          <div className="dish-image">
            <img 
              src={dish.image || "/media/plato.png"} 
              alt={dish.name}
              onError={(e) => {
                e.target.src = "/media/plato.png";
              }}
            />
          </div>
          <div className="dish-info">
            <h3>{dish.name}</h3>
            {dish.description && (
              <p className="dish-description">{dish.description}</p>
            )}
            {dish.price && (
              <p className="dish-price">${dish.price.toLocaleString()}</p>
            )}
            <p className="stock-info">Stock: {dish.stock}</p>
          </div>
        </div>
      ))}
    </div>
  );
};

export default DishList;
