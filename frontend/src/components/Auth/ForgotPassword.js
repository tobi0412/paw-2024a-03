import React, { useState } from 'react';
import { apiService } from '../../services/apiService';
import './Login.css';

const ForgotPassword = () => {
    const [email, setEmail] = useState('');
    const [message, setMessage] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError('');
        setMessage('');

        try {
            await apiService.request({
                method: 'POST',
                url: '/users/',
                data: { email },
                headers: {
                    'Content-Type': 'application/vnd.lunchbox.users.password.reset.request.v1+json'
                }
            });
            setMessage('Recibirás un correo con instrucciones para restablecer tu contraseña.');
        } catch (err) {
            setError('Ocurrió un error. Por favor intenta nuevamente.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-card">
                <div className="auth-header">
                    <h1>Recuperar Contraseña</h1>
                    <p>Ingresa tu email para recibir instrucciones.</p>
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
                        <label htmlFor="email">Email</label>
                        <input
                            type="email"
                            id="email"
                            className={error ? 'error' : ''}
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            placeholder="tu@email.com"
                            required
                            disabled={loading}
                        />
                    </div>
                    <button type="submit" className="auth-button" disabled={loading}>
                        {loading ? (
                            <>
                                <div className="button-spinner"></div>
                                Enviando...
                            </>
                        ) : (
                            'Enviar'
                        )}
                    </button>
                </form>

                <div className="auth-footer">
                    <p>
                        <a href="#/login" className="link-button" style={{ textDecoration: 'none' }}>
                            Volver al Login
                        </a>
                    </p>
                </div>
            </div>
        </div>
    );
};

export default ForgotPassword;
