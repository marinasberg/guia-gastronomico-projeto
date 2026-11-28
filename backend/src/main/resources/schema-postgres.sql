CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL CHECK (role IN ('USER', 'ADMIN', 'MASTER')),
    photo               BYTEA,
    photo_content_type  VARCHAR(50),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
-- Bancos criados antes da foto de perfil
ALTER TABLE users ADD COLUMN IF NOT EXISTS photo BYTEA;
ALTER TABLE users ADD COLUMN IF NOT EXISTS photo_content_type VARCHAR(50);
-- Bancos criados antes do perfil MASTER: recria a restrição de role
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_role_check;
ALTER TABLE users ADD CONSTRAINT users_role_check CHECK (role IN ('USER', 'ADMIN', 'MASTER'));

CREATE TABLE IF NOT EXISTS restaurants (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    description TEXT,
    address     VARCHAR(255),
    cuisine     VARCHAR(60),
    photo               BYTEA,
    photo_content_type  VARCHAR(50),
    created_by  BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
-- Bancos criados antes da coluna de foto
ALTER TABLE restaurants ADD COLUMN IF NOT EXISTS photo BYTEA;
ALTER TABLE restaurants ADD COLUMN IF NOT EXISTS photo_content_type VARCHAR(50);

CREATE TABLE IF NOT EXISTS reviews (
    id            BIGSERIAL PRIMARY KEY,
    restaurant_id BIGINT   NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    user_id       BIGINT   NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    stars         SMALLINT NOT NULL CHECK (stars BETWEEN 1 AND 5),
    comment       TEXT,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (restaurant_id, user_id)
);

CREATE TABLE IF NOT EXISTS review_photos (
    id           BIGSERIAL PRIMARY KEY,
    review_id    BIGINT      NOT NULL REFERENCES reviews(id) ON DELETE CASCADE,
    content_type VARCHAR(50) NOT NULL,
    size_bytes   INTEGER     NOT NULL,
    data         BYTEA       NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_reviews_restaurant     ON reviews(restaurant_id);
CREATE INDEX IF NOT EXISTS idx_review_photos_review   ON review_photos(review_id);
