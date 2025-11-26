import React from 'react';
import { useTranslation } from 'react-i18next';
import LanguageSelector from '../UI/LanguageSelector';
import './Settings.css';

const Settings = ({ onBack }) => {
  const { t } = useTranslation();

  return (
    <div className="settings-page">
      <div className="settings-container">
        <div className="settings-header">
          <button className="settings-back-btn" onClick={onBack}>
            <span className="settings-back-icon">←</span>
            <span>{t('common.back')}</span>
          </button>
          <div className="settings-header-content">
            <div className="settings-header-icon">⚙️</div>
            <h1 className="settings-title">{t('settings.title')}</h1>
          </div>
        </div>

        <div className="settings-content">
          <div className="settings-section">
            <div className="settings-section-header">
              <div className="settings-section-icon">🌐</div>
              <div className="settings-section-header-text">
                <h2 className="settings-section-title">{t('settings.language.title')}</h2>
                <p className="settings-section-description">{t('settings.language.description')}</p>
              </div>
            </div>
            <div className="settings-section-control">
              <LanguageSelector />
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Settings;

