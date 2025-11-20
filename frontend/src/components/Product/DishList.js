import React from 'react';

const DishList = ({ dishes, onDishClick }) => {
  if (dishes.length === 0) {
    return (
      <div className="no-dishes">
        <h3>No hay platos disponibles</h3>
      </div>
    );
  }

  const getStockStatus = (stock) => {
    if (stock === 0) return 'out-of-stock';
    if (stock <= 5) return 'low-stock';
    return '';
  };

  const formatPrice = (price) => {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(price);
  };

  // Filtrar platos sin stock
  const availableDishes = dishes.filter(dish => dish.stock > 0);

  if (availableDishes.length === 0) {
    return (
      <div className="no-dishes">
        <h3>No hay platos disponibles</h3>
      </div>
    );
  }

  return (
    <div className="dishes-grid">
      {availableDishes.map((dish) => (
        <div 
          key={dish.id} 
          className={`dish-card clickable-dish-card ${getStockStatus(dish.stock)}`}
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
            <h3 className="dish-title">{dish.name}</h3>
            {dish.description && (
              <p className="dish-description">{dish.description}</p>
            )}
            <div className="dish-footer">
              {dish.price && (
                <p className="dish-price">{formatPrice(dish.price)}</p>
              )}
              <p className="stock-info">
                {dish.stock === 0 ? 'Sin stock' : `${dish.stock} disponibles`}
              </p>
            </div>
          </div>
        </div>
      ))}
    </div>
  );
};

export default DishList;
