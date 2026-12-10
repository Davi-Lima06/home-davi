-- Base RAG de vendas. A coluna embedding é preenchida por um provedor externo de embeddings.
BEGIN;

CREATE EXTENSION IF NOT EXISTS vector;
CREATE SCHEMA IF NOT EXISTS sales;

CREATE TABLE IF NOT EXISTS sales.documents (
    id UUID PRIMARY KEY,
    title TEXT NOT NULL CHECK (length(trim(title)) > 0),
    content TEXT NOT NULL CHECK (length(trim(content)) > 0),
    document_type TEXT NOT NULL CHECK (document_type IN ('BOOK', 'ARTICLE', 'PLAYBOOK', 'NOTE')),
    author TEXT,
    source_url TEXT,
    source_reference TEXT,
    tags TEXT,
    status TEXT NOT NULL CHECK (status IN ('PENDING_APPROVAL', 'APPROVED', 'ARCHIVED')),
    approved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT sales_documents_approval_timestamp_check CHECK (
        (status = 'APPROVED' AND approved_at IS NOT NULL)
        OR (status <> 'APPROVED' AND approved_at IS NULL)
    )
);

CREATE TABLE IF NOT EXISTS sales.document_chunks (
    id UUID PRIMARY KEY,
    document_id UUID NOT NULL REFERENCES sales.documents(id) ON DELETE CASCADE,
    chunk_index INTEGER NOT NULL CHECK (chunk_index >= 0),
    content TEXT NOT NULL CHECK (length(trim(content)) > 0),
    search_vector TSVECTOR GENERATED ALWAYS AS (to_tsvector('portuguese', content)) STORED,
    -- 1536 é a dimensão configurada para o primeiro provedor de embeddings.
    -- A coluna aceita NULL enquanto nenhum provedor estiver configurado.
    embedding vector(1536),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (document_id, chunk_index)
);

CREATE INDEX IF NOT EXISTS sales_documents_approved_recent_idx
    ON sales.documents (approved_at DESC, updated_at DESC)
    WHERE status = 'APPROVED';

CREATE INDEX IF NOT EXISTS sales_document_chunks_document_idx
    ON sales.document_chunks (document_id, chunk_index);

CREATE INDEX IF NOT EXISTS sales_document_chunks_search_idx
    ON sales.document_chunks USING GIN (search_vector);

CREATE INDEX IF NOT EXISTS sales_document_chunks_embedding_hnsw_idx
    ON sales.document_chunks USING hnsw (embedding vector_cosine_ops)
    WHERE embedding IS NOT NULL;

GRANT USAGE ON SCHEMA sales TO home_davi;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA sales TO home_davi;

COMMIT;
