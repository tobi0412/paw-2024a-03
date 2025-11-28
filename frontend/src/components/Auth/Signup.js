import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Eye, EyeOff } from 'lucide-react';
import './Login.css'; // Reutilizamos los mismos estilos
import authService from '../../services/authService';

const Signup = ({ onSignup, onSwitchToLogin }) => {
  const { t } = useTranslation();
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    email: '',
    countryCode: '+54',
    phone: '',
    password: '',
    repeatPassword: ''
  });
  const [errors, setErrors] = useState({});
  const [isLoading, setIsLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [showRepeatPassword, setShowRepeatPassword] = useState(false);

  // Lista de códigos de país más comunes
  const countryCodes = [
    { code: '+54', country: 'Argentina' },
    { code: '+55', country: 'Brasil' },
    { code: '+56', country: 'Chile' },
    { code: '+57', country: 'Colombia' },
    { code: '+52', country: 'México' },
    { code: '+51', country: 'Perú' },
    { code: '+598', country: 'Uruguay' },
    { code: '+1', country: 'Estados Unidos' },
    { code: '+34', country: 'España' },
    { code: '+39', country: 'Italia' },
    { code: '+33', country: 'Francia' },
    { code: '+49', country: 'Alemania' },
    { code: '+44', country: 'Reino Unido' }
  ];

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    // Limpiar error cuando el usuario empiece a escribir
    if (errors[name]) {
      setErrors(prev => ({
        ...prev,
        [name]: ''
      }));
    }
  };

  const validateForm = () => {
    const newErrors = {};

    if (!formData.firstName.trim()) {
      newErrors.firstName = t('auth.signup.errors.firstNameRequired');
    } else if (formData.firstName.trim().length < 3) {
      newErrors.firstName = t('auth.signup.errors.firstNameShort');
    } else if (!/^[a-zA-ZáéíóúÁÉÍÓÚÑ ]+$/.test(formData.firstName)) {
      newErrors.firstName = t('auth.signup.errors.firstNameInvalid');
    }

    if (!formData.lastName.trim()) {
      newErrors.lastName = t('auth.signup.errors.lastNameRequired');
    } else if (formData.lastName.trim().length < 3) {
      newErrors.lastName = t('auth.signup.errors.lastNameShort');
    } else if (!/^[a-zA-ZáéíóúÁÉÍÓÚÑ ]+$/.test(formData.lastName)) {
      newErrors.lastName = t('auth.signup.errors.lastNameInvalid');
    }

    if (!formData.email) {
      newErrors.email = t('auth.signup.errors.emailRequired');
    } else if (!/\S+@\S+\.\S+/.test(formData.email)) {
      newErrors.email = t('auth.signup.errors.emailInvalid');
    }

    if (!formData.phone) {
      newErrors.phone = t('auth.signup.errors.phoneRequired');
    } else if (!/^\d{8,12}$/.test(formData.phone)) {
      newErrors.phone = t('auth.signup.errors.phoneInvalid');
    }

    if (!formData.password) {
      newErrors.password = t('auth.signup.errors.passwordRequired');
    } else if (formData.password.length < 8) {
      newErrors.password = t('auth.signup.errors.passwordShort');
    }

    if (!formData.repeatPassword) {
      newErrors.repeatPassword = t('auth.signup.errors.repeatPasswordRequired');
    } else if (formData.password !== formData.repeatPassword) {
      newErrors.repeatPassword = t('auth.signup.errors.passwordMismatch');
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!validateForm()) {
      return;
    }

    setIsLoading(true);

    try {
      // Usar el servicio de autenticación para hacer signup
      const result = await authService.signup({
        firstName: formData.firstName,
        lastName: formData.lastName,
        email: formData.email,
        phone: `${formData.countryCode}${formData.phone}`,
        password: formData.password,
        repeatPassword: formData.repeatPassword
      });

      if (result.success) {
        // Notificar al componente padre sobre el signup exitoso
        onSignup({
          self: result.user?.self || null,
          name: result.user?.firstName || '',
          email: formData.email,
          isChef: result.user?.chef || result.user?.isChef || false,
          password: formData.password
        });
      } else {
        setErrors({ general: result.error || t('auth.signup.errors.signupFailed') });
      }

    } catch (error) {
      setErrors({ general: t('auth.signup.errors.signupFailed') });
      console.error('Signup error:', error);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-card">
        <div className="auth-header">
          <h1>{t('auth.signup.title')}</h1>
          <p>{t('auth.signup.subtitle')}</p>
        </div>

        <form onSubmit={handleSubmit} className="auth-form">
          {errors.general && (
            <div className="error-message">
              {errors.general}
            </div>
          )}

          <div className="form-group">
            <label htmlFor="firstName">{t('auth.signup.firstName')}</label>
            <input
              type="text"
              id="firstName"
              name="firstName"
              value={formData.firstName}
              onChange={handleChange}
              className={errors.firstName ? 'error' : ''}
              disabled={isLoading}
            />
            {errors.firstName && <span className="field-error">{errors.firstName}</span>}
          </div>

          <div className="form-group">
            <label htmlFor="lastName">{t('auth.signup.lastName')}</label>
            <input
              type="text"
              id="lastName"
              name="lastName"
              value={formData.lastName}
              onChange={handleChange}
              className={errors.lastName ? 'error' : ''}
              disabled={isLoading}
            />
            {errors.lastName && <span className="field-error">{errors.lastName}</span>}
          </div>

          <div className="form-group">
            <label htmlFor="email">{t('auth.signup.email')}</label>
            <input
              type="email"
              id="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              className={errors.email ? 'error' : ''}
              disabled={isLoading}
            />
            {errors.email && <span className="field-error">{errors.email}</span>}
          </div>

          <div className="form-group">
            <label htmlFor="phone">{t('auth.signup.phone')}</label>
            <div className="phone-input-container">
              <select
                name="countryCode"
                value={formData.countryCode}
                onChange={handleChange}
                className="country-code-select"
                disabled={isLoading}
              >
                {countryCodes.map((country) => (
                  <option key={country.code} value={country.code}>
                    {country.code}
                  </option>
                ))}
              </select>
              <input
                type="tel"
                id="phone"
                name="phone"
                value={formData.phone}
                onChange={handleChange}
                className={`phone-input ${errors.phone ? 'error' : ''}`}
                disabled={isLoading}
              />
            </div>
            {errors.phone && <span className="field-error">{errors.phone}</span>}
          </div>

          <div className="form-group">
            <label htmlFor="password">{t('auth.signup.password')}</label>
            <div className="password-input-container">
              <input
                type={showPassword ? "text" : "password"}
                id="password"
                name="password"
                value={formData.password}
                onChange={handleChange}
                className={`password-input ${formData.password ? 'with-toggle' : ''} ${errors.password ? 'error' : ''}`}
                disabled={isLoading}
              />
              {formData.password && (
                <button
                  type="button"
                  className="password-toggle"
                  onClick={() => setShowPassword(!showPassword)}
                  disabled={isLoading}
                  aria-label={showPassword ? t('auth.signup.hidePassword') : t('auth.signup.showPassword')}
                >
                  {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                </button>
              )}
            </div>
            {errors.password && <span className="field-error">{errors.password}</span>}
          </div>

          <div className="form-group">
            <label htmlFor="repeatPassword">{t('auth.signup.repeatPassword')}</label>
            <div className="password-input-container">
              <input
                type={showRepeatPassword ? "text" : "password"}
                id="repeatPassword"
                name="repeatPassword"
                value={formData.repeatPassword}
                onChange={handleChange}
                className={`password-input ${formData.repeatPassword ? 'with-toggle' : ''} ${errors.repeatPassword ? 'error' : ''}`}
                disabled={isLoading}
              />
              {formData.repeatPassword && (
                <button
                  type="button"
                  className="password-toggle"
                  onClick={() => setShowRepeatPassword(!showRepeatPassword)}
                  disabled={isLoading}
                  aria-label={showRepeatPassword ? t('auth.signup.hidePassword') : t('auth.signup.showPassword')}
                >
                  {showRepeatPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                </button>
              )}
            </div>
            {errors.repeatPassword && <span className="field-error">{errors.repeatPassword}</span>}
          </div>


          <button
            type="submit"
            className="auth-button"
            disabled={isLoading}
          >
            {isLoading ? (
              <>
                <div className="button-spinner"></div>
                {t('auth.signup.loading')}
              </>
            ) : (
              t('auth.signup.submit')
            )}
          </button>
        </form>

        <div className="auth-footer">
          <p>
            {t('auth.signup.hasAccount')}{' '}
            <button
              type="button"
              className="link-button"
              onClick={onSwitchToLogin}
              disabled={isLoading}
            >
              {t('auth.signup.loginLink')}
            </button>
          </p>
        </div>
      </div>
    </div>
  );
};

export default Signup;
