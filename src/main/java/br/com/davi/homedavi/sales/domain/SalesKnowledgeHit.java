package br.com.davi.homedavi.sales.domain;

import java.util.UUID;

/** A source-attributed chunk returned to the sales assistant. */
public record SalesKnowledgeHit(
    UUID documentId,
    String title,
    SalesDocumentType documentType,
    String author,
    String sourceUrl,
    String sourceReference,
    String tags,
    int chunkIndex,
    String content) {}
