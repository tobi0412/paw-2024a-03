import React, { useState } from 'react';
import DishCard from '../Product/DishCard';
import Cart from '../Cart/Cart';
import ChefImage from './ChefImage';

const ChefDetail = ({ selectedChef, chefMenu, cart, onAddToCart, onRemoveFromCart, onOrder }) => {
  const [activeCategory, setActiveCategory] = useState('starters');
  const [showShareNotification, setShowShareNotification] = useState(false);

  const getCategoryTitle = () => {
    switch (activeCategory) {
      case 'starters': return 'Entradas';
      case 'mainCourses': return 'Platos principales';
      case 'desserts': return 'Postres';
      default: return 'Entradas';
    }
  };

  const getRatingStars = (rating) => {
    const fullStars = Math.floor(rating || 0);
    const emptyStars = 5 - fullStars;
    return '★'.repeat(fullStars) + '☆'.repeat(emptyStars);
  };

  const formatRating = (rating) => {
    return rating ? rating.toFixed(1) : '0.0';
  };

  const handleShareChef = async () => {
    try {
      const currentUrl = window.location.href;
      await navigator.clipboard.writeText(currentUrl);
      setShowShareNotification(true);
      setTimeout(() => {
        setShowShareNotification(false);
      }, 3000);
    } catch (err) {
      console.error('Error al copiar URL:', err);
      // Fallback para navegadores que no soportan clipboard API
      const textArea = document.createElement('textarea');
      textArea.value = window.location.href;
      document.body.appendChild(textArea);
      textArea.select();
      document.execCommand('copy');
      document.body.removeChild(textArea);
      setShowShareNotification(true);
      setTimeout(() => {
        setShowShareNotification(false);
      }, 3000);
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
              <h2>{selectedChef.firstName} {selectedChef.lastName}</h2>
              <div className="chef-rating">
                <span className="rating-stars">
                  {getRatingStars(selectedChef.rating)}
                </span>
                <span className="rating-value">({formatRating(selectedChef.rating)})</span>
                <span className="rating-count">({selectedChef.ratingQty || 0} reseñas)</span>
              </div>
              <button className="reviews-btn">Ver reseñas</button>
              <p className="chef-location">📍 {selectedChef.neighborhoodName}</p>
              <p className="chef-description">{selectedChef.description}</p>
              <button className="share-btn" onClick={handleShareChef}>
                <span>📤</span>
                Compartir chef
              </button>
            </div>
          </div>

          {/* Contenido principal del menú */}
          <div className="menu-content">
            <div className="menu-tabs">
              <button 
                className={`menu-tab ${activeCategory === 'starters' ? 'active' : ''}`}
                onClick={() => setActiveCategory('starters')}
              >
                🥗 Entradas
              </button>
              <button 
                className={`menu-tab ${activeCategory === 'mainCourses' ? 'active' : ''}`}
                onClick={() => setActiveCategory('mainCourses')}
              >
                🍽️ Platos principales
              </button>
              <button 
                className={`menu-tab ${activeCategory === 'desserts' ? 'active' : ''}`}
                onClick={() => setActiveCategory('desserts')}
              >
                🍰 Postres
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
      
      {/* Notificación de compartir */}
      {showShareNotification && (
        <div className="share-notification">
          <div className="share-notification-content">
            <span className="share-notification-icon">✅</span>
            <span className="share-notification-text">¡URL copiada al portapapeles!</span>
          </div>
        </div>
      )}
    </div>
  );
};

export default ChefDetail;
