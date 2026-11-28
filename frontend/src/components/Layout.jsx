import { Outlet } from 'react-router-dom';
import IconSprite from './IconSprite';
import Nav from './Nav';

/* Casca comum a todas as páginas: nav + sprite de ícones + conteúdo da rota. */
export default function Layout() {
  return (
    <>
      <Nav />
      <IconSprite />
      <Outlet />
    </>
  );
}
