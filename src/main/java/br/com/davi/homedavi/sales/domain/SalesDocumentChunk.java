package br.com.davi.homedavi.sales.domain;

import java.util.UUID;

/** A retrievable segment. Embeddings are deliberately stored by the persistence adapter, not here. */
public record SalesDocumentChunk(UUID id, UUID documentId, int index, String content) {}
