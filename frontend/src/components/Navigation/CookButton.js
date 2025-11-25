import React from 'react';
import { useTranslation } from 'react-i18next';

const CookButton = ({ user }) => {
  const { t } = useTranslation();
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
      <span>{t('nav.becomeChef')}</span>
    </button>
  );
};

export default CookButton;
