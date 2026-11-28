/* Texto de erro de formulário; não renderiza nada quando não há mensagem. */
export default function ErrorText({ message }) {
  if (!message) return null;
  return <p className="error">{message}</p>;
}
