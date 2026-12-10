package br.com.davi.homedavi.sales.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.davi.homedavi.sales.application.port.in.SubmitSalesDocumentUseCase.SubmitSalesDocumentCommand;
import br.com.davi.homedavi.sales.application.port.in.UpdateSalesDocumentUseCase.UpdateSalesDocumentCommand;
import br.com.davi.homedavi.sales.application.port.out.SalesChunkRepository;
import br.com.davi.homedavi.sales.application.port.out.SalesDocumentRepository;
import br.com.davi.homedavi.sales.domain.SalesDocument;
import br.com.davi.homedavi.sales.domain.SalesDocumentChunk;
import br.com.davi.homedavi.sales.domain.SalesDocumentStatus;
import br.com.davi.homedavi.sales.domain.SalesDocumentType;
import br.com.davi.homedavi.sales.domain.SalesKnowledgeHit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SalesKnowledgeServiceTests {
  @Test
  void submittedBookIsChunkedAndInvisibleUntilApproval() {
    var repository = new InMemoryDocumentRepository();
    var chunks = new InMemoryChunkRepository(repository);
    var service = new SalesKnowledgeService(repository, chunks);

    SalesDocument document =
        service.submit(
            new SubmitSalesDocumentCommand(
                "Venda consultiva", "Descubra a dor antes de apresentar a solução.", SalesDocumentType.BOOK,
                "Autor", null, "capítulo 1", "descoberta"));

    assertEquals(SalesDocumentStatus.PENDING_APPROVAL, document.status());
    assertFalse(chunks.chunks.isEmpty());
    assertEquals(List.of(), service.search("dor", 10));
  }

  @Test
  void approvedSourceReturnsChunksAndUpdateRequiresNewApproval() {
    var repository = new InMemoryDocumentRepository();
    var chunks = new InMemoryChunkRepository(repository);
    var service = new SalesKnowledgeService(repository, chunks);
    SalesDocument document =
        service.submit(
            new SubmitSalesDocumentCommand(
                "Objeções", "Entenda o valor percebido antes de discutir preço.", SalesDocumentType.ARTICLE,
                null, null, null, "preço"));

    SalesDocument approved = service.approve(document.id());
    assertEquals(1, service.search("preço", 10).size());

    SalesDocument updated =
        service.update(
            new UpdateSalesDocumentCommand(
                approved.id(), "Objeções", "Novo conteúdo sobre negociação.", SalesDocumentType.ARTICLE,
                null, null, null, "negociação"));
    assertEquals(SalesDocumentStatus.PENDING_APPROVAL, updated.status());
    assertThrows(SalesDocumentNotFoundException.class, () -> service.getApproved(updated.id()));
  }

  @Test
  void longTextIsSplitWithOverlap() {
    String text = "palavra ".repeat(500);
    List<String> chunks = SalesKnowledgeService.splitIntoChunks(text);
    assertEquals(true, chunks.size() > 1);
    assertEquals("palavra", chunks.get(0).substring(0, 7));
  }

  private static final class InMemoryDocumentRepository implements SalesDocumentRepository {
    private final List<SalesDocument> documents = new ArrayList<>();

    @Override
    public SalesDocument save(SalesDocument document) {
      documents.removeIf(existing -> existing.id().equals(document.id()));
      documents.add(document);
      return document;
    }

    @Override
    public Optional<SalesDocument> findById(UUID documentId) {
      return documents.stream().filter(document -> document.id().equals(documentId)).findFirst();
    }

    @Override
    public List<SalesDocument> listApproved(int limit) {
      return documents.stream()
          .filter(document -> document.status() == SalesDocumentStatus.APPROVED)
          .sorted(Comparator.comparing(SalesDocument::approvedAt).reversed())
          .limit(limit)
          .toList();
    }
  }

  private static final class InMemoryChunkRepository implements SalesChunkRepository {
    private final InMemoryDocumentRepository documents;
    private final List<SalesDocumentChunk> chunks = new ArrayList<>();

    private InMemoryChunkRepository(InMemoryDocumentRepository documents) {
      this.documents = documents;
    }

    @Override
    public void replaceForDocument(UUID documentId, List<SalesDocumentChunk> replacement) {
      chunks.removeIf(chunk -> chunk.documentId().equals(documentId));
      chunks.addAll(replacement);
    }

    @Override
    public List<SalesKnowledgeHit> searchApproved(String query, int limit) {
      return chunks.stream()
          .filter(chunk -> chunk.content().toLowerCase().contains(query.toLowerCase()))
          .map(chunk -> toHit(chunk, documents.findById(chunk.documentId()).orElseThrow()))
          .filter(hit -> documents.findById(hit.documentId()).orElseThrow().status() == SalesDocumentStatus.APPROVED)
          .limit(limit)
          .toList();
    }

    private static SalesKnowledgeHit toHit(SalesDocumentChunk chunk, SalesDocument document) {
      return new SalesKnowledgeHit(
          document.id(), document.title(), document.documentType(), document.author(), document.sourceUrl(),
          document.sourceReference(), document.tags(), chunk.index(), chunk.content());
    }
  }
}
