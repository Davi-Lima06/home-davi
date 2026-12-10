package br.com.davi.homedavi.sales.domain;

import java.time.Instant;
import java.util.UUID;

/** Source material curated for the sales-specialist assistant. */
public record SalesDocument(
    UUID id,
    String title,
    String content,
    SalesDocumentType documentType,
    String author,
    String sourceUrl,
    String sourceReference,
    String tags,
    SalesDocumentStatus status,
    Instant approvedAt,
    Instant createdAt,
    Instant updatedAt) {}
