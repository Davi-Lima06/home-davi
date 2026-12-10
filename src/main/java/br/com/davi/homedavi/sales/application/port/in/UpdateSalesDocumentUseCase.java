package br.com.davi.homedavi.sales.application.port.in;

import br.com.davi.homedavi.sales.domain.SalesDocument;
import br.com.davi.homedavi.sales.domain.SalesDocumentType;
import java.util.UUID;

public interface UpdateSalesDocumentUseCase {
  SalesDocument update(UpdateSalesDocumentCommand command);

  record UpdateSalesDocumentCommand(
      UUID documentId,
      String title,
      String content,
      SalesDocumentType documentType,
      String author,
      String sourceUrl,
      String sourceReference,
      String tags) {}
}
