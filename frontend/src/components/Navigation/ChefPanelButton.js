import React from 'react';

const ChefPanelButton = ({ user }) => {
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
      <span>👨‍🍳</span>
      <span>Panel de Chef</span>
    </a>
  );
};

export default ChefPanelButton;

