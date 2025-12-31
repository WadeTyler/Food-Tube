ALTER TABLE videos ADD COLUMN likes BIGINT DEFAULT 0;
ALTER TABLE videos ADD COLUMN comments BIGINT DEFAULT 0;
ALTER TABLE videos ADD COLUMN views BIGINT DEFAULT 0;

CREATE TABLE IF NOT EXISTS likes (
    video_id BIGINT NOT NULL REFERENCES videos(id),
    user_id UUID NOT NULL REFERENCES app_users(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (video_id, user_id)
);

CREATE TABLE IF NOT EXISTS comments (
    id SERIAL PRIMARY KEY,
    video_id BIGINT NOT NULL REFERENCES videos(id),
    user_id UUID NOT NULL REFERENCES app_users(id),
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS views (
    id SERIAL PRIMARY KEY,
    video_id BIGINT NOT NULL REFERENCES videos(id),
    user_id UUID NOT NULL REFERENCES app_users(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);