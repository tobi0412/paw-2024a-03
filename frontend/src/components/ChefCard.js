import React from 'react';

const ChefCard = ({ chef, onClick }) => {
  return (
    <div className="chef-card" onClick={onClick}>
      <div className="chef-image">
        {/* TODO: Cuando esté disponible la funcionalidad de imágenes en el backend, 
             descomentar las siguientes líneas y eliminar la imagen temporal */}
        {/* {chef.imageId ? (
          <img src={`http://localhost:8081/api/image/${chef.imageId}`} alt={`${chef.firstName} ${chef.lastName}`} />
        ) : (
          <div className="chef-placeholder">👨‍🍳</div>
        )} */}
        
        {/* Imagen temporal hasta que esté disponible la funcionalidad del backend */}
        <img src="/ejemplo.jpg" alt={`${chef.firstName} ${chef.lastName}`} />
      </div>

      <div className="chef-info">
        <h3>{chef.firstName} {chef.lastName}</h3>
        {chef.description && (
          <p className="chef-description">{chef.description}</p>
        )}
        {chef.neighborhoodName && (
          <p className="chef-location">📍 {chef.neighborhoodName}</p>
        )}
        {chef.rating !== null && (
          <div className="chef-rating">
            <span className="rating-stars">
              {'★'.repeat(Math.floor(chef.rating))}
              {'☆'.repeat(5 - Math.floor(chef.rating))}
            </span>
            <span className="rating-value">({chef.rating.toFixed(1)})</span>
            <span className="rating-count">({chef.ratingQty} reseñas)</span>
          </div>
        )}
        <div className="chef-payment">
          {chef.cash && <span className="payment-method">💵 Efectivo</span>}
          {chef.transfer && <span className="payment-method">💳 Transferencia</span>}
        </div>
      </div>
    </div>
  );
};

export default ChefCard;
