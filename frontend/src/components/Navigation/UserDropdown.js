import React, { useState, useRef, useEffect } from 'react';
import { createPortal } from 'react-dom';
import { useTranslation } from 'react-i18next';
import { ChevronDown, User, Package, Settings, LogOut, MessageSquare } from 'lucide-react';
import { resolveUserId } from '../../utils/resourceHelpers';

const UserDropdown = ({ user, onLogout }) => {
  const { t } = useTranslation();
  const [isOpen, setIsOpen] = useState(false);
  const [dropdownPosition, setDropdownPosition] = useState({ top: 0, right: 0 });
  const dropdownRef = useRef(null);
  const toggleRef = useRef(null);

  useEffect(() => {
    if (isOpen && toggleRef.current) {
      const rect = toggleRef.current.getBoundingClientRect();
      setDropdownPosition({
        top: rect.bottom + 4,
        right: window.innerWidth - rect.right
      });
    }
  }, [isOpen]);

  useEffect(() => {
    if (!isOpen) return;

    const handleClickOutside = (event) => {
      const dropdownMenu = document.querySelector('.user-dropdown-menu');
      if (dropdownMenu && !dropdownMenu.contains(event.target) &&
        toggleRef.current && !toggleRef.current.contains(event.target)) {
        setIsOpen(false);
      }
    };

    const timeoutId = setTimeout(() => {
      document.addEventListener('mousedown', handleClickOutside);
    }, 0);

    return () => {
      clearTimeout(timeoutId);
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, [isOpen]);

  const handleProfileClick = () => {
    setIsOpen(false);
    window.location.hash = '#/profile';
  };

  const handleOrdersClick = () => {
    setIsOpen(false);
    window.location.hash = '#/orders';
  };

  const handleSettingsClick = () => {
    setIsOpen(false);
    window.location.hash = '#/settings';
  };

  const handleReviewsClick = () => {
    setIsOpen(false);
    const chefId = resolveUserId(user);
    if (chefId) {
      window.location.hash = `#/chef/${chefId}/reviews`;
    }
  };

  const isChef = user?.chef === true || user?.isChef === true;

  return (
    <div className="user-dropdown" ref={dropdownRef}>
      <button
        ref={toggleRef}
        className="user-dropdown-toggle"
        onClick={() => setIsOpen(!isOpen)}
        style={{
          background: 'none',
          border: 'none',
          color: 'white',
          cursor: 'pointer',
          display: 'flex',
          alignItems: 'center',
          gap: '8px',
          padding: '8px 12px',
          borderRadius: '6px',
          transition: 'background-color 0.2s'
        }}
        onMouseEnter={(e) => e.target.style.backgroundColor = 'rgba(255, 255, 255, 0.1)'}
        onMouseLeave={(e) => e.target.style.backgroundColor = 'transparent'}
      >
        <div className="user-avatar" style={{
          width: '32px',
          height: '32px',
          borderRadius: '50%',
          backgroundColor: 'rgba(255, 255, 255, 0.2)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          fontSize: '14px',
          fontWeight: 'bold'
        }}>
          {(() => {
            const firstName = user.firstName || user.name || '';
            return firstName ? firstName.charAt(0).toUpperCase() : 'U';
          })()}
        </div>
        <span style={{ fontSize: '14px' }}>
          {user.firstName || user.name || 'Usuario'}
        </span>
        <span style={{ fontSize: '12px', opacity: 0.8 }}><ChevronDown size={12} /></span>
      </button>

      {isOpen && createPortal(
        <div className="user-dropdown-menu" style={{
          position: 'fixed',
          top: `${dropdownPosition.top}px`,
          right: `${dropdownPosition.right}px`,
          backgroundColor: 'white',
          border: '1px solid #e0e0e0',
          borderRadius: '8px',
          boxShadow: '0 8px 24px rgba(0, 0, 0, 0.2)',
          minWidth: '200px',
          zIndex: 99999,
          marginTop: '0'
        }}>
          <div className="dropdown-header" style={{
            padding: '12px 16px',
            borderBottom: '1px solid #f0f0f0',
            backgroundColor: '#f8f9fa'
          }}>
            <div style={{ fontWeight: 'bold', color: '#333' }}>
              {user.firstName && user.lastName
                ? `${user.firstName} ${user.lastName}`
                : user.firstName || user.name || 'Usuario'}
            </div>
            <div style={{ fontSize: '12px', color: '#666' }}>{user.email}</div>
          </div>

          <div className="dropdown-items">
            <button
              className="dropdown-item"
              onClick={handleProfileClick}
              style={{
                width: '100%',
                padding: '12px 16px',
                border: 'none',
                background: 'none',
                textAlign: 'left',
                cursor: 'pointer',
                display: 'flex',
                alignItems: 'center',
                gap: '8px',
                color: '#333',
                transition: 'background-color 0.2s'
              }}
              onMouseEnter={(e) => e.target.style.backgroundColor = '#f8f9fa'}
              onMouseLeave={(e) => e.target.style.backgroundColor = 'transparent'}
            >
              <User size={16} /> {t('nav.profile')}
            </button>

            <button
              className="dropdown-item"
              onClick={handleOrdersClick}
              style={{
                width: '100%',
                padding: '12px 16px',
                border: 'none',
                background: 'none',
                textAlign: 'left',
                cursor: 'pointer',
                display: 'flex',
                alignItems: 'center',
                gap: '8px',
                color: '#333',
                transition: 'background-color 0.2s'
              }}
              onMouseEnter={(e) => e.target.style.backgroundColor = '#f8f9fa'}
              onMouseLeave={(e) => e.target.style.backgroundColor = 'transparent'}
            >
              <Package size={16} /> {t('nav.orders')}
            </button>

            {isChef && (
              <button
                className="dropdown-item"
                onClick={handleReviewsClick}
                style={{
                  width: '100%',
                  padding: '12px 16px',
                  border: 'none',
                  background: 'none',
                  textAlign: 'left',
                  cursor: 'pointer',
                  display: 'flex',
                  alignItems: 'center',
                  gap: '8px',
                  color: '#333',
                  transition: 'background-color 0.2s'
                }}
                onMouseEnter={(e) => e.target.style.backgroundColor = '#f8f9fa'}
                onMouseLeave={(e) => e.target.style.backgroundColor = 'transparent'}
              >
                <MessageSquare size={16} /> {t('nav.myReviews')}
              </button>
            )}

            <button
              className="dropdown-item"
              onClick={handleSettingsClick}
              style={{
                width: '100%',
                padding: '12px 16px',
                border: 'none',
                background: 'none',
                textAlign: 'left',
                cursor: 'pointer',
                display: 'flex',
                alignItems: 'center',
                gap: '8px',
                color: '#333',
                transition: 'background-color 0.2s'
              }}
              onMouseEnter={(e) => e.target.style.backgroundColor = '#f8f9fa'}
              onMouseLeave={(e) => e.target.style.backgroundColor = 'transparent'}
            >
              <Settings size={16} /> {t('nav.settings')}
            </button>

            <div style={{ borderTop: '1px solid #f0f0f0', margin: '4px 0' }}></div>

            <button
              className="dropdown-item"
              onClick={onLogout}
              style={{
                width: '100%',
                padding: '12px 16px',
                border: 'none',
                background: 'none',
                textAlign: 'left',
                cursor: 'pointer',
                display: 'flex',
                alignItems: 'center',
                gap: '8px',
                color: '#dc3545',
                transition: 'background-color 0.2s'
              }}
              onMouseEnter={(e) => e.target.style.backgroundColor = '#f8f9fa'}
              onMouseLeave={(e) => e.target.style.backgroundColor = 'transparent'}
            >
              <LogOut size={16} /> {t('nav.logout')}
            </button>
          </div>
        </div>,
        document.body
      )}
    </div>
  );
};

export default UserDropdown;
