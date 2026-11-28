import { useCallback, useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import AuthImage from '../components/AuthImage';
import ErrorText from '../components/ErrorText';
import Icon from '../components/Icon';
import { RatingBadge } from '../components/Stars';
import { useToast } from '../components/Toast';
import { restaurantsApi } from '../services/api';

/* Gestão de restaurantes (ADMIN/MASTER): um formulário serve para criar e editar. */
export default function AdminPage() {
  const toast = useToast();
  const [items, setItems] = useState([]);
  const [editing, setEditing] = useState(null); // restaurante em edição ou null (novo)

  const load = useCallback(async () => {
    setItems(await restaurantsApi.list());
  }, []);

  useEffect(() => {
    load().catch((err) => toast(err.message, true));
  }, [load, toast]);

  async function remove(id) {
    if (!window.confirm('Excluir este restaurante e todas as avaliações?')) return;
    try {
      await restaurantsApi.remove(id);
      toast('Restaurante excluído');
      if (editing?.id === id) setEditing(null);
      await load();
    } catch (err) {
      toast(err.message, true);
    }
  }

  function startEdit(r) {
    setEditing(r);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  return (
    <main className="container">
      <Link to="/" className="back">
        <Icon name="back" /> Voltar
      </Link>
      <h1 className="form-title">
        <Icon name="shield" /> Administração de restaurantes
      </h1>

      <RestaurantForm
        key={editing?.id ?? 'new'}
        restaurant={editing}
        onCancel={() => setEditing(null)}
        onSaved={async () => {
          setEditing(null);
          await load();
        }}
      />

      <table className="table">
        <thead>
          <tr>
            <th></th>
            <th>Nome</th>
            <th>Cozinha</th>
            <th>Média</th>
            <th>Avaliações</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {items.map((r) => (
            <tr key={r.id}>
              <td>
                <AuthImage
                  src={r.photoUrl}
                  className="thumb-sm"
                  placeholder={
                    <span className="thumb-sm">
                      <Icon name="dish" />
                    </span>
                  }
                />
              </td>
              <td>
                <Link to={`/restaurants/${r.id}`}>{r.name}</Link>
              </td>
              <td>{r.cuisine ? <span className="chip">{r.cuisine}</span> : <span className="muted">-</span>}</td>
              <td>
                <RatingBadge value={r.averageStars} />
              </td>
              <td>{r.reviewCount}</td>
              <td className="row">
                <button className="btn btn-ghost btn-sm" type="button" onClick={() => startEdit(r)}>
                  <Icon name="pencil" /> Editar
                </button>
                <button className="btn btn-danger btn-sm" type="button" onClick={() => remove(r.id)}>
                  <Icon name="trash" /> Excluir
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </main>
  );
}

/* O `key` no componente pai recria o formulário ao trocar de restaurante, zerando os campos. */
function RestaurantForm({ restaurant, onCancel, onSaved }) {
  const toast = useToast();
  const fileRef = useRef(null);
  const [preview, setPreview] = useState(null);
  const [error, setError] = useState('');

  function onPhotoChange(e) {
    const f = e.target.files[0];
    setPreview(f ? URL.createObjectURL(f) : null);
  }

  async function onSubmit(e) {
    e.preventDefault();
    const fd = new FormData(e.currentTarget);
    try {
      if (restaurant) await restaurantsApi.update(restaurant.id, fd);
      else await restaurantsApi.create(fd);
      toast(restaurant ? 'Restaurante atualizado' : 'Restaurante criado');
      await onSaved();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <form className="card form" onSubmit={onSubmit}>
      <h2 className="form-title">
        <Icon name={restaurant ? 'pencil' : 'plus'} />{' '}
        <span>{restaurant ? `Editando: ${restaurant.name}` : 'Novo restaurante'}</span>
      </h2>
      <label>
        Nome <input type="text" name="name" required maxLength={150} defaultValue={restaurant?.name ?? ''} />
      </label>
      <label>
        Tipo de cozinha{' '}
        <input
          type="text"
          name="cuisine"
          maxLength={60}
          placeholder="Italiana, Japonesa…"
          defaultValue={restaurant?.cuisine ?? ''}
        />
      </label>
      <label>
        Endereço <input type="text" name="address" maxLength={255} defaultValue={restaurant?.address ?? ''} />
      </label>
      <label>
        Descrição{' '}
        <textarea name="description" rows={3} maxLength={2000} defaultValue={restaurant?.description ?? ''} />
      </label>
      <label>
        Foto do restaurante (JPEG/PNG/WebP, até 5 MB)
        <input
          ref={fileRef}
          type="file"
          name="photo"
          accept="image/jpeg,image/png,image/webp"
          onChange={onPhotoChange}
        />
      </label>
      <div className="row">
        <div className="thumbs">
          {preview ? (
            <img src={preview} alt="" />
          ) : (
            restaurant?.photoUrl && <AuthImage src={restaurant.photoUrl} alt="" />
          )}
        </div>
        {restaurant?.photoUrl && (
          <label className="inline">
            <input type="checkbox" name="removePhoto" value="true" /> Remover foto atual
          </label>
        )}
      </div>
      <ErrorText message={error} />
      <div className="row">
        <button className="btn btn-primary" type="submit">
          <Icon name="check" /> Salvar
        </button>
        {restaurant && (
          <button className="btn btn-ghost" type="button" onClick={onCancel}>
            Cancelar edição
          </button>
        )}
      </div>
    </form>
  );
}
