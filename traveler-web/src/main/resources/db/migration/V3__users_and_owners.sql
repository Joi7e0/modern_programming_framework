-- 003: користувачі застосунку і власники планів (доповнення до схеми з лабораторних РСД)

CREATE TABLE app_users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username      VARCHAR(30)  NOT NULL CHECK (username ~ '^[A-Za-z0-9_]{3,30}$'),
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Maksym і maksym - той самий логін
CREATE UNIQUE INDEX unique_app_users_username ON app_users (LOWER(username));

ALTER TABLE travel_plans
    ADD COLUMN owner_id UUID NOT NULL REFERENCES app_users(id);

CREATE INDEX idx_travel_plans_owner ON travel_plans(owner_id, updated_at DESC);
