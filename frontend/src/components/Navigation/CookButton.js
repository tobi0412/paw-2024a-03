import React from 'react';

const CookButton = ({ user }) => {
  const handleCookClick = () => {
    console.log('CookButton clicked, user:', user);
    // Usuario autenticado - navegar a registro de chef
    window.location.hash = '#/become-chef';
  };

  return (
    <button
      className="cook-button"
      onClick={handleCookClick}
      style={{
        background: 'linear-gradient(135deg, #ff6b35, #f7931e)',
        color: 'white',
        border: 'none',
        borderRadius: '25px',
        padding: '10px 20px',
        fontSize: '14px',
        fontWeight: 'bold',
        cursor: 'pointer',
        display: 'flex',
        alignItems: 'center',
        gap: '8px',
        transition: 'all 0.3s ease',
        boxShadow: '0 2px 8px rgba(255, 107, 53, 0.3)',
        marginLeft: '15px'
      }}
      onMouseEnter={(e) => {
        e.target.style.transform = 'translateY(-2px)';
        e.target.style.boxShadow = '0 4px 12px rgba(255, 107, 53, 0.4)';
      }}
      onMouseLeave={(e) => {
        e.target.style.transform = 'translateY(0)';
        e.target.style.boxShadow = '0 2px 8px rgba(255, 107, 53, 0.3)';
      }}
    >
      <span style={{ fontSize: '16px' }}>👨‍🍳</span>
      <span>Quiero cocinar</span>
    </button>
  );
};

export default CookButton;
