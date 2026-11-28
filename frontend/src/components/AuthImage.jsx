import { useEffect, useState } from 'react';
import { http } from '../services/http';

/*
 * <img> para URLs protegidas da API (/api/.../photo). O <img> nativo não envia
 * o header Authorization, então a imagem é baixada via fetch e exibida como
 * blob URL. Enquanto carrega (ou se falhar) renderiza o placeholder.
 */
export default function AuthImage({ src, alt = '', className = '', placeholder = null }) {
  const [url, setUrl] = useState(null);

  useEffect(() => {
    if (!src) {
      setUrl(null);
      return undefined;
    }
    let active = true;
    let created = null;
    http
      .fetchBlobUrl(src)
      .then((u) => {
        if (active) {
          created = u;
          setUrl(u);
        } else {
          URL.revokeObjectURL(u);
        }
      })
      .catch(() => active && setUrl(null));
    return () => {
      active = false;
      if (created) URL.revokeObjectURL(created);
    };
  }, [src]);

  if (!url) return placeholder;
  return <img className={className} src={url} alt={alt} />;
}
