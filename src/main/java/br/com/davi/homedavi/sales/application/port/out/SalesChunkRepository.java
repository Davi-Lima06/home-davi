package br.com.davi.homedavi.sales.application.port.out;

import br.com.davi.homedavi.sales.domain.SalesDocumentChunk;
import br.com.davi.homedavi.sales.domain.SalesKnowledgeHit;
import java.util.List;
import java.util.UUID;

public interface SalesChunkRepository {
  void replaceForDocument(UUID documentId, List<SalesDocumentChunk> chunks);

  List<SalesKnowledgeHit> searchApproved(String query, int limit);
}
