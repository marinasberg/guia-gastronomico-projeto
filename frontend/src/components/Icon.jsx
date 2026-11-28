/* Ícone do sprite SVG (ver IconSprite.jsx). Ex.: <Icon name="star" className="icon-fill" /> */
export default function Icon({ name, className = '' }) {
  return (
    <svg className={`icon ${className}`.trim()}>
      <use href={`#i-${name}`} />
    </svg>
  );
}
