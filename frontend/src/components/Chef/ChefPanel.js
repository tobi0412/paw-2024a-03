import React, { useState } from 'react';
import './ChefPanel.css';

const ChefPanel = ({ user, onBack }) => {
  const [activeTab, setActiveTab] = useState('dishes'); // dishes, create, sales

  return (
    <div className="chef-panel-container">
      <div className="chef-panel-header">
        <button className="back-button" onClick={onBack}>
          ← Volver
        </button>
        <h1>👨‍🍳 Panel de Chef</h1>
        <p>Gestiona tus platos y ventas</p>
      </div>

      <div className="chef-panel-tabs">
        <button
          className={`panel-tab ${activeTab === 'dishes' ? 'active' : ''}`}
          onClick={() => setActiveTab('dishes')}
        >
          <span className="tab-icon">🍽️</span>
          <span>Mis Platos</span>
        </button>
        <button
          className={`panel-tab ${activeTab === 'create' ? 'active' : ''}`}
          onClick={() => setActiveTab('create')}
        >
          <span className="tab-icon">➕</span>
          <span>Crear Plato</span>
        </button>
        <button
          className={`panel-tab ${activeTab === 'sales' ? 'active' : ''}`}
          onClick={() => setActiveTab('sales')}
        >
          <span className="tab-icon">💰</span>
          <span>Mis Ventas</span>
        </button>
      </div>

      <div className="chef-panel-content">
        {activeTab === 'dishes' && (
          <div className="panel-section">
            <h2>Mis Platos</h2>
            <p className="coming-soon">🚧 Funcionalidad en desarrollo</p>
            <p>Aquí podrás ver, editar y eliminar todos tus platos.</p>
          </div>
        )}

        {activeTab === 'create' && (
          <div className="panel-section">
            <h2>Crear Nuevo Plato</h2>
            <p className="coming-soon">🚧 Funcionalidad en desarrollo</p>
            <p>Aquí podrás crear nuevos platos para vender.</p>
          </div>
        )}

        {activeTab === 'sales' && (
          <div className="panel-section">
            <h2>Mis Ventas</h2>
            <p className="coming-soon">🚧 Funcionalidad en desarrollo</p>
            <p>Aquí podrás ver todos tus pedidos y ventas.</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default ChefPanel;

