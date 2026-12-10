package br.com.davi.homedavi.sales.adapter.out.persistence;

import br.com.davi.homedavi.sales.adapter.out.persistence.entity.SalesDocumentEntity;
import br.com.davi.homedavi.sales.adapter.out.persistence.repository.SalesDocumentJpaRepository;
import br.com.davi.homedavi.sales.application.port.out.SalesDocumentRepository;
import br.com.davi.homedavi.sales.domain.SalesDocument;
import br.com.davi.homedavi.sales.domain.SalesDocumentStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

@Repository
public class JpaSalesDocumentRepository implements SalesDocumentRepository {
  private final SalesDocumentJpaRepository repository;

  public JpaSalesDocumentRepository(SalesDocumentJpaRepository repository) {
    this.repository = repository;
  }

  @Override
  public SalesDocument save(SalesDocument document) {
    return toDomain(repository.save(toEntity(document)));
  }

  @Override
  public Optional<SalesDocument> findById(UUID documentId) {
    return repository.findById(documentId).map(JpaSalesDocumentRepository::toDomain);
  }

  @Override
  public List<SalesDocument> listApproved(int limit) {
    return repository
        .findByStatusOrderByApprovedAtDescUpdatedAtDesc(SalesDocumentStatus.APPROVED, PageRequest.of(0, limit))
        .stream()
        .map(JpaSalesDocumentRepository::toDomain)
        .toList();
  }

  private static SalesDocumentEntity toEntity(SalesDocument document) {
    return new SalesDocumentEntity(
        document.id(), document.title(), document.content(), document.documentType(), document.author(),
        document.sourceUrl(), document.sourceReference(), document.tags(), document.status(), document.approvedAt(),
        document.createdAt(), document.updatedAt());
  }

  private static SalesDocument toDomain(SalesDocumentEntity entity) {
    return new SalesDocument(
        entity.getId(), entity.getTitle(), entity.getContent(), entity.getDocumentType(), entity.getAuthor(),
        entity.getSourceUrl(), entity.getSourceReference(), entity.getTags(), entity.getStatus(), entity.getApprovedAt(),
        entity.getCreatedAt(), entity.getUpdatedAt());
  }
}
