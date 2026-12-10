package br.com.davi.homedavi.sales.adapter.out.persistence.entity;

import br.com.davi.homedavi.sales.domain.SalesDocumentStatus;
import br.com.davi.homedavi.sales.domain.SalesDocumentType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "documents", schema = "sales")
public class SalesDocumentEntity {
  @Id private UUID id;
  @Column(nullable = false, columnDefinition = "text") private String title;
  @Column(nullable = false, columnDefinition = "text") private String content;
  @Enumerated(EnumType.STRING) @Column(name = "document_type", nullable = false) private SalesDocumentType documentType;
  @Column(columnDefinition = "text") private String author;
  @Column(name = "source_url", columnDefinition = "text") private String sourceUrl;
  @Column(name = "source_reference", columnDefinition = "text") private String sourceReference;
  @Column(columnDefinition = "text") private String tags;
  @Enumerated(EnumType.STRING) @Column(nullable = false) private SalesDocumentStatus status;
  @Column(name = "approved_at") private Instant approvedAt;
  @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
  @Column(name = "updated_at", nullable = false) private Instant updatedAt;

  protected SalesDocumentEntity() {}

  public SalesDocumentEntity(UUID id, String title, String content, SalesDocumentType documentType, String author,
      String sourceUrl, String sourceReference, String tags, SalesDocumentStatus status, Instant approvedAt,
      Instant createdAt, Instant updatedAt) {
    this.id = id; this.title = title; this.content = content; this.documentType = documentType; this.author = author;
    this.sourceUrl = sourceUrl; this.sourceReference = sourceReference; this.tags = tags; this.status = status;
    this.approvedAt = approvedAt; this.createdAt = createdAt; this.updatedAt = updatedAt;
  }

  public UUID getId() { return id; }
  public String getTitle() { return title; }
  public String getContent() { return content; }
  public SalesDocumentType getDocumentType() { return documentType; }
  public String getAuthor() { return author; }
  public String getSourceUrl() { return sourceUrl; }
  public String getSourceReference() { return sourceReference; }
  public String getTags() { return tags; }
  public SalesDocumentStatus getStatus() { return status; }
  public Instant getApprovedAt() { return approvedAt; }
  public Instant getCreatedAt() { return createdAt; }
  public Instant getUpdatedAt() { return updatedAt; }
}
