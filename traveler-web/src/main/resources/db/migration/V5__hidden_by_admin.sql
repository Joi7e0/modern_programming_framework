-- 005: план, прихований адміністратором, автор не може знову опублікувати

ALTER TABLE travel_plans
    ADD COLUMN hidden_by_admin BOOLEAN NOT NULL DEFAULT FALSE,
    ADD CONSTRAINT check_hidden_not_public CHECK (NOT (hidden_by_admin AND is_public));
