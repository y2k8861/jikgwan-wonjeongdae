-- 직관원정대 초기 스키마 (ERD & API 명세 초안 기준)

CREATE TABLE stadiums (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    city        VARCHAR(20)  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE teams (
    code             VARCHAR(10) PRIMARY KEY,
    name             VARCHAR(20) NOT NULL,
    home_stadium_id  BIGINT      NOT NULL REFERENCES stadiums (id),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE users (
    id                 BIGSERIAL PRIMARY KEY,
    ci_hash            CHAR(64),
    nickname           VARCHAR(10),
    profile_image_url  VARCHAR(500),
    gender             VARCHAR(1),
    birth_date         DATE,
    team_code          VARCHAR(10) REFERENCES teams (code),
    preferred_places   TEXT[]       NOT NULL DEFAULT '{}',
    cheer_styles       TEXT[]       NOT NULL DEFAULT '{}',
    manner_temp        NUMERIC(4, 1) NOT NULL DEFAULT 36.5,
    no_show_count      SMALLINT     NOT NULL DEFAULT 0,
    status             VARCHAR(20)  NOT NULL,
    role               VARCHAR(10)  NOT NULL DEFAULT 'USER',
    deleted_at         TIMESTAMPTZ,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_users_ci_hash_active ON users (ci_hash) WHERE deleted_at IS NULL AND ci_hash IS NOT NULL;
CREATE UNIQUE INDEX ux_users_nickname ON users (nickname) WHERE nickname IS NOT NULL;
CREATE INDEX ix_users_ci_hash ON users (ci_hash);

CREATE TABLE social_accounts (
    id                BIGSERIAL PRIMARY KEY,
    user_id           BIGINT      NOT NULL REFERENCES users (id),
    provider          VARCHAR(10) NOT NULL,
    provider_user_id  VARCHAR(100) NOT NULL,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ux_social_provider_user UNIQUE (provider, provider_user_id)
);

CREATE TABLE terms_agreements (
    id             BIGSERIAL PRIMARY KEY,
    user_id        BIGINT      NOT NULL REFERENCES users (id),
    terms_type     VARCHAR(20) NOT NULL,
    terms_version  VARCHAR(20) NOT NULL,
    agreed         BOOLEAN     NOT NULL,
    agreed_at      TIMESTAMPTZ NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE device_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users (id),
    platform    VARCHAR(10)  NOT NULL,
    token       VARCHAR(300) NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE blocks (
    blocker_id  BIGINT      NOT NULL REFERENCES users (id),
    blocked_id  BIGINT      NOT NULL REFERENCES users (id),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (blocker_id, blocked_id)
);

CREATE TABLE games (
    id              BIGSERIAL PRIMARY KEY,
    season          SMALLINT    NOT NULL,
    start_at        TIMESTAMPTZ NOT NULL,
    home_team_code  VARCHAR(10) NOT NULL REFERENCES teams (code),
    away_team_code  VARCHAR(10) NOT NULL REFERENCES teams (code),
    stadium_id      BIGINT      NOT NULL REFERENCES stadiums (id),
    status          VARCHAR(20) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ux_games_home_start UNIQUE (home_team_code, start_at)
);
CREATE INDEX ix_games_start_at ON games (start_at);

CREATE TABLE posts (
    id                BIGSERIAL PRIMARY KEY,
    author_id         BIGINT       NOT NULL REFERENCES users (id),
    game_id           BIGINT       NOT NULL REFERENCES games (id),
    type              VARCHAR(20)  NOT NULL,
    title             VARCHAR(40)  NOT NULL,
    has_ticket        BOOLEAN,
    seat_area         VARCHAR(50),
    meet_place        VARCHAR(100),
    meet_at           TIMESTAMPTZ,
    team_condition    VARCHAR(20)  NOT NULL,
    gender_condition  VARCHAR(20)  NOT NULL,
    capacity          SMALLINT     NOT NULL CHECK (capacity BETWEEN 2 AND 10),
    member_count      SMALLINT     NOT NULL DEFAULT 1,
    conditions_text   VARCHAR(300),
    status            VARCHAR(20)  NOT NULL,
    version           INT          NOT NULL DEFAULT 0,
    deleted_at        TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CHECK (member_count <= capacity)
);
CREATE UNIQUE INDEX ux_posts_author_game_open ON posts (author_id, game_id)
    WHERE status IN ('OPEN', 'FULL') AND deleted_at IS NULL;
CREATE INDEX ix_posts_game_status ON posts (game_id, status, id DESC);

CREATE TABLE applications (
    id            BIGSERIAL PRIMARY KEY,
    post_id       BIGINT      NOT NULL REFERENCES posts (id),
    applicant_id  BIGINT      NOT NULL REFERENCES users (id),
    message       VARCHAR(100),
    status        VARCHAR(20) NOT NULL,
    decided_at    TIMESTAMPTZ,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ux_applications_post_applicant UNIQUE (post_id, applicant_id)
);
CREATE INDEX ix_applications_applicant ON applications (applicant_id, id DESC);

CREATE TABLE chat_rooms (
    id          BIGSERIAL PRIMARY KEY,
    post_id     BIGINT      NOT NULL UNIQUE REFERENCES posts (id),
    status      VARCHAR(20) NOT NULL,
    closes_at   TIMESTAMPTZ NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE chat_members (
    id                    BIGSERIAL PRIMARY KEY,
    room_id               BIGINT      NOT NULL REFERENCES chat_rooms (id),
    user_id               BIGINT      NOT NULL REFERENCES users (id),
    role                  VARCHAR(10) NOT NULL,
    last_read_message_id  BIGINT,
    left_at               TIMESTAMPTZ,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ux_chat_members_room_user UNIQUE (room_id, user_id)
);

CREATE TABLE chat_messages (
    id          BIGSERIAL PRIMARY KEY,
    room_id     BIGINT        NOT NULL REFERENCES chat_rooms (id),
    sender_id   BIGINT        REFERENCES users (id),
    type        VARCHAR(10)   NOT NULL,
    content     VARCHAR(1000) NOT NULL,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX ix_chat_messages_room ON chat_messages (room_id, id DESC);

CREATE TABLE reviews (
    id           BIGSERIAL PRIMARY KEY,
    post_id      BIGINT      NOT NULL REFERENCES posts (id),
    reviewer_id  BIGINT      NOT NULL REFERENCES users (id),
    reviewee_id  BIGINT      NOT NULL REFERENCES users (id),
    attendance   VARCHAR(20) NOT NULL,
    manner       VARCHAR(10),
    tags         TEXT[]      NOT NULL DEFAULT '{}',
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ux_reviews UNIQUE (post_id, reviewer_id, reviewee_id)
);

CREATE TABLE reports (
    id           BIGSERIAL PRIMARY KEY,
    reporter_id  BIGINT      NOT NULL REFERENCES users (id),
    target_type  VARCHAR(10) NOT NULL,
    target_id    BIGINT      NOT NULL,
    reason       VARCHAR(20) NOT NULL,
    detail       VARCHAR(500),
    status       VARCHAR(20) NOT NULL,
    handled_by   BIGINT      REFERENCES users (id),
    handled_at   TIMESTAMPTZ,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE notifications (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT       NOT NULL REFERENCES users (id),
    type         VARCHAR(30)  NOT NULL,
    title        VARCHAR(100) NOT NULL,
    body         VARCHAR(300) NOT NULL,
    target_type  VARCHAR(20),
    target_id    BIGINT,
    read_at      TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX ix_notifications_user ON notifications (user_id, id DESC);

CREATE TABLE banned_words (
    id          BIGSERIAL PRIMARY KEY,
    word        VARCHAR(50) NOT NULL UNIQUE,
    action      VARCHAR(10) NOT NULL, -- BLOCK: 전송 차단, MASK: *** 처리
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
