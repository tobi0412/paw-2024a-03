import React from 'react';

const DishCard = ({ dish, onAddToCart }) => {
  const handleAddToCart = () => {
    const quantity = parseInt(document.getElementById(`quantity-${dish.id}`).value) || 1;
    onAddToCart(dish, quantity);
  };

  return (
    <div className="dish-card">
      <div className="dish-image">
        <img src="/media/plato.png" alt={dish.name} />
      </div>
      <div className="dish-info">
        <h4>{dish.name}</h4>
        <p className="dish-price">Precio: ${dish.price}</p>
        <div className="dish-actions">
          <input 
            type="number" 
            min="1" 
            max={dish.stock}
            placeholder="Cantidad"
            className="quantity-input"
            id={`quantity-${dish.id}`}
          />
          <button 
            className="add-btn"
            onClick={handleAddToCart}
          >
            Agregar
          </button>
        </div>
        <p className="stock-info">Quedan {dish.stock} porciones</p>
      </div>
    </div>
  );
};

export default DishCard;
