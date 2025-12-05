import React from 'react';
import { useTranslation } from 'react-i18next';

const CookButton = ({ user }) => {
  const { t } = useTranslation();
  const handleCookClick = () => {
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
