import React from 'react';

const StockIndicator = ({ stock, lowStockThreshold = 10 }) => {
  const isLowStock = stock <= lowStockThreshold;
  const isOutOfStock = stock === 0;

  if (isOutOfStock) {
    return (
      <div className="stock-indicator stock-indicator--out">
        <span className="stock-icon">❌</span>
        <span className="stock-text">Sin stock</span>
      </div>
    );
  }

  if (isLowStock) {
    return (
      <div className="stock-indicator stock-indicator--low">
        <span className="stock-icon">⚠️</span>
        <span className="stock-text">¡Solo quedan {stock}!</span>
      </div>
    );
  }

  return (
    <div className="stock-indicator stock-indicator--available">
      <span className="stock-icon">✅</span>
      <span className="stock-text">Disponible ({stock} unidades)</span>
    </div>
  );
};

export default StockIndicator;
