import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import AuthImage from '../components/AuthImage';
import ErrorText from '../components/ErrorText';
import Icon from '../components/Icon';
import { useToast } from '../components/Toast';
import { ROLE_CHIP, ROLE_LABEL } from '../labels';
import { profileApi, usersApi } from '../services/api';

export default function ProfilePage() {
  const { isAdmin } = useAuth();
  const [tab, setTab] = useState('me');

  return (
    <main className="container narrow">
      <Link to="/" className="back">
        <Icon name="back" /> Voltar
      </Link>

      {/* A aba "Usuários" só aparece para ADMIN/MASTER (o backend também bloqueia USER com 403) */}
      <div className="tabs" role="tablist">
        <button className={`tab${tab === 'me' ? ' active' : ''}`} type="button" onClick={() => setTab('me')}>
          <Icon name="user" /> Meu perfil
        </button>
        {isAdmin && (
          <button className={`tab${tab === 'users' ? ' active' : ''}`} type="button" onClick={() => setTab('users')}>
            <Icon name="shield" /> Usuários
          </button>
        )}
      </div>

      {tab === 'me' ? <MyProfile /> : <UsersPanel />}
    </main>
  );
}

/* ===================== ABA: MEU PERFIL ===================== */
function MyProfile() {
  const { isAdmin, updateUser, photoUrl } = useAuth();
  const toast = useToast();
  const [user, setUser] = useState(null);
  const [photoError, setPhotoError] = useState('');
  const [nameError, setNameError] = useState('');
  const [passwordError, setPasswordError] = useState('');

  /* Guarda a versão atualizada no contexto (nav e outras telas usam). */
  const apply = useCallback(
    (u) => {
      setUser(u);
      updateUser(u);
    },
    [updateUser],
  );

  useEffect(() => {
    profileApi.get().then(apply).catch((err) => toast(err.message, true));
  }, [apply, toast]);

  async function onPhotoSubmit(e) {
    e.preventDefault();
    const form = e.currentTarget;
    try {
      apply(await profileApi.updatePhoto(new FormData(form)));
      form.reset();
      setPhotoError('');
      toast('Foto atualizada');
    } catch (err) {
      setPhotoError(err.message);
    }
  }

  async function removePhoto() {
    if (!window.confirm('Remover a foto de perfil?')) return;
    try {
      apply(await profileApi.removePhoto());
      toast('Foto removida');
    } catch (err) {
      toast(err.message, true);
    }
  }

  async function onNameSubmit(e) {
    e.preventDefault();
    try {
      apply(await profileApi.updateName(new FormData(e.currentTarget).get('name')));
      setNameError('');
      toast('Nome atualizado');
    } catch (err) {
      setNameError(err.message);
    }
  }

  async function onPasswordSubmit(e) {
    e.preventDefault();
    const form = e.currentTarget;
    const fd = new FormData(form);
    if (fd.get('newPassword') !== fd.get('confirm')) {
      setPasswordError('A confirmação não confere.');
      return;
    }
    try {
      await profileApi.changePassword(fd.get('currentPassword'), fd.get('newPassword'));
      form.reset();
      setPasswordError('');
      toast('Senha alterada');
    } catch (err) {
      setPasswordError(err.message);
    }
  }

  if (!user) return null;

  return (
    <section>
      <section className="card form">
        <div className="profile-head">
          <AuthImage
            src={photoUrl}
            className="avatar-lg"
            alt="Foto de perfil"
            placeholder={
              <div className="avatar-lg placeholder">
                <Icon name="user" />
              </div>
            }
          />
          <div>
            <h2>{user.name}</h2>
            <p className="meta">
              <Icon name="mail" /> <span>{user.email}</span>
            </p>
            {user.role !== 'USER' && (
              <span className={ROLE_CHIP[user.role]}>
                <Icon name="shield" /> {ROLE_LABEL[user.role]}
              </span>
            )}
          </div>
        </div>
        <form onSubmit={onPhotoSubmit}>
          <label>
            Nova foto (JPEG/PNG/WebP, até 5 MB)
            <input type="file" name="photo" accept="image/jpeg,image/png,image/webp" required />
          </label>
          <ErrorText message={photoError} />
          <div className="row">
            <button className="btn btn-primary" type="submit">
              <Icon name="camera" /> Enviar foto
            </button>
            {user.photoUrl && (
              <button className="btn btn-ghost" type="button" onClick={removePhoto}>
                <Icon name="trash" /> Remover foto
              </button>
            )}
          </div>
        </form>
      </section>

      {isAdmin && (
        <Link className="card card-link" to="/admin">
          <div className="card-body row">
            <span className="avatar-sm placeholder">
              <Icon name="dish" />
            </span>
            <div>
              <strong>Administração de restaurantes</strong>
              <p className="muted" style={{ margin: 0 }}>
                Cadastrar, editar e excluir restaurantes
              </p>
            </div>
          </div>
        </Link>
      )}

      <form className="card form" onSubmit={onNameSubmit}>
        <h2 className="form-title">
          <Icon name="pencil" /> Nome
        </h2>
        <label>
          Nome de exibição <input type="text" name="name" required maxLength={100} defaultValue={user.name} />
        </label>
        <ErrorText message={nameError} />
        <button className="btn btn-primary" type="submit">
          <Icon name="check" /> Salvar nome
        </button>
      </form>

      <form className="card form" onSubmit={onPasswordSubmit}>
        <h2 className="form-title">
          <Icon name="lock" /> Senha
        </h2>
        <label>
          Senha atual <input type="password" name="currentPassword" required autoComplete="current-password" />
        </label>
        <label>
          Nova senha{' '}
          <input type="password" name="newPassword" required minLength={6} maxLength={72} autoComplete="new-password" />
        </label>
        <label>
          Confirmar nova senha <input type="password" name="confirm" required autoComplete="new-password" />
        </label>
        <ErrorText message={passwordError} />
        <button className="btn btn-primary" type="submit">
          <Icon name="lock" /> Trocar senha
        </button>
      </form>
    </section>
  );
}

/* ===================== ABA: USUÁRIOS (ADMIN/MASTER) ===================== */
function UsersPanel() {
  const { isMaster } = useAuth();
  const toast = useToast();
  const [users, setUsers] = useState(null);

  const load = useCallback(async () => {
    setUsers(await usersApi.list());
  }, []);

  useEffect(() => {
    load().catch((err) => toast(err.message, true));
  }, [load, toast]);

  async function promote(id) {
    if (!window.confirm('Tornar este usuário administrador?')) return;
    try {
      await usersApi.promote(id);
      toast('Usuário promovido a administrador');
      await load();
    } catch (err) {
      toast(err.message, true);
    }
  }

  async function demote(id) {
    if (!window.confirm('Remover o perfil de administrador deste usuário?')) return;
    try {
      await usersApi.demote(id);
      toast('Perfil de administrador removido');
      await load();
    } catch (err) {
      toast(err.message, true);
    }
  }

  return (
    <section className="card">
      <h2 className="form-title">
        <Icon name="shield" /> Usuários cadastrados
      </h2>
      <p className="muted">
        {isMaster
          ? 'Você vê todos os usuários e pode promover ou remover administradores.'
          : 'Você vê os usuários comuns e pode promovê-los a administrador.'}
      </p>
      {users && users.length === 0 && (
        <p className="empty">
          <Icon name="user" />
          Nenhum usuário para exibir.
        </p>
      )}
      <div>
        {users?.map((u) => (
          <div key={u.id} className="user-row">
            <AuthImage
              src={u.photoUrl}
              className="avatar-sm"
              placeholder={
                <span className="avatar-sm placeholder">
                  <Icon name="user" />
                </span>
              }
            />
            <div className="who">
              <strong>{u.name}</strong>
              <span className="muted small">{u.email}</span>
            </div>
            <span className={ROLE_CHIP[u.role]}>{ROLE_LABEL[u.role]}</span>
            {/* ADMIN/MASTER promovem USER; só MASTER remove ADMIN; MASTER nunca é alterado */}
            {u.role === 'USER' && (
              <button className="btn btn-ghost btn-sm" type="button" onClick={() => promote(u.id)}>
                <Icon name="shield" /> Tornar admin
              </button>
            )}
            {u.role === 'ADMIN' && isMaster && (
              <button className="btn btn-danger btn-sm" type="button" onClick={() => demote(u.id)}>
                <Icon name="x" /> Remover admin
              </button>
            )}
          </div>
        ))}
      </div>
    </section>
  );
}
