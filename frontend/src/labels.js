/* Textos de apoio compartilhados entre as páginas. */
export const ROLE_LABEL = { USER: 'Usuário', ADMIN: 'Administrador', MASTER: 'Master' };
export const ROLE_CHIP = { USER: 'chip chip-user', ADMIN: 'chip', MASTER: 'chip chip-master' };

export function reviewsLabel(count) {
  return `${count} ${count === 1 ? 'avaliação' : 'avaliações'}`;
}
