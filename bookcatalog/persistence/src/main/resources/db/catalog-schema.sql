CREATE TABLE IF NOT EXISTS books (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title       VARCHAR(200)  NOT NULL,
    author      VARCHAR(120)  NOT NULL,
    pub_year    INT           NOT NULL,
    description VARCHAR(2000)
);

CREATE TABLE IF NOT EXISTS comments (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    book_id    BIGINT        NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    author     VARCHAR(64)   NOT NULL,
    text       VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_comments_book ON comments(book_id);
