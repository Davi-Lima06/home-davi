package br.com.davi.homedavi.datra.application.port.in;

import br.com.davi.homedavi.datra.domain.DatraDocument;
import java.util.UUID;

public interface UpdateDatraDocumentUseCase {
  DatraDocument update(UpdateDatraDocumentCommand command);

  record UpdateDatraDocumentCommand(
      UUID documentId,
      String title,
      String content,
      String sourceUrl,
      String sourceReference,
      String tags) {}
}
