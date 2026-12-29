-- 002: optimistic locking for locations ("І в раю муха сяде", option (a))
-- Every location gets its own version; PUT /api/locations/{id} must send it.

ALTER TABLE locations
    ADD COLUMN version    INTEGER     NOT NULL DEFAULT 1 CHECK (version > 0),
    ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

CREATE TRIGGER update_locations_updated_at
    BEFORE UPDATE ON locations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
