import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import AuthImage from '../components/AuthImage';
import Icon from '../components/Icon';
import { RatingBadge } from '../components/Stars';
import { useToast } from '../components/Toast';
import { reviewsLabel } from '../labels';
import { restaurantsApi } from '../services/api';

export default function RestaurantsPage() {
  const { isAdmin } = useAuth();
  const toast = useToast();
  const [query, setQuery] = useState('');
  const [term, setTerm] = useState(''); // termo efetivamente pesquisado (enviado como ?q=)
  const [items, setItems] = useState(null);

  useEffect(() => {
    let active = true;
    restaurantsApi
      .list(term)
      .then((list) => active && setItems(list))
      .catch((err) => toast(err.message, true));
    return () => {
      active = false;
    };
  }, [term, toast]);

  function onSearch(e) {
    e.preventDefault();
    setTerm(query.trim());
  }

  function clearSearch() {
    setQuery('');
    setTerm('');
  }

  return (
    <main className="container">
      <section className="hero">
        <h1>O que você quer comer hoje?</h1>
        <p className="muted">Descubra e avalie os melhores restaurantes da cidade.</p>
        <form className="search" role="search" onSubmit={onSearch}>
          <Icon name="search" className="search-icon" />
          <input
            type="search"
            placeholder="Buscar restaurante pelo nome…"
            autoComplete="off"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
          {term && (
            <button className="btn btn-ghost btn-icon" type="button" title="Limpar busca" onClick={clearSearch}>
              <Icon name="x" />
            </button>
          )}
          <button className="btn btn-primary" type="submit">
            <Icon name="search" />
            <span>Buscar</span>
          </button>
        </form>
      </section>

      <div className="page-header">
        <h2>{term ? `Resultados para "${term}"` : 'Restaurantes'}</h2>
        {isAdmin && (
          <Link className="btn btn-primary btn-sm" to="/admin">
            <Icon name="plus" /> Novo restaurante
          </Link>
        )}
      </div>

      {items && items.length === 0 && !term && (
        <p className="empty">
          <Icon name="dish" />
          Nenhum restaurante cadastrado ainda.
        </p>
      )}
      {items && items.length === 0 && term && (
        <p className="empty">
          <Icon name="search" />
          Nenhum restaurante encontrado para &quot;{term}&quot;.
        </p>
      )}

      <div className="grid">
        {items?.map((r) => (
          <RestaurantCard key={r.id} restaurant={r} />
        ))}
      </div>
    </main>
  );
}

function RestaurantCard({ restaurant: r }) {
  return (
    <Link className="card card-link" to={`/restaurants/${r.id}`}>
      <AuthImage
        src={r.photoUrl}
        className="card-photo"
        alt={`Foto de ${r.name}`}
        placeholder={
          <div className="card-photo placeholder">
            <Icon name="dish" />
          </div>
        }
      />
      <div className="card-body">
        <div className="card-title">
          <h3>{r.name}</h3>
          <RatingBadge value={r.averageStars} />
        </div>
        {r.cuisine && (
          <p className="meta">
            <span className="chip">
              <Icon name="chef" /> {r.cuisine}
            </span>
          </p>
        )}
        {r.address && (
          <p className="meta">
            <Icon name="pin" /> {r.address}
          </p>
        )}
        <p className="meta">
          <Icon name="message" /> {reviewsLabel(r.reviewCount)}
        </p>
      </div>
    </Link>
  );
}
