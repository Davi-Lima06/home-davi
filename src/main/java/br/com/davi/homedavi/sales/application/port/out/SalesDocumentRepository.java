package br.com.davi.homedavi.sales.application.port.out;

import br.com.davi.homedavi.sales.domain.SalesDocument;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SalesDocumentRepository {
  SalesDocument save(SalesDocument document);

  Optional<SalesDocument> findById(UUID documentId);

  List<SalesDocument> listApproved(int limit);
}
