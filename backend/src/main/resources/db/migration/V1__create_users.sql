CREATE TABLE users (
    id            bigint      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         text        NOT NULL,
    password_hash text        NOT NULL,
    created_at    timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT users_email_unique UNIQUE (email),
    -- Without this, Fish@example.com and fish@example.com could be two accounts.
    CONSTRAINT users_email_lowercase CHECK (email = lower(email))
);
