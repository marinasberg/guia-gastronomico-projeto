import { useState } from 'react';
import Icon from './Icon';

/* Exibe n estrelas preenchidas (arredondando a média) e o restante apagado. */
export function Stars({ value }) {
  const full = Math.round(value);
  return (
    <span className="stars">
      {'★'.repeat(full)}
      <span className="off">{'★'.repeat(5 - full)}</span>
    </span>
  );
}

/* Seletor de nota (1–5). Enquanto o mouse passa, destaca até a estrela apontada; ao sair, volta ao valor escolhido. */
export function StarInput({ value, onChange }) {
  const [hover, setHover] = useState(0);
  const lit = hover || value;
  return (
    <div className="star-input" aria-label="Nota" onMouseLeave={() => setHover(0)}>
      {[1, 2, 3, 4, 5].map((n) => (
        <button
          key={n}
          type="button"
          className={n <= lit ? 'on' : ''}
          onClick={() => onChange(n)}
          onMouseEnter={() => setHover(n)}
        >
          ★
        </button>
      ))}
    </div>
  );
}

/* Badge com a média numérica usado nos cards e na tabela do admin. */
export function RatingBadge({ value }) {
  return (
    <span className="rating-badge">
      <Icon name="star" className="icon-fill" /> {value.toFixed(1)}
    </span>
  );
}
