CREATE TABLE message (
    id          INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    message_key VARCHAR(255) UNIQUE NOT NULL,
    sender      VARCHAR(255) NOT NULL,
    saved_at    TIMESTAMP    NOT NULL
);

CREATE INDEX idx_message_saved_at ON message (saved_at);