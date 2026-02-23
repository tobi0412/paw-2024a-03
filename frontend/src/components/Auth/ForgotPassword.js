import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { apiService } from '../../services/apiService';
import './Login.css';

const ForgotPassword = () => {
    const { t } = useTranslation();
    const [email, setEmail] = useState('');
    const [message, setMessage] = useState('');
    const [error, setError] = useState('');
    const [emailError, setEmailError] = useState('');
    const [loading, setLoading] = useState(false);

    const validateForm = () => {
        if (!email.trim()) {
            setEmailError(t('auth.login.errors.emailRequired'));
            return false;
        }
        if (!/\S+@\S+\.\S+/.test(email)) {
            setEmailError(t('auth.login.errors.emailInvalid'));
            return false;
        }
        setEmailError('');
        return true;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!validateForm()) return;

        setLoading(true);
        setError('');
        setMessage('');
        setEmailError('');

        try {
            await apiService.request({
                method: 'POST',
                url: '/users/',
                data: { email },
                headers: {
                    'Content-Type': 'application/vnd.lunchbox.users.password.reset.request.v1+json'
                }
            });
            setMessage(t('auth.forgotPassword.successMessage'));
        } catch (err) {
            setError(t('auth.forgotPassword.errorMessage'));
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-card">
                <div className="auth-header">
                    <h1>{t('auth.forgotPassword.title')}</h1>
                    <p>{t('auth.forgotPassword.subtitle')}</p>
                </div>

                {message && (
                    <div className="alert alert-success" style={{
                        padding: '1rem',
                        backgroundColor: '#d4edda',
                        color: '#155724',
                        borderRadius: '8px',
                        marginBottom: '1.5rem',
                        border: '1px solid #c3e6cb'
                    }}>
                        {message}
                    </div>
                )}

                {error && (
                    <div className="error-message" style={{ marginBottom: '1.5rem' }}>
                        {error}
                    </div>
                )}

                <form onSubmit={handleSubmit} className="auth-form" noValidate>
                    <div className="form-group">
                        <label htmlFor="email">{t('auth.forgotPassword.email')}</label>
                        <input
                            type="email"
                            id="email"
                            className={emailError ? 'error' : ''}
                            value={email}
                            onChange={(e) => {
                                setEmail(e.target.value);
                                if (emailError) setEmailError('');
                            }}
                            disabled={loading}
                        />
                        {emailError && <span className="field-error">{emailError}</span>}
                    </div>
                    <button type="submit" className="auth-button" disabled={loading}>
                        {loading ? (
                            <>
                                <div className="button-spinner"></div>
                                {t('auth.forgotPassword.loading')}
                            </>
                        ) : (
                            t('auth.forgotPassword.submit')
                        )}
                    </button>
                </form>

                <div className="auth-footer">
                    <p>
                        <a href="#/login" className="link-button" style={{ textDecoration: 'none' }}>
                            {t('auth.forgotPassword.backToLogin')}
                        </a>
                    </p>
                </div>
            </div>
        </div>
    );
};

export default ForgotPassword;
