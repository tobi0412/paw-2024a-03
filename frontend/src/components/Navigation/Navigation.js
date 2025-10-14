import React from 'react';

const Navigation = ({ currentView }) => {
  if (currentView === 'chef-detail' || currentView === 'dish-detail' || currentView === 'login' || currentView === 'signup' || currentView === 'become-chef') {
    return null;
  }

  return (
    <div className="catalog-actions">
      <a 
        className={`catalog-btn ${currentView === 'chefs' ? 'active' : ''}`} 
        href="#/chefs" 
        onClick={(e) => { 
          e.preventDefault(); 
          window.location.hash = '#/chefs'; 
        }}
      >
        🍳 <span>Chefs</span>
      </a>
      <a 
        className={`catalog-btn ${currentView === 'dishes' ? 'active' : ''}`} 
        href="#/dishes" 
        onClick={(e) => { 
          e.preventDefault(); 
          window.location.hash = '#/dishes'; 
        }}
      >
        🍽️ <span>Platos</span>
      </a>
    </div>
  );
};

export default Navigation;
