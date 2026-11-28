import { Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import AuthImage from './AuthImage';
import Icon from './Icon';

/* Barra superior: logo à esquerda (volta para a home); à direita só Perfil e Sair. */
export default function Nav() {
  const { photoUrl, isAuthenticated, logout } = useAuth();

  return (
    <nav className="nav">
      <Link className="brand" to="/" title="Página inicial">
        <img className="brand-logo" src="/logo.svg" alt="PITA.co" />
        <span className="brand-name">
          PITA<span className="brand-dot">.co</span>
        </span>
      </Link>
      <div className="nav-right">
        {isAuthenticated ? (
          <>
            <Link className="nav-link" to="/profile" title="Meu perfil">
              <AuthImage
                src={photoUrl}
                className="avatar-sm"
                placeholder={
                  <span className="avatar-sm placeholder">
                    <Icon name="user" />
                  </span>
                }
              />
              <span>Perfil</span>
            </Link>
            <button className="nav-link" type="button" title="Sair" onClick={logout}>
              <Icon name="logout" />
              <span>Sair</span>
            </button>
          </>
        ) : (
          <Link className="btn btn-primary btn-sm" to="/login">
            Entrar
          </Link>
        )}
      </div>
    </nav>
  );
}
