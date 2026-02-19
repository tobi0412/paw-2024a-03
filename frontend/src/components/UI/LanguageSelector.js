import React, { useState, useRef, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { ChevronDown, Check } from 'lucide-react';
import { apiService } from '../../services/apiService';
import authService from '../../services/authService';
import './LanguageSelector.css';

const LanguageSelector = () => {
  const { i18n, t } = useTranslation();
  const [isOpen, setIsOpen] = useState(false);
  const dropdownRef = useRef(null);

  const languages = [
    { value: 'es', label: t('settings.language.spanish') },
    { value: 'en', label: t('settings.language.english') }
  ];

  const currentLanguage = languages.find(lang => lang.value === i18n.language) || languages[0];

  const changeLanguage = async (lng) => {
    i18n.changeLanguage(lng);
    localStorage.setItem('language', lng);
    setIsOpen(false);

    if (authService.isAuthenticated()) {
      try {
        await apiService.updateUserLanguage(lng);
      } catch (error) {
        console.error('Error al actualizar el idioma en el backend:', error);
        console.error('Detalles del error:', error.response?.data || error.message);
      }
    }
  };

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setIsOpen(false);
      }
    };

    if (isOpen) {
      document.addEventListener('mousedown', handleClickOutside);
    }

    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, [isOpen]);

  return (
    <div className="language-selector" ref={dropdownRef}>
      <button
        className={`language-dropdown ${isOpen ? 'open' : ''}`}
        onClick={() => setIsOpen(!isOpen)}
        aria-haspopup="listbox"
        aria-expanded={isOpen}
      >
        <span className="language-dropdown-text">{currentLanguage.label}</span>
        <ChevronDown size={16} className={`language-dropdown-arrow ${isOpen ? 'open' : ''}`} />
      </button>
      {isOpen && (
        <div className="language-dropdown-menu" role="listbox">
          {languages.map((lang) => (
            <button
              key={lang.value}
              className={`language-dropdown-option ${i18n.language === lang.value ? 'selected' : ''}`}
              onClick={() => changeLanguage(lang.value)}
              role="option"
              aria-selected={i18n.language === lang.value}
            >
              <span>{lang.label}</span>
              {i18n.language === lang.value && <Check size={16} className="check-icon" />}
            </button>
          ))}
        </div>
      )}
    </div>
  );
};

export default LanguageSelector;

