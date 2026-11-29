# Guia Gastronômico — PITA.co

Aplicação web para descobrir e avaliar restaurantes, com três perfis de acesso:

| Perfil | Pode |
|---|---|
| **MASTER** | Tudo de ADMIN + ver todos os usuários (inclusive admins) e **remover o perfil ADMIN** de qualquer um. Único, criado a partir de `ADMIN_EMAIL`/`ADMIN_PASSWORD` |
| **ADMIN** | Cadastrar, editar e excluir restaurantes (nome, segmento, endereço, descrição e foto); excluir qualquer avaliação; ver usuários comuns e **promovê-los a ADMIN** |
| **USER** | Ver e pesquisar restaurantes, avaliar (1–5 estrelas, comentário e até 5 fotos) e excluir **apenas as próprias** avaliações |

A aba **Usuários** (no perfil) só aparece para ADMIN e MASTER; o backend bloqueia USER com `403`.

Todo usuário tem um **perfil** onde pode trocar o nome, a senha e a foto.

A **nota do restaurante é calculada pelo sistema** (média das avaliações) — nunca é informada no cadastro.

## Stack

O repositório é dividido em **`backend/`** (API REST) e **`frontend/`** (SPA):

- **Backend**: Java 21 · Spring Boot 4.1 (Web MVC, Security, Validation) · **JDBC puro** (`Connection`/`PreparedStatement`/`ResultSet`, SQL escrito à mão, sem ORM) · PostgreSQL 16 (fotos em `BYTEA`) · **JWT stateless** (HS256) · senhas com **BCrypt**
- **Frontend**: React 18 + Vite · React Router · CSS próprio (sem framework de UI)
- **Deploy**: Docker multi-stage (Node compila o React → Maven embute o build no jar → JRE) + Docker Compose. O Spring serve a SPA e a API na mesma porta.

Não é necessário ter JDK, Maven, Node ou PostgreSQL instalados — tudo roda em containers.

## Como executar

1. Crie um arquivo `.env` na raiz do projeto com **todas** as variáveis abaixo
   (a aplicação não possui valores padrão e falha ao subir se alguma faltar):

   ```dotenv
   # --- Servidor ---
   # APP_PORT: porta exposta no host; SERVER_PORT: porta interna do container
   APP_PORT=8083
   SERVER_PORT=8080

   # --- Postgres (serviço "db" do docker-compose) ---
   POSTGRES_DB=restaurants
   POSTGRES_USER=app
   POSTGRES_PASSWORD=<senha-forte>

   # --- Conexão da aplicação com o banco ---
   DB_URL=jdbc:postgresql://db:5432/restaurants
   DB_USER=app
   DB_PASSWORD=<mesma senha de POSTGRES_PASSWORD>

   # --- JWT (gere com: openssl rand -base64 48) ---
   JWT_SECRET=<mínimo 32 bytes>
   JWT_EXP_MIN=120

   # --- Admin inicial (MASTER, criado só se ainda não houver nenhum) ---
   ADMIN_EMAIL=admin@local
   ADMIN_PASSWORD=<senha-forte>

   # --- Limites de upload ---
   MAX_PHOTO_SIZE=5MB
   MAX_REQUEST_SIZE=20MB
   ```

2. Suba a stack:

   ```bash
   docker compose up --build -d
   ```

3. Acesse `http://localhost:<APP_PORT>` (padrão `8083`).
   O usuário MASTER é criado automaticamente com `ADMIN_EMAIL` / `ADMIN_PASSWORD` do `.env`.
   Novos usuários criados pela tela de cadastro são sempre `USER`.

Comandos úteis:

```bash
docker compose logs -f app      # logs da aplicação
docker compose down             # para os containers (mantém o banco)
docker compose down -v          # para e APAGA o banco
```

### Desenvolvendo o frontend com hot reload (opcional)

Exige Node 18+. Com a stack acima no ar:

```bash
cd frontend
npm install
npm run dev        # http://localhost:5173
```

O Vite serve o React e **repassa** `/api/**` para o backend (`http://localhost:8083` por padrão; defina `API_URL` para trocar). A API continua 100% no Spring Boot — o proxy é só um encaminhador de desenvolvimento.

## Variáveis de ambiente (`.env`)

| Variável | Descrição |
|---|---|
| `APP_PORT` | Porta exposta no host |
| `SERVER_PORT` | Porta interna do container (normalmente `8080`). No Render a variável `PORT` injetada tem prioridade |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | Configuração do container do banco |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexão da aplicação (`DB_URL` usa o host `db`, nome do serviço no compose) |
| `JWT_SECRET` | Chave HS256 — mínimo 32 bytes |
| `JWT_EXP_MIN` | Validade do token em minutos |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Usuário MASTER inicial (usado só se ainda não existir nenhum MASTER) |
| `MAX_PHOTO_SIZE`, `MAX_REQUEST_SIZE` | Limites de upload |

O `.env` está no `.gitignore` e **não deve ser versionado**.

## API

Todas as rotas `/api/**` (exceto registro e login) exigem o header `Authorization: Bearer <token>`.

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/auth/register` | público | Cria usuário `USER` — JSON `{name, email, password}` |
| POST | `/api/auth/login` | público | Retorna `{token, expiresAt, user}` |
| GET | `/api/auth/me` | autenticado | Dados do usuário do token (não usado pela tela; útil para validar um token no Postman) |
| GET | `/api/profile` | autenticado | Perfil do usuário logado (`photoUrl` quando tem foto) |
| PUT | `/api/profile/name` | autenticado | JSON `{name}` — troca o nome |
| PUT | `/api/profile/password` | autenticado | JSON `{currentPassword, newPassword}` — exige a senha atual |
| PUT | `/api/profile/photo` | autenticado | `multipart/form-data`: `photo` — troca a foto de perfil |
| DELETE | `/api/profile/photo` | autenticado | Remove a foto de perfil |
| GET | `/api/users/{id}/photo` | autenticado | Foto de perfil de um usuário (avatar nas avaliações) |
| GET | `/api/users` | **ADMIN/MASTER** | Lista usuários (ADMIN vê só USERs; MASTER vê todos, menos ele mesmo) |
| POST | `/api/users/{id}/promote` | **ADMIN/MASTER** | USER → ADMIN |
| POST | `/api/users/{id}/demote` | **MASTER** | ADMIN → USER (o MASTER nunca é rebaixado) |
| GET | `/api/restaurants` | autenticado | Lista com `averageStars`, `reviewCount` e `photoUrl` |
| GET | `/api/restaurants?q=termo` | autenticado | **Pesquisa** pelo nome (parcial, ignora maiúsculas/minúsculas) |
| GET | `/api/restaurants/{id}` | autenticado | Detalhe |
| GET | `/api/restaurants/{id}/photo` | autenticado | Foto do restaurante |
| POST | `/api/restaurants` | **ADMIN/MASTER** | `multipart/form-data`: `name`, `description`, `address`, `cuisine`, `photo` (opcional) |
| PUT | `/api/restaurants/{id}` | **ADMIN/MASTER** | Mesmos campos; sem `photo` mantém a atual; `removePhoto=true` apaga |
| DELETE | `/api/restaurants/{id}` | **ADMIN/MASTER** | Exclui restaurante e suas avaliações |
| GET | `/api/restaurants/{id}/reviews` | autenticado | Avaliações com autor e fotos |
| POST | `/api/restaurants/{id}/reviews` | autenticado | `multipart/form-data`: `stars` (1–5), `comment`, `photos` (até 5) — uma avaliação por usuário/restaurante |
| DELETE | `/api/reviews/{id}` | dono ou ADMIN | Exclui avaliação |
| GET | `/api/reviews/{id}/photos/{photoId}` | autenticado | Foto da avaliação |

Erros seguem o formato `{timestamp, status, error, message, path, details[]}`.

Exemplo:

```bash
TOKEN=$(curl -s -X POST localhost:8083/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@local","password":"<ADMIN_PASSWORD>"}' | jq -r .token)

curl -X POST localhost:8083/api/restaurants \
  -H "Authorization: Bearer $TOKEN" \
  -F name='Cantina da Nonna' -F cuisine='Italiana' -F address='Rua 1, 100' -F photo=@foto.jpg

curl "localhost:8083/api/restaurants?q=cantina" -H "Authorization: Bearer $TOKEN"
```

## Páginas

| Rota | Conteúdo |
|---|---|
| `/login`, `/register` | Autenticação |
| `/` | Lista de restaurantes (cards com foto e média) + campo de pesquisa por nome |
| `/restaurants/{id}` | Detalhe, avaliações e formulário de avaliação |
| `/admin` | Gestão de restaurantes (somente ADMIN) |
| `/profile` | Meu perfil: foto, nome e senha; aba **Usuários** para ADMIN/MASTER |

As rotas acima existem só no navegador (React Router). O `SpaController` devolve o `index.html` para elas, e o React decide o que renderizar.

## Segurança

- Senhas com BCrypt (custo 12); hash nunca é exposto na API.
- JWT validado a cada requisição por um filtro (`JwtAuthenticationFilter`); token inválido/expirado → `401` JSON.
- Autorização por rota em `SecurityConfig` (escrita em restaurantes só para ADMIN).
- Regra "só o dono exclui a própria avaliação" aplicada no `ReviewService`.
- Uploads validados por tipo **e** assinatura do arquivo (magic bytes); apenas JPEG, PNG e WebP.
- API stateless sem sessão/CSRF; todo SQL usa parâmetros (`?`), nunca concatenação.

## Estrutura

```
backend/                                   API REST (Spring Boot)
├── pom.xml · mvnw · HELP.md                 gerados pelo Spring Initializr
└── src/main/java/com/projetoads/guia_gastronomico
    ├── GuiaGastronomicoApplication.java   ponto de entrada
    ├── config/        SecurityConfig, AdminSeeder
    ├── security/      JwtService, JwtAuthenticationFilter, AuthenticatedUser, CurrentUser
    ├── controller/    AuthController, ProfileController, UserController, RestaurantController, ReviewController, SpaController
    ├── service/       AuthService, ProfileService, UserService, RestaurantService, ReviewService, ImageValidator
    ├── dao/           JDBC puro: BaseDAO (abstrata, código JDBC comum) + UserDAO, RestaurantDAO, ReviewDAO, ReviewPhotoDAO
    ├── model/         User, Role, Restaurant, Review, ReviewPhoto (POJOs com getters/setters)
    ├── dto/           Só o que não cabe no model: UserResponse (sem senha), AuthResponse (token), ChangePasswordRequest
    └── exception/     ApiException (abstrata) + NotFound/BadRequest/Forbidden/Conflict/Unauthorized, ApiError, GlobalExceptionHandler
    src/main/resources
    ├── application.properties  Só referências a variáveis de ambiente (sem defaults)
    └── schema-postgres.sql   Criado/atualizado a cada subida (CREATE/ALTER ... IF NOT EXISTS)

frontend/                                  SPA (React + Vite)
├── package.json · vite.config.js · index.html
├── public/logo.svg
└── src/
    ├── main.jsx · App.jsx                 bootstrap e mapa de rotas
    ├── services/   http.js (fetch + Bearer token) · api.js (uma função por endpoint)
    ├── auth/       storage.js (localStorage) · AuthContext.jsx (useAuth)
    ├── components/ Layout, Nav, guards, AuthImage, Stars, Icon/IconSprite, Toast, ErrorText
    ├── pages/      Login, Register, Restaurants, RestaurantDetail, Admin, Profile
    └── styles/app.css

Dockerfile · docker-compose.yml            build multi-stage e orquestração (banco + app)
```

## Testes

Os testes do backend rodam dentro de um container Maven, a partir de `backend/` (o cache de dependências fica no volume `guia-m2`):

```bash
cd backend
docker run --rm -v "$PWD":/app -v guia-m2:/root/.m2 -w /app \
  maven:3.9-eclipse-temurin-21 mvn test
```

O container grava `target/` como root; para remover:

```bash
docker run --rm -v "$PWD":/app alpine rm -rf /app/target
```

Cobertura atual: geração/validação de JWT, regras do `ReviewService` (dono vs. outro usuário, estrelas, duplicidade, imagens inválidas, limite de fotos), regras do `RestaurantService` (pesquisa escolhe `findAll()` ou `findAll(termo)`, foto), regras do `ProfileService` (senha atual obrigatória, nome, foto), regras do `UserService` (o que ADMIN e MASTER veem; promover/rebaixar), autorização de `/api/users` (USER → 403, ADMIN não rebaixa, MASTER rebaixa) e matriz de autorização via `@WebMvcTest` (anônimo → 401, USER em escrita → 403, ADMIN → 201, `?q=` repassado ao service).

Os testes são unitários / `@WebMvcTest` com mocks — não precisam de banco nem de `.env`.

O frontend não possui testes automatizados; `cd frontend && npm run build` valida sintaxe e imports.
