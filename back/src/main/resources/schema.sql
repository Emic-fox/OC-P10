CREATE TABLE IF NOT EXISTS users (
    id            UUID PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('CUSTOMER', 'ADVISOR'))
);

CREATE TABLE IF NOT EXISTS conversations (
    id          UUID PRIMARY KEY,
    customer_id UUID        NOT NULL REFERENCES users (id),
    advisor_id  UUID        REFERENCES users (id),
    status      VARCHAR(20) NOT NULL CHECK (status IN
                    ('PENDING', 'IN_PROGRESS', 'CLOSURE_REQUESTED', 'CLOSED')),
    created_at  TIMESTAMPTZ NOT NULL
);

-- Un client a au plus une conversation ouverte
CREATE UNIQUE INDEX IF NOT EXISTS uq_open_conversation_per_customer
    ON conversations (customer_id) WHERE status <> 'CLOSED';

CREATE TABLE IF NOT EXISTS messages (
    id              UUID PRIMARY KEY,
    conversation_id UUID        NOT NULL REFERENCES conversations (id),
    author_id       UUID        NOT NULL REFERENCES users (id),
    content         TEXT        NOT NULL,
    sent_at         TIMESTAMPTZ NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_messages_conversation ON messages (conversation_id, sent_at);