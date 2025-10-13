import React, { useState } from 'react';
import DishCard from '../Product/DishCard';
import Cart from '../Cart/Cart';
import ChefImage from './ChefImage';

const ChefDetail = ({ selectedChef, chefMenu, cart, onAddToCart, onRemoveFromCart, onOrder }) => {
  const [activeCategory, setActiveCategory] = useState('starters');

  const getCategoryTitle = () => {
    switch (activeCategory) {
      case 'starters': return 'Entradas';
      case 'mainCourses': return 'Platos principales';
      case 'desserts': return 'Postres';
      default: return 'Entradas';
    }
  };

  return (
    <div className="chef-detail-container">
      {selectedChef && (
        <>
          {/* Sidebar del chef */}
          <div className="chef-sidebar">
            <div className="chef-profile">
              <div className="chef-avatar">
                <ChefImage 
                  chef={selectedChef} 
                  style={{ fontSize: '3rem' }}
                />
              </div>
              <h2>Chef: {selectedChef.firstName} {selectedChef.lastName}</h2>
              <div className="chef-rating">
                <span className="rating-stars">
                  {'★'.repeat(Math.floor(selectedChef.rating || 0))}
                  {'☆'.repeat(5 - Math.floor(selectedChef.rating || 0))}
                </span>
                <span className="rating-value">({selectedChef.rating?.toFixed(1) || 0})</span>
                <span className="rating-count">({selectedChef.ratingQty || 0})</span>
              </div>
              <button className="reviews-btn">Reseñas</button>
              <p className="chef-location">📍 {selectedChef.neighborhoodName}</p>
              <p className="chef-description">{selectedChef.description}</p>
              <button className="share-btn">Compartir chef</button>
            </div>
          </div>

          {/* Contenido principal del menú */}
          <div className="menu-content">
            <div className="menu-tabs">
              <button 
                className={`menu-tab ${activeCategory === 'starters' ? 'active' : ''}`}
                onClick={() => setActiveCategory('starters')}
              >
                Entradas
              </button>
              <button 
                className={`menu-tab ${activeCategory === 'mainCourses' ? 'active' : ''}`}
                onClick={() => setActiveCategory('mainCourses')}
              >
                Platos principales
              </button>
              <button 
                className={`menu-tab ${activeCategory === 'desserts' ? 'active' : ''}`}
                onClick={() => setActiveCategory('desserts')}
              >
                Postres
              </button>
            </div>

            <div className="menu-section">
              <h3>{getCategoryTitle()}</h3>
              <div className="dishes-grid">
                {chefMenu[activeCategory]?.map((dish) => (
                  <DishCard 
                    key={dish.id} 
                    dish={dish} 
                    onAddToCart={onAddToCart}
                  />
                ))}
              </div>
            </div>
          </div>

          {/* Carrito */}
          <Cart 
            cart={cart}
            onRemoveFromCart={onRemoveFromCart}
            onOrder={onOrder}
          />
        </>
      )}
    </div>
  );
};

export default ChefDetail;
