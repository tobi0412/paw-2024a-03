import React from 'react';
import { useTranslation } from 'react-i18next';
import { ChefHat } from 'lucide-react';

const ChefPanelButton = ({ user }) => {
  const { t } = useTranslation();
  const handlePanelClick = (e) => {
    e.preventDefault();
    window.location.hash = '#/chef-panel';
  };

  return (
    <a
      className="nav-link chef-panel-link"
      href="#/chef-panel"
      onClick={handlePanelClick}
      style={{
        display: 'flex',
        alignItems: 'center',
        gap: '8px',
        color: 'white',
        marginRight: '15px'
      }}
    >
      <ChefHat size={20} />
      <span>{t('nav.chefPanel')}</span>
    </a>
  );
};

export default ChefPanelButton;

