import { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import AuthImage from '../components/AuthImage';
import ErrorText from '../components/ErrorText';
import Icon from '../components/Icon';
import { StarInput, Stars } from '../components/Stars';
import { useToast } from '../components/Toast';
import { reviewsLabel } from '../labels';
import { restaurantsApi, reviewsApi } from '../services/api';

export default function RestaurantDetailPage() {
  const { id } = useParams();
  const { user, isAdmin } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();
  const [restaurant, setRestaurant] = useState(null);
  const [reviews, setReviews] = useState([]);

  const load = useCallback(async () => {
    const [r, list] = await Promise.all([restaurantsApi.get(id), reviewsApi.listByRestaurant(id)]);
    setRestaurant(r);
    setReviews(list);
    document.title = `${r.name} · PITA.co`;
  }, [id]);

  useEffect(() => {
    load().catch((err) => toast(err.message, true));
  }, [load, toast]);

  async function deleteReview(reviewId) {
    if (!window.confirm('Excluir esta avaliação?')) return;
    try {
      await reviewsApi.remove(reviewId);
      toast('Avaliação excluída');
      await load();
    } catch (err) {
      toast(err.message, true);
    }
  }

  async function deleteRestaurant() {
    if (!window.confirm('Excluir este restaurante e todas as avaliações?')) return;
    try {
      await restaurantsApi.remove(id);
      navigate('/', { replace: true });
    } catch (err) {
      toast(err.message, true);
    }
  }

  const alreadyReviewed = reviews.some((v) => v.userId === user.id);

  return (
    <main className="container">
      <Link to="/" className="back">
        <Icon name="back" /> Voltar
      </Link>

      <section className="card card-link" style={{ transform: 'none' }}>
        <AuthImage
          src={restaurant?.photoUrl}
          className="cover"
          alt="Foto do restaurante"
          placeholder={
            <div className="cover placeholder">
              <Icon name="dish" />
            </div>
          }
        />
        <div className="card-body">
          <div className="detail-head">
            <div>
              <h1>{restaurant ? restaurant.name : 'Carregando…'}</h1>
              <div className="row">
                {restaurant?.cuisine && (
                  <span className="chip">
                    <Icon name="chef" /> {restaurant.cuisine}
                  </span>
                )}
                {restaurant?.address && (
                  <span className="meta">
                    <Icon name="pin" /> {restaurant.address}
                  </span>
                )}
              </div>
            </div>
            {isAdmin && (
              <button className="btn btn-danger btn-sm" type="button" onClick={deleteRestaurant}>
                <Icon name="trash" /> Excluir restaurante
              </button>
            )}
          </div>
          {restaurant?.description && <p className="muted">{restaurant.description}</p>}
          {restaurant && (
            <div className="rating">
              <Stars value={restaurant.averageStars} />{' '}
              <span className="muted">
                {restaurant.averageStars.toFixed(1)} · {reviewsLabel(restaurant.reviewCount)}
              </span>
            </div>
          )}
        </div>
      </section>

      {restaurant && !alreadyReviewed && <ReviewForm restaurantId={id} onCreated={load} />}

      <section>
        <h2 className="section-title">
          <Icon name="message" /> Avaliações
        </h2>
        {restaurant && reviews.length === 0 && (
          <p className="empty">
            <Icon name="heart" />
            Seja o primeiro a avaliar!
          </p>
        )}
        <div className="stack">
          {reviews.map((v) => (
            <ReviewCard
              key={v.id}
              review={v}
              canDelete={v.userId === user.id || isAdmin}
              onDelete={() => deleteReview(v.id)}
            />
          ))}
        </div>
      </section>
    </main>
  );
}

function ReviewForm({ restaurantId, onCreated }) {
  const toast = useToast();
  const [stars, setStars] = useState(0);
  const [previews, setPreviews] = useState([]);
  const [error, setError] = useState('');

  function onPhotosChange(e) {
    setPreviews([...e.target.files].slice(0, 5).map((f) => URL.createObjectURL(f)));
  }

  async function onSubmit(e) {
    e.preventDefault();
    const form = e.currentTarget;
    if (stars < 1) {
      setError('Escolha de 1 a 5 estrelas.');
      return;
    }
    const fd = new FormData(form);
    fd.set('stars', String(stars));
    try {
      await reviewsApi.create(restaurantId, fd);
      form.reset();
      setStars(0);
      setPreviews([]);
      setError('');
      toast('Avaliação publicada!');
      await onCreated();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section className="card">
      <h2 className="form-title">
        <Icon name="star" /> Sua avaliação
      </h2>
      <form className="form" onSubmit={onSubmit}>
        <StarInput value={stars} onChange={setStars} />
        <label>
          Comentário{' '}
          <textarea name="comment" rows={3} maxLength={2000} placeholder="Conte como foi sua experiência" />
        </label>
        <label>
          Fotos (até 5, JPEG/PNG/WebP, 5 MB cada)
          <input
            type="file"
            name="photos"
            accept="image/jpeg,image/png,image/webp"
            multiple
            onChange={onPhotosChange}
          />
        </label>
        <div className="thumbs">
          {previews.map((src) => (
            <img key={src} src={src} alt="" />
          ))}
        </div>
        <ErrorText message={error} />
        <button className="btn btn-primary" type="submit">
          <Icon name="check" /> Publicar avaliação
        </button>
      </form>
    </section>
  );
}

function ReviewCard({ review: v, canDelete, onDelete }) {
  return (
    <div className="card review">
      <div className="review-head">
        <AuthImage
          src={v.authorPhotoUrl}
          className="avatar-sm"
          placeholder={
            <span className="avatar-sm placeholder">
              <Icon name="user" />
            </span>
          }
        />
        <span className="review-author">
          <strong>{v.authorName}</strong>
          <span className="muted small">
            <Icon name="clock" /> {new Date(v.createdAt).toLocaleDateString('pt-BR')}
          </span>
        </span>
        <Stars value={v.stars} />
        {canDelete && (
          <button className="btn btn-ghost btn-sm" type="button" title="Excluir avaliação" onClick={onDelete}>
            <Icon name="trash" /> Excluir
          </button>
        )}
      </div>
      {v.comment && <p>{v.comment}</p>}
      <div className="thumbs">
        {v.photos.map((p) => (
          <AuthImage key={p.id} src={p.url} alt="Foto da avaliação" />
        ))}
      </div>
    </div>
  );
}
