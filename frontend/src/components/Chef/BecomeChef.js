import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import './BecomeChef.css';
import CachedImage from '../Common/CachedImage';
import { apiService } from '../../services/apiService';
import { fixEncodingArray } from '../../utils/encodingUtils';
import { getResourceKey, ensureNeighborhoodUri } from '../../utils/resourceHelpers';

const getNeighborhoodValue = (neighborhood, fallback = '') => {
  if (!neighborhood && neighborhood !== 0) return fallback;
  if (typeof neighborhood === 'string') return neighborhood;
  if (typeof neighborhood === 'number') return String(neighborhood);
  const uri = ensureNeighborhoodUri(neighborhood);
  if (uri) return uri;
  return fallback;
};

const BecomeChef = ({ user, onBack }) => {
  const { t } = useTranslation();
  const [formData, setFormData] = useState({
    neighborhood: '',
    address: '',
    description: '',
    cash: false,
    transfer: false,
    cbu: '',
    image: null
  });
  const [neighborhoods, setNeighborhoods] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [isLoadingNeighborhoods, setIsLoadingNeighborhoods] = useState(true);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);
  const [validationErrors, setValidationErrors] = useState({});
  const [imagePreview, setImagePreview] = useState(null);

  // Cargar barrios
  useEffect(() => {
    const loadNeighborhoods = async () => {
      try {
        const data = await apiService.getNeighborhoods();
        const correctedData = fixEncodingArray(data, 'name');
        setNeighborhoods(correctedData);
      } catch (error) {
        console.error('Error loading neighborhoods:', error);
        setError(t('messages.errorLoadingNeighborhoods'));
      } finally {
        setIsLoadingNeighborhoods(false);
      }
    };

    loadNeighborhoods();
  }, []);

  const handleChange = (e) => {
    const { name, value, type, checked, files } = e.target;

    if (type === 'file') {
      const file = files[0] || null;
      setFormData(prev => ({
        ...prev,
        [name]: file
      }));

      // Crear preview de la imagen
      if (file) {
        const reader = new FileReader();
        reader.onload = (event) => setImagePreview(event.target.result);
        reader.readAsDataURL(file);
      } else {
        setImagePreview(null);
      }
    } else {
      setFormData(prev => ({
        ...prev,
        [name]: type === 'checkbox' ? checked : value
      }));
    }

    if (validationErrors[name]) {
      setValidationErrors(prev => ({
        ...prev,
        [name]: ''
      }));
    }
  };

  const validateForm = () => {
    const errors = {};

    if (!formData.neighborhood) {
      errors.neighborhood = t('becomeChef.errors.neighborhoodRequired');
    }

    if (!formData.address.trim()) {
      errors.address = t('becomeChef.errors.addressRequired');
    }

    if (!formData.image) {
      errors.image = t('messages.profileImageRequired');
    }

    if (!formData.description.trim()) {
      errors.description = t('becomeChef.errors.descriptionRequired');
    }

    if (!formData.cash && !formData.transfer) {
      errors.payment = t('becomeChef.errors.paymentRequired');
    }

    if (formData.transfer && !formData.cbu.trim()) {
      errors.cbu = t('becomeChef.errors.cbuRequired');
    }

    setValidationErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!validateForm()) {
      return;
    }

    setIsLoading(true);
    setError(null);

    try {
      const userRef = user?.self || user;
      const result = await apiService.registerChef(userRef, formData);

      if (result) {
        setSuccess(true);

        if (window.updateUserState) {
          window.updateUserState({ ...user, isChef: true });
        }
        setTimeout(() => {
          window.location.hash = '#/';
        }, 2000);
      } else {
        setError(t('becomeChef.errors.registrationFailed'));
      }
    } catch (err) {
      if (err.response?.data?.error) {
        setError(err.response.data.error);
      } else {
        setError(t('becomeChef.errors.registrationFailed'));
      }
    } finally {
      setIsLoading(false);
    }
  };

  if (success) {
    return (
      <div className="become-chef-success">
        <div className="success-content">
          <div className="success-icon">🎉</div>
          <h2>{t('becomeChef.successTitle')}</h2>
          <p>{t('becomeChef.successMessage1')}</p>
          <p>{t('becomeChef.successMessage2')}</p>
          <div className="success-loading">
            <div className="loading-spinner"></div>
            <p>{t('becomeChef.redirecting')}</p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="become-chef-container">
      <div className="become-chef-content">
        <div className="become-chef-header">
          <h1>👨‍🍳 {t('becomeChef.title')}</h1>
          <p>{t('becomeChef.subtitle')}</p>
        </div>

        <form onSubmit={handleSubmit} className="become-chef-form">
          {error && (
            <div className="error-message" style={{
              color: 'var(--color-danger)',
              marginBottom: 'var(--space-5)',
              padding: 'var(--space-3) var(--space-4)',
              background: 'rgba(220, 53, 69, 0.1)',
              border: '1px solid var(--color-danger)',
              borderRadius: 'var(--border-radius-base)',
              fontSize: 'var(--font-size-sm)',
              fontWeight: 'var(--font-weight-medium)'
            }}>
              {error}
            </div>
          )}

          <div className="form-group">
            <label htmlFor="neighborhood">{t('becomeChef.neighborhood')}</label>
            <select
              id="neighborhood"
              name="neighborhood"
              value={formData.neighborhood}
              onChange={handleChange}
              className={validationErrors.neighborhood ? 'error' : ''}
              disabled={isLoading || isLoadingNeighborhoods}
              required
            >
              <option value="">{t('becomeChef.selectNeighborhood')}</option>
              {neighborhoods.map((neighborhood, idx) => {
                const optionValue =
                  ensureNeighborhoodUri(neighborhood) ||
                  `neighborhood-${idx}`;
                return (
                  <option key={getResourceKey(neighborhood, idx)} value={optionValue}>
                    {neighborhood.name}
                  </option>
                );
              })}
            </select>
            {validationErrors.neighborhood && (
              <span className="field-error">{validationErrors.neighborhood}</span>
            )}
          </div>

          <div className="form-group">
            <label htmlFor="address">{t('becomeChef.address')}</label>
            <input
              type="text"
              id="address"
              name="address"
              value={formData.address}
              onChange={handleChange}
              className={validationErrors.address ? 'error' : ''}
              disabled={isLoading}
              required
            />
            {validationErrors.address && (
              <span className="field-error">{validationErrors.address}</span>
            )}
          </div>

          <div className="form-group">
            <label htmlFor="image">{t('becomeChef.profileImage')}</label>
            <input
              type="file"
              id="image"
              name="image"
              onChange={handleChange}
              accept="image/*"
              disabled={isLoading}
              className={validationErrors.image ? 'error' : ''}
              required
            />
            <small style={{ color: '#666', fontSize: '0.85rem' }}>
              {t('becomeChef.imageHint')}
            </small>
            {validationErrors.image && (
              <span className="field-error">{validationErrors.image}</span>
            )}
            {imagePreview && (
              <div className="image-preview-container">
                <div className="image-preview-wrapper">
                  <CachedImage src={imagePreview} alt={t('becomeChef.profileImagePreview')} />
                  <button
                    type="button"
                    className="remove-image-btn"
                    onClick={() => {
                      setFormData(prev => ({ ...prev, image: null }));
                      setImagePreview(null);
                      const fileInput = document.getElementById('image');
                      if (fileInput) fileInput.value = '';
                    }}
                    disabled={isLoading}
                  >
                    ✕
                  </button>
                </div>
              </div>
            )}
          </div>

          <div className="form-group">
            <label htmlFor="description">{t('becomeChef.description')}</label>
            <textarea
              id="description"
              name="description"
              value={formData.description}
              onChange={handleChange}
              className={validationErrors.description ? 'error' : ''}
              rows="4"
              disabled={isLoading}
              required
            />
            {validationErrors.description && (
              <span className="field-error">{validationErrors.description}</span>
            )}
          </div>

          <div className="form-group">
            <label>{t('becomeChef.paymentMethods')}</label>
            <div className="payment-methods">
              <label className="checkbox-label">
                <input
                  type="checkbox"
                  name="cash"
                  checked={formData.cash}
                  onChange={handleChange}
                  disabled={isLoading}
                />
                <span>{t('becomeChef.cash')}</span>
              </label>
              <label className="checkbox-label">
                <input
                  type="checkbox"
                  name="transfer"
                  checked={formData.transfer}
                  onChange={handleChange}
                  disabled={isLoading}
                />
                <span>{t('becomeChef.transfer')}</span>
              </label>
            </div>
            {validationErrors.payment && (
              <span className="field-error">{validationErrors.payment}</span>
            )}
          </div>

          {formData.transfer && (
            <div className="form-group">
              <label htmlFor="cbu">{t('becomeChef.cbu')}</label>
              <input
                type="text"
                id="cbu"
                name="cbu"
                value={formData.cbu}
                onChange={handleChange}
                className={validationErrors.cbu ? 'error' : ''}
                disabled={isLoading}
              />
              {validationErrors.cbu && (
                <span className="field-error">{validationErrors.cbu}</span>
              )}
            </div>
          )}

          <div className="form-actions">
            <button
              type="button"
              className="cancel-button"
              onClick={onBack}
              style={{
                background: '#6c757d',
                color: 'white',
                border: 'none',
                padding: '12px 24px',
                borderRadius: '6px',
                cursor: 'pointer',
                fontSize: '16px',
                marginRight: '10px'
              }}
            >
              {t('becomeChef.cancel')}
            </button>
            <button
              type="submit"
              className="submit-button"
              disabled={isLoading}
              style={{
                background: '#ff0101',
                color: 'white',
                border: 'none',
                padding: '12px 24px',
                borderRadius: '6px',
                cursor: 'pointer',
                fontSize: '16px',
                opacity: isLoading ? 0.7 : 1
              }}
            >
              {isLoading ? t('becomeChef.submitting') : t('becomeChef.submit')}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default BecomeChef;
