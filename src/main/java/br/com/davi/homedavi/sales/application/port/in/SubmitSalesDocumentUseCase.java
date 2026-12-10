package br.com.davi.homedavi.sales.application.port.in;

import br.com.davi.homedavi.sales.domain.SalesDocument;
import br.com.davi.homedavi.sales.domain.SalesDocumentType;

public interface SubmitSalesDocumentUseCase {
  SalesDocument submit(SubmitSalesDocumentCommand command);

  record SubmitSalesDocumentCommand(
      String title,
      String content,
      SalesDocumentType documentType,
      String author,
      String sourceUrl,
      String sourceReference,
      String tags) {}
}
