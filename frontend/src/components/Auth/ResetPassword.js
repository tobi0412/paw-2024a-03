import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Eye, EyeOff } from 'lucide-react';
import { apiService } from '../../services/apiService';
import './Login.css';

const ResetPassword = () => {
    const { t } = useTranslation();
    const [password, setPassword] = useState('');
    const [repeatPassword, setRepeatPassword] = useState('');
    const [token, setToken] = useState('');
    const [userId, setUserId] = useState(null);
    const [message, setMessage] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const [showPassword, setShowPassword] = useState(false);
    const [validatingToken, setValidatingToken] = useState(true);
    const [isTokenValid, setIsTokenValid] = useState(false);

    useEffect(() => {
        const validateToken = async () => {
            const urlParams = new URLSearchParams(window.location.hash.split('?')[1]);
            const tokenParam = urlParams.get('token');

            if (!tokenParam) {
                setError(t('auth.resetPassword.errors.invalidToken'));
                setValidatingToken(false);
                return;
            }

            setToken(tokenParam);

            try {
                const response = await apiService.request({
                    method: 'GET',
                    url: `/users/?token=${tokenParam}`,
                    headers: {
                        'Accept': 'application/vnd.lunchbox.users.token.validation.v1+json'
                    }
                });

                // El endpoint ahora devuelve { userId, valid }
                if (response.data && response.data.valid && response.data.userId) {
                    setUserId(response.data.userId);
                    setIsTokenValid(true);
                } else {
                    setError(t('auth.resetPassword.errors.invalidToken'));
                    setIsTokenValid(false);
                }
            } catch (err) {
                setError(t('auth.resetPassword.errors.invalidToken'));
                setIsTokenValid(false);
            } finally {
                setValidatingToken(false);
            }
        };

        validateToken();
    }, []);

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (password !== repeatPassword) {
            setError(t('auth.resetPassword.errors.passwordMismatch'));
            return;
        }

        setLoading(true);
        setError('');
        setMessage('');

        try {
            // Usar PATCH con el mime type específico para resetear la contraseña
            await apiService.request({
                method: 'PATCH',
                url: `/users/${userId}`,
                data: { token, password, repeatPassword },
                headers: {
                    'Content-Type': 'application/vnd.lunchbox.users.password.reset.v1+json'
                }
            });
            setMessage(t('auth.resetPassword.successMessage'));
            setTimeout(() => {
                window.location.hash = '#/login';
            }, 3000);
        } catch (err) {
            setError(err.response?.data?.error || err.response?.data || t('auth.resetPassword.errors.resetFailed'));
        } finally {
            setLoading(false);
        }
    };

    if (validatingToken) {
        return (
            <div className="auth-container">
                <div className="auth-card">
                    <div className="auth-header">
                        <h1>{t('auth.resetPassword.validating')}</h1>
                        <div className="button-spinner" style={{ margin: '20px auto' }}></div>
                    </div>
                </div>
            </div>
        );
    }

    if (!isTokenValid) {
        return (
            <div className="auth-container">
                <div className="auth-card">
                    <div className="error-message">{error}</div>
                    <div className="auth-footer">
                        <p>
                            <a href="#/login" className="link-button" style={{ textDecoration: 'none' }}>
                                {t('auth.resetPassword.backToLogin')}
                            </a>
                        </p>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="auth-container">
            <div className="auth-card">
                <div className="auth-header">
                    <h1>{t('auth.resetPassword.title')}</h1>
                    <p>{t('auth.resetPassword.subtitle')}</p>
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

                <form onSubmit={handleSubmit} className="auth-form">
                    <div className="form-group">
                        <label htmlFor="password">{t('auth.resetPassword.newPassword')}</label>
                        <div className="password-input-container">
                            <input
                                type={showPassword ? "text" : "password"}
                                id="password"
                                className={`password-input ${password ? 'with-toggle' : ''}`}
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                                minLength={8}
                                disabled={loading}
                            />
                            {password && (
                                <button
                                    type="button"
                                    className="password-toggle"
                                    onClick={() => setShowPassword(!showPassword)}
                                    disabled={loading}
                                    aria-label={showPassword ? t('auth.resetPassword.hidePassword') : t('auth.resetPassword.showPassword')}
                                >
                                    {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                                </button>
                            )}
                        </div>
                    </div>
                    <div className="form-group">
                        <label htmlFor="repeatPassword">{t('auth.resetPassword.repeatPassword')}</label>
                        <div className="password-input-container">
                            <input
                                type={showPassword ? "text" : "password"}
                                id="repeatPassword"
                                className="password-input"
                                value={repeatPassword}
                                onChange={(e) => setRepeatPassword(e.target.value)}
                                required
                                minLength={8}
                                disabled={loading}
                            />
                        </div>
                    </div>
                    <button type="submit" className="auth-button" disabled={loading}>
                        {loading ? (
                            <>
                                <div className="button-spinner"></div>
                                {t('auth.resetPassword.loading')}
                            </>
                        ) : (
                            t('auth.resetPassword.submit')
                        )}
                    </button>
                </form>
            </div>
        </div>
    );
};

export default ResetPassword;
