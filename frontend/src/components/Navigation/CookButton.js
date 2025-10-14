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
    >
      <span>👨‍🍳</span>
      <span>Quiero cocinar</span>
    </button>
  );
};

export default CookButton;
