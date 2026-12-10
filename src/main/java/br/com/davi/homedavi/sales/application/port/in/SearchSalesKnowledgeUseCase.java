package br.com.davi.homedavi.sales.application.port.in;

import br.com.davi.homedavi.sales.domain.SalesDocument;
import br.com.davi.homedavi.sales.domain.SalesKnowledgeHit;
import java.util.List;
import java.util.UUID;

public interface SearchSalesKnowledgeUseCase {
  List<SalesKnowledgeHit> search(String query, int limit);

  SalesDocument getApproved(UUID documentId);

  List<SalesDocument> listApproved(int limit);
}
