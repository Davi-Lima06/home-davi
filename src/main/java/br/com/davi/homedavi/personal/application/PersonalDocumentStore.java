package br.com.davi.homedavi.personal.application;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonalDocumentStore {
  DocumentMetadata save(UUID id, String filename, String mediaType, String description, byte[] content);
  List<DocumentMetadata> list(int limit);
  Optional<Document> find(UUID id);

  record DocumentMetadata(UUID id, String filename, String mediaType, String description,
                          long sizeBytes, OffsetDateTime createdAt) {}
  record Document(DocumentMetadata metadata, byte[] content) {}
}
