package br.com.davi.homedavi.sales.application.service;

import br.com.davi.homedavi.sales.application.port.in.ApproveSalesDocumentUseCase;
import br.com.davi.homedavi.sales.application.port.in.SearchSalesKnowledgeUseCase;
import br.com.davi.homedavi.sales.application.port.in.SubmitSalesDocumentUseCase;
import br.com.davi.homedavi.sales.application.port.in.UpdateSalesDocumentUseCase;
import br.com.davi.homedavi.sales.application.port.out.SalesChunkRepository;
import br.com.davi.homedavi.sales.application.port.out.SalesDocumentRepository;
import br.com.davi.homedavi.sales.domain.SalesDocument;
import br.com.davi.homedavi.sales.domain.SalesDocumentChunk;
import br.com.davi.homedavi.sales.domain.SalesDocumentStatus;
import br.com.davi.homedavi.sales.domain.SalesKnowledgeHit;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Keeps raw source material out of retrieval until it receives explicit human approval. */
@Service
@Transactional
public class SalesKnowledgeService
    implements
        SubmitSalesDocumentUseCase,
        UpdateSalesDocumentUseCase,
        ApproveSalesDocumentUseCase,
        SearchSalesKnowledgeUseCase {
  static final int DEFAULT_LIMIT = 10;
  static final int MAX_LIMIT = 20;
  private static final int CHUNK_SIZE = 1_200;
  private static final int CHUNK_OVERLAP = 180;

  private final SalesDocumentRepository documents;
  private final SalesChunkRepository chunks;

  public SalesKnowledgeService(SalesDocumentRepository documents, SalesChunkRepository chunks) {
    this.documents = documents;
    this.chunks = chunks;
  }

  @Override
  public SalesDocument submit(SubmitSalesDocumentCommand command) {
    Instant now = Instant.now();
    SalesDocument document =
        documents.save(
            new SalesDocument(
                UUID.randomUUID(),
                requireText(command.title(), "title"),
                requireText(command.content(), "content"),
                requireType(command.documentType()),
                blankToNull(command.author()),
                blankToNull(command.sourceUrl()),
                blankToNull(command.sourceReference()),
                blankToNull(command.tags()),
                SalesDocumentStatus.PENDING_APPROVAL,
                null,
                now,
                now));
    replaceChunks(document);
    return document;
  }

  @Override
  public SalesDocument update(UpdateSalesDocumentCommand command) {
    SalesDocument current = find(command.documentId());
    if (current.status() == SalesDocumentStatus.ARCHIVED) {
      throw new IllegalStateException("Documentos arquivados não podem ser alterados");
    }
    SalesDocument updated =
        documents.save(
            new SalesDocument(
                current.id(),
                requireText(command.title(), "title"),
                requireText(command.content(), "content"),
                requireType(command.documentType()),
                blankToNull(command.author()),
                blankToNull(command.sourceUrl()),
                blankToNull(command.sourceReference()),
                blankToNull(command.tags()),
                SalesDocumentStatus.PENDING_APPROVAL,
                null,
                current.createdAt(),
                Instant.now()));
    replaceChunks(updated);
    return updated;
  }

  @Override
  public SalesDocument approve(UUID documentId) {
    SalesDocument document = find(documentId);
    if (document.status() == SalesDocumentStatus.ARCHIVED) {
      throw new IllegalStateException("Documentos arquivados não podem ser aprovados");
    }
    if (document.status() == SalesDocumentStatus.APPROVED) return document;
    Instant now = Instant.now();
    return documents.save(
        new SalesDocument(
            document.id(),
            document.title(),
            document.content(),
            document.documentType(),
            document.author(),
            document.sourceUrl(),
            document.sourceReference(),
            document.tags(),
            SalesDocumentStatus.APPROVED,
            now,
            document.createdAt(),
            now));
  }

  @Override
  @Transactional(readOnly = true)
  public List<SalesKnowledgeHit> search(String query, int limit) {
    return chunks.searchApproved(requireText(query, "query"), normalizeLimit(limit));
  }

  @Override
  @Transactional(readOnly = true)
  public SalesDocument getApproved(UUID documentId) {
    SalesDocument document = find(documentId);
    if (document.status() != SalesDocumentStatus.APPROVED) {
      throw new SalesDocumentNotFoundException(documentId);
    }
    return document;
  }

  @Override
  @Transactional(readOnly = true)
  public List<SalesDocument> listApproved(int limit) {
    return documents.listApproved(normalizeLimit(limit));
  }

  private SalesDocument find(UUID documentId) {
    return documents.findById(documentId).orElseThrow(() -> new SalesDocumentNotFoundException(documentId));
  }

  private void replaceChunks(SalesDocument document) {
    List<String> contentChunks = splitIntoChunks(document.content());
    List<SalesDocumentChunk> entities = new ArrayList<>(contentChunks.size());
    for (int index = 0; index < contentChunks.size(); index++) {
      entities.add(new SalesDocumentChunk(UUID.randomUUID(), document.id(), index, contentChunks.get(index)));
    }
    chunks.replaceForDocument(document.id(), entities);
  }

  static List<String> splitIntoChunks(String content) {
    String normalized = content.trim().replaceAll("\\s+", " ");
    List<String> result = new ArrayList<>();
    int start = 0;
    while (start < normalized.length()) {
      int end = Math.min(normalized.length(), start + CHUNK_SIZE);
      if (end < normalized.length()) {
        int boundary = normalized.lastIndexOf(' ', end);
        if (boundary > start + CHUNK_SIZE / 2) end = boundary;
      }
      result.add(normalized.substring(start, end).trim());
      if (end == normalized.length()) break;
      start = Math.max(end - CHUNK_OVERLAP, start + 1);
    }
    return result;
  }

  private static String requireText(String value, String field) {
    if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " é obrigatório");
    return value.trim();
  }

  private static <T> T requireType(T value) {
    if (value == null) throw new IllegalArgumentException("documentType é obrigatório");
    return value;
  }

  private static String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }

  private static int normalizeLimit(int limit) {
    return limit <= 0 ? DEFAULT_LIMIT : Math.min(limit, MAX_LIMIT);
  }
}
