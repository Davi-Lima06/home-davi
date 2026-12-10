package br.com.davi.homedavi.sales.application.port.in;

import br.com.davi.homedavi.sales.domain.SalesDocument;
import java.util.UUID;

public interface ApproveSalesDocumentUseCase {
  SalesDocument approve(UUID documentId);
}
