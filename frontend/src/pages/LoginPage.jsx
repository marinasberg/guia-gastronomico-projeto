import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import ErrorText from '../components/ErrorText';
import { authApi } from '../services/api';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');

  async function onSubmit(e) {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.currentTarget));
    try {
      login(await authApi.login(data));
      navigate('/', { replace: true });
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main className="container narrow auth">
      <div className="auth-logo">
        <img src="/logo.svg" alt="PITA.co" />
        <span className="brand-name">
          PITA<span className="brand-dot">.co</span>
        </span>
      </div>
      <h1>Bem-vindo de volta</h1>
      <form className="card form" onSubmit={onSubmit}>
        <label>
          E-mail{' '}
          <input type="email" name="email" required autoComplete="username" placeholder="voce@exemplo.com" />
        </label>
        <label>
          Senha <input type="password" name="password" required autoComplete="current-password" />
        </label>
        <ErrorText message={error} />
        <button className="btn btn-primary" type="submit" style={{ width: '100%' }}>
          Entrar
        </button>
        <p className="muted" style={{ textAlign: 'center', margin: '1rem 0 0' }}>
          Não tem conta? <Link to="/register">Cadastre-se</Link>
        </p>
      </form>
    </main>
  );
}
