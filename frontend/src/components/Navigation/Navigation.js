import React from 'react';
import { useTranslation } from 'react-i18next';
import authService from '../../services/authService';

const Navigation = ({ currentView }) => {
  const { t } = useTranslation();
  const user = authService.getCurrentUser();
  const isAuthenticated = authService.isAuthenticated();

  // Mostrar navegación solo en páginas principales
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
          <span className="tab-text">{t('nav.chefs')}</span>
        </button>
        <button 
          className={`tab-btn ${currentView === 'dishes' ? 'active' : ''}`} 
          onClick={() => { 
            window.location.hash = '#/dishes'; 
          }}
        >
          <span className="tab-icon">🍽️</span>
          <span className="tab-text">{t('nav.dishes')}</span>
        </button>
      </div>
    </div>
  );
};

export default Navigation;
