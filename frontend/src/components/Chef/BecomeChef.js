import React, { useState, useEffect } from 'react';
import './BecomeChef.css';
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

  // Cargar barrios al montar el componente
  useEffect(() => {
    const loadNeighborhoods = async () => {
      try {
        const data = await apiService.getNeighborhoods();
        // Corregir la codificación de los nombres de barrios
        const correctedData = fixEncodingArray(data, 'name');
        setNeighborhoods(correctedData);
      } catch (error) {
        console.error('Error loading neighborhoods:', error);
        setError('Error al cargar los barrios. Intenta recargar la página.');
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

    if (!formData.neighborhood) {
      errors.neighborhood = 'Debes seleccionar un barrio';
    }

    if (!formData.address.trim()) {
      errors.address = 'La dirección es requerida';
    }

    // Validación de imagen obligatoria
    if (!formData.image) {
      errors.image = 'La imagen de perfil es obligatoria';
    }

    if (!formData.description.trim()) {
      errors.description = 'La descripción es requerida';
    }

    if (!formData.cash && !formData.transfer) {
      errors.payment = 'Debes seleccionar al menos un método de pago';
    }

    if (formData.transfer && !formData.cbu.trim()) {
      errors.cbu = 'El CBU es requerido para transferencias bancarias';
    } else if (formData.transfer && formData.cbu.trim() && !/^\d{22}$/.test(formData.cbu.trim())) {
      errors.cbu = 'El CBU debe tener exactamente 22 dígitos';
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
        // Mostrar mensaje de éxito
        setSuccess(true);

        // Actualizar el estado del usuario para reflejar que ahora es chef
        if (window.updateUserState) {
          window.updateUserState({ ...user, isChef: true });
        }

        // Redirigir al inicio después de 2 segundos
        setTimeout(() => {
          window.location.hash = '#/';
        }, 2000);
      } else {
        setError('Error al registrarse como chef. Intenta nuevamente.');
      }
    } catch (err) {
      if (err.response?.data?.error) {
        setError(err.response.data.error);
      } else {
        setError('Error al registrarse como chef. Intenta nuevamente.');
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
          <h2>¡Felicidades!</h2>
          <p>Te has convertido en chef exitosamente.</p>
          <p>Ahora puedes comenzar a vender tus deliciosos platos.</p>
          <div className="success-loading">
            <div className="loading-spinner"></div>
            <p>Redirigiendo al inicio...</p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="become-chef-container">
      <div className="become-chef-content">
        <div className="become-chef-header">
          <h1>👨‍🍳 Convertirse en Chef</h1>
          <p>Completa el formulario para convertirte en chef y comenzar a vender tus platos</p>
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
            <label htmlFor="neighborhood">Barrio</label>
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
            <label htmlFor="address">Dirección de cocina</label>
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
            <label htmlFor="image">Foto de perfil *</label>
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
              Formatos aceptados: JPG, PNG. Tamaño máximo: 5MB
            </small>
            {validationErrors.image && (
              <span className="field-error">{validationErrors.image}</span>
            )}
            {imagePreview && (
              <div className="image-preview-container">
                <div className="image-preview-wrapper">
                  <img src={imagePreview} alt="Vista previa de la foto de perfil" />
                  <button
                    type="button"
                    className="remove-image-btn"
                    onClick={() => {
                      setFormData(prev => ({ ...prev, image: null }));
                      setImagePreview(null);
                      // Limpiar el input file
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
            <label htmlFor="description">Descripción de tu cocina</label>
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
            <label>Métodos de pago</label>
            <div className="payment-methods">
              <label className="checkbox-label">
                <input
                  type="checkbox"
                  name="cash"
                  checked={formData.cash}
                  onChange={handleChange}
                  disabled={isLoading}
                />
                <span>Efectivo</span>
              </label>
              <label className="checkbox-label">
                <input
                  type="checkbox"
                  name="transfer"
                  checked={formData.transfer}
                  onChange={handleChange}
                  disabled={isLoading}
                />
                <span>Transferencia bancaria</span>
              </label>
            </div>
            {validationErrors.payment && (
              <span className="field-error">{validationErrors.payment}</span>
            )}
          </div>

          {formData.transfer && (
            <div className="form-group">
              <label htmlFor="cbu">CBU (para transferencias)</label>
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
              Cancelar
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
              {isLoading ? 'Convirtiendo en chef...' : 'Convertirse en Chef'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default BecomeChef;
