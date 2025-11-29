import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { User } from 'lucide-react';
import './MyProfile.css';
import { apiService } from '../../services/apiService';
import { fixEncodingArray, fixEncoding } from '../../utils/encodingUtils';
import { getResourceKey, ensureNeighborhoodUri } from '../../utils/resourceHelpers';

const getNeighborhoodValue = (neighborhood, fallback = '') => {
  if (!neighborhood && neighborhood !== 0) return fallback;
  if (typeof neighborhood === 'string') return neighborhood;
  if (typeof neighborhood === 'number') return String(neighborhood);
  const uri = ensureNeighborhoodUri(neighborhood);
  if (uri) return uri;
  return fallback;
};

const MyProfile = ({ user, onBack }) => {
  const { t } = useTranslation();
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    phone: '',
    // Campos específicos de chef
    address: '',
    description: '',
    neighborhood: '',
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

  // Cargar datos del usuario y barrios al montar el componente
  useEffect(() => {
    const loadData = async () => {
      try {
        // Cargar datos del usuario actual
        const currentUser = await apiService.getCurrentUser();
        
        // Cargar barrios si es chef
        if (currentUser && (currentUser.chef || currentUser.isChef)) {
          const neighborhoodsData = await apiService.getNeighborhoods();
          const correctedNeighborhoods = fixEncodingArray(neighborhoodsData, 'name');
          setNeighborhoods(correctedNeighborhoods);
          
          // Cargar datos completos del chef
          try {
            const chefData = await apiService.getCurrentChef();
            setFormData({
              firstName: fixEncoding(chefData.firstName || currentUser.firstName || ''),
              lastName: fixEncoding(chefData.lastName || currentUser.lastName || ''),
              phone: chefData.phone || chefData.phoneNumber || currentUser.phone || '',
              address: fixEncoding(chefData.address || ''),
              description: fixEncoding(chefData.description || ''),
              neighborhood:
                getNeighborhoodValue(chefData.neighborhood) ||
                '',
              cash: chefData.cash !== undefined ? chefData.cash : false,
              transfer: chefData.transfer !== undefined ? chefData.transfer : false,
              cbu: chefData.cbu || '',
              image: null
            });
          } catch (chefError) {
            console.error('Error loading chef data:', chefError);
            // Si falla cargar datos del chef, usar solo datos básicos del usuario
            setFormData({
              firstName: fixEncoding(currentUser.firstName || ''),
              lastName: fixEncoding(currentUser.lastName || ''),
              phone: currentUser.phone || '',
              address: '',
              description: '',
              neighborhood: '',
              cash: false,
              transfer: false,
              cbu: '',
              image: null
            });
          }
        } else {
          // Usuario normal, solo datos básicos
          setFormData({
            firstName: fixEncoding(currentUser.firstName || ''),
            lastName: fixEncoding(currentUser.lastName || ''),
            phone: currentUser.phone || '',
            address: '',
            description: '',
            neighborhood: '',
            cash: false,
            transfer: false,
            cbu: '',
            image: null
          });
        }
      } catch (error) {
        console.error('Error loading user data:', error);
        setError('Error al cargar los datos del usuario.');
      } finally {
        setIsLoadingNeighborhoods(false);
      }
    };

    loadData();
  }, []);

  const handleChange = (e) => {
    const { name, value, type, checked, files } = e.target;
    
    if (type === 'file') {
      setFormData(prev => ({
        ...prev,
        [name]: files[0] || null
      }));
    } else {
      setFormData(prev => ({
        ...prev,
        [name]: type === 'checkbox' ? checked : value
      }));
    }

    // Limpiar errores de validación cuando el usuario modifica el campo
    if (validationErrors[name]) {
      setValidationErrors(prev => ({
        ...prev,
        [name]: ''
      }));
    }
  };

  const validateForm = () => {
    const errors = {};

    if (!formData.firstName.trim()) {
      errors.firstName = t('profile.errors.firstNameRequired');
    } else if (formData.firstName.trim().length < 2) {
      errors.firstName = t('profile.errors.firstNameShort');
    }

    if (!formData.lastName.trim()) {
      errors.lastName = t('profile.errors.lastNameRequired');
    } else if (formData.lastName.trim().length < 2) {
      errors.lastName = t('profile.errors.lastNameShort');
    }

    if (!formData.phone.trim()) {
      errors.phone = t('profile.errors.phoneRequired');
    } else if (!/^(\+\d{1,3})?\d{8,12}$/.test(formData.phone.trim())) {
      errors.phone = t('profile.errors.phoneInvalid');
    }

    // Validaciones específicas para chef
    if (user && (user.isChef || user.chef)) {
      if (!formData.neighborhood) {
        errors.neighborhood = t('profile.errors.neighborhoodRequired');
      }

      if (!formData.address.trim()) {
        errors.address = t('profile.errors.addressRequired');
      } else if (formData.address.trim().length < 10) {
        errors.address = t('profile.errors.addressShort');
      }

      if (!formData.description.trim()) {
        errors.description = t('profile.errors.descriptionRequired');
      } else if (formData.description.trim().length < 20) {
        errors.description = t('profile.errors.descriptionShort');
      }

      if (!formData.cash && !formData.transfer) {
        errors.payment = t('profile.errors.paymentRequired');
      }

      if (formData.transfer && !formData.cbu.trim()) {
        errors.cbu = t('profile.errors.cbuRequired');
      } else if (formData.transfer && formData.cbu.trim() && !/^\d{22}$/.test(formData.cbu.trim())) {
        errors.cbu = t('profile.errors.cbuInvalid');
      }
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
      let result;
      
      if (user && (user.isChef || user.chef)) {
        // Editar perfil de chef
        result = await apiService.editChef(formData);
      } else {
        // Editar perfil de usuario básico
        result = await apiService.editUser({
          firstName: formData.firstName,
          lastName: formData.lastName,
          phone: formData.phone
        });
      }
      
      if (result) {
        setSuccess(true);
        
        // Actualizar el estado del usuario
        if (window.updateUserState) {
          window.updateUserState({ ...user, ...result });
        }
        
        // Redirigir después de 2 segundos
        setTimeout(() => {
          window.location.hash = '#/';
        }, 2000);
      } else {
        setError('Error al actualizar el perfil. Intenta nuevamente.');
      }
    } catch (err) {
      if (err.response?.data?.error) {
        setError(err.response.data.error);
      } else {
        setError('Error al actualizar el perfil. Intenta nuevamente.');
      }
    } finally {
      setIsLoading(false);
    }
  };

  if (success) {
    return (
      <div className="profile-success">
        <div className="success-content">
          <div className="success-icon">✅</div>
          <h2>¡Perfil actualizado!</h2>
          <p>Tu perfil ha sido actualizado exitosamente.</p>
          <div className="success-loading">
            <div className="loading-spinner"></div>
            <p>Redirigiendo...</p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="profile-container">
      <div className="profile-content">
        <div className="profile-header">
          <h1>
            <User size={50} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.5rem' }} />
            {t('profile.title')}
          </h1>
          <p>{t('profile.subtitle')}</p>
        </div>

        <form onSubmit={handleSubmit} className="profile-form">
          {error && (
            <div className="error-message">
              {error}
            </div>
          )}

          {/* Información básica */}
          <div className="form-section">
            <h3>{t('profile.personalInfo')}</h3>
            
            <div className="form-group">
              <label htmlFor="firstName">{t('profile.firstName')}</label>
              <input
                type="text"
                id="firstName"
                name="firstName"
                value={formData.firstName}
                onChange={handleChange}
                className={validationErrors.firstName ? 'error' : ''}
                disabled={isLoading}
                required
              />
              {validationErrors.firstName && (
                <span className="field-error">{validationErrors.firstName}</span>
              )}
            </div>

            <div className="form-group">
              <label htmlFor="lastName">{t('profile.lastName')}</label>
              <input
                type="text"
                id="lastName"
                name="lastName"
                value={formData.lastName}
                onChange={handleChange}
                className={validationErrors.lastName ? 'error' : ''}
                disabled={isLoading}
                required
              />
              {validationErrors.lastName && (
                <span className="field-error">{validationErrors.lastName}</span>
              )}
            </div>

            <div className="form-group">
              <label htmlFor="phone">{t('profile.phone')}</label>
              <input
                type="tel"
                id="phone"
                name="phone"
                value={formData.phone}
                onChange={handleChange}
                className={validationErrors.phone ? 'error' : ''}
                disabled={isLoading}
                required
              />
              {validationErrors.phone && (
                <span className="field-error">{validationErrors.phone}</span>
              )}
            </div>
          </div>

          {/* Información específica de chef */}
          {user && (user.isChef || user.chef) && (
            <div className="form-section">
              <h3>{t('profile.chefInfo')}</h3>
              
              <div className="form-group">
                <label htmlFor="neighborhood">{t('profile.neighborhood')}</label>
                <select
                  id="neighborhood"
                  name="neighborhood"
                  value={formData.neighborhood}
                  onChange={handleChange}
                  className={validationErrors.neighborhood ? 'error' : ''}
                  disabled={isLoading || isLoadingNeighborhoods}
                  required
                >
                  <option value="">Selecciona un barrio</option>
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
                <label htmlFor="address">{t('profile.address')}</label>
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
                <label htmlFor="image">{t('profile.profileImage')}</label>
                <input
                  type="file"
                  id="image"
                  name="image"
                  onChange={handleChange}
                  accept="image/*"
                  disabled={isLoading}
                />
                <small>Formatos aceptados: JPG, PNG. Tamaño máximo: 5MB</small>
              </div>

              <div className="form-group">
                <label htmlFor="description">{t('profile.description')}</label>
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
                <label>{t('profile.paymentMethods')}</label>
                <div className="payment-methods">
                  <label className="checkbox-label">
                    <input
                      type="checkbox"
                      name="cash"
                      checked={formData.cash}
                      onChange={handleChange}
                      disabled={isLoading}
                    />
                    <span>{t('profile.cash')}</span>
                  </label>
                  <label className="checkbox-label">
                    <input
                      type="checkbox"
                      name="transfer"
                      checked={formData.transfer}
                      onChange={handleChange}
                      disabled={isLoading}
                    />
                    <span>{t('profile.transfer')}</span>
                  </label>
                </div>
                {validationErrors.payment && (
                  <span className="field-error">{validationErrors.payment}</span>
                )}
              </div>

              {formData.transfer && (
                <div className="form-group">
                  <label htmlFor="cbu">{t('profile.cbu')}</label>
                  <input
                    type="text"
                    id="cbu"
                    name="cbu"
                    value={formData.cbu}
                    onChange={handleChange}
                    className={validationErrors.cbu ? 'error' : ''}
                    disabled={isLoading}
                    maxLength="22"
                  />
                  {validationErrors.cbu && (
                    <span className="field-error">{validationErrors.cbu}</span>
                  )}
                </div>
              )}
            </div>
          )}

          <div className="form-actions">
            <button
              type="button"
              className="cancel-button"
              onClick={onBack}
              disabled={isLoading}
            >
              {t('profile.cancel')}
            </button>
            <button
              type="submit"
              className="submit-button"
              disabled={isLoading}
            >
              {isLoading ? t('profile.saving') : t('profile.save')}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default MyProfile;
