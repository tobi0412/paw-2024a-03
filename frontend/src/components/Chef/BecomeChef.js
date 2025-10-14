import React, { useState } from 'react';
import './BecomeChef.css';

const BecomeChef = ({ user, onBack }) => {
  const [formData, setFormData] = useState({
    neighborhoodId: '',
    address: '',
    description: '',
    cash: false,
    transfer: false,
    cbu: ''
  });
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);
    setError(null);

    try {
      // TODO: Implementar llamada a la API para registrar chef
      await new Promise(resolve => setTimeout(resolve, 2000)); // Simular llamada
      setSuccess(true);
    } catch (err) {
      setError('Error al registrarse como chef. Intenta nuevamente.');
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
          <p>Tu solicitud para ser chef ha sido enviada correctamente.</p>
          <p>Te contactaremos pronto para completar el proceso.</p>
          <button 
            className="back-button"
            onClick={onBack}
            style={{
              background: '#ff0101',
              color: 'white',
              border: 'none',
              padding: '12px 24px',
              borderRadius: '6px',
              cursor: 'pointer',
              fontSize: '16px',
              marginTop: '20px'
            }}
          >
            Volver al inicio
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="become-chef-container">
      <div className="become-chef-content">
        <div className="become-chef-header">
          <h1>👨‍🍳 Quiero ser Chef</h1>
          <p>Únete a nuestra comunidad de chefs y comparte tus deliciosos platos</p>
        </div>

        <form onSubmit={handleSubmit} className="become-chef-form">
          {error && (
            <div className="error-message" style={{ color: '#dc3545', marginBottom: '20px' }}>
              {error}
            </div>
          )}

          <div className="form-group">
            <label htmlFor="address">Dirección de cocina</label>
            <input
              type="text"
              id="address"
              name="address"
              value={formData.address}
              onChange={handleChange}
              placeholder="Ingresa tu dirección completa"
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="description">Descripción de tu cocina</label>
            <textarea
              id="description"
              name="description"
              value={formData.description}
              onChange={handleChange}
              placeholder="Cuéntanos sobre tu estilo culinario, especialidades, etc."
              rows="4"
              required
            />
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
                />
                <span>Efectivo</span>
              </label>
              <label className="checkbox-label">
                <input
                  type="checkbox"
                  name="transfer"
                  checked={formData.transfer}
                  onChange={handleChange}
                />
                <span>Transferencia bancaria</span>
              </label>
            </div>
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
                placeholder="Ingresa tu CBU"
                pattern="[0-9]{22}"
                title="El CBU debe tener 22 dígitos"
              />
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
              {isLoading ? 'Enviando...' : 'Enviar solicitud'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default BecomeChef;
