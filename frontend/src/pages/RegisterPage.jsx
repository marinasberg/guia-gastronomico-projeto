import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import ErrorText from '../components/ErrorText';
import { authApi } from '../services/api';

export default function RegisterPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');

  /* Cadastra e já faz login em seguida. */
  async function onSubmit(e) {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.currentTarget));
    try {
      await authApi.register(data);
      login(await authApi.login({ email: data.email, password: data.password }));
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
      <h1>Criar conta</h1>
      <form className="card form" onSubmit={onSubmit}>
        <label>
          Nome <input type="text" name="name" required maxLength={100} />
        </label>
        <label>
          E-mail{' '}
          <input type="email" name="email" required autoComplete="username" placeholder="voce@exemplo.com" />
        </label>
        <label>
          Senha (mín. 6 caracteres){' '}
          <input type="password" name="password" required minLength={6} autoComplete="new-password" />
        </label>
        <ErrorText message={error} />
        <button className="btn btn-primary" type="submit" style={{ width: '100%' }}>
          Cadastrar
        </button>
        <p className="muted" style={{ textAlign: 'center', margin: '1rem 0 0' }}>
          Já tem conta? <Link to="/login">Entrar</Link>
        </p>
      </form>
    </main>
  );
}
