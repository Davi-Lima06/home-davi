BEGIN;
CREATE SCHEMA IF NOT EXISTS personal;
CREATE TABLE IF NOT EXISTS personal.documents (
  id UUID PRIMARY KEY,
  filename TEXT NOT NULL,
  media_type TEXT NOT NULL,
  description TEXT,
  content BYTEA NOT NULL CHECK (octet_length(content) BETWEEN 1 AND 10485760),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
GRANT USAGE ON SCHEMA personal TO home_davi;
GRANT SELECT, INSERT ON personal.documents TO home_davi;
COMMIT;
