import React from 'react';

const Navigation = ({ currentView }) => {
  // Solo mostrar las pestañas en la página principal (dishes y chefs)
  if (currentView !== 'dishes' && currentView !== 'chefs') {
    return null;
  }

  return (
    <div className="catalog-actions">
      <div className="tabs-container">
        <button 
          className={`tab-btn ${currentView === 'chefs' ? 'active' : ''}`} 
          onClick={() => { 
            window.location.hash = '#/chefs'; 
          }}
        >
          <span className="tab-icon">🍳</span>
          <span className="tab-text">Chefs</span>
        </button>
        <button 
          className={`tab-btn ${currentView === 'dishes' ? 'active' : ''}`} 
          onClick={() => { 
            window.location.hash = '#/dishes'; 
          }}
        >
          <span className="tab-icon">🍽️</span>
          <span className="tab-text">Platos</span>
        </button>
      </div>
    </div>
  );
};

export default Navigation;
