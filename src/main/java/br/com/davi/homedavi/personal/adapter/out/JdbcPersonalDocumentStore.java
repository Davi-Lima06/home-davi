package br.com.davi.homedavi.personal.adapter.out;

import br.com.davi.homedavi.personal.application.PersonalDocumentStore;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcPersonalDocumentStore implements PersonalDocumentStore {
  private final JdbcTemplate jdbc;

  public JdbcPersonalDocumentStore(JdbcTemplate jdbc) { this.jdbc = jdbc; }

  @Override
  public DocumentMetadata save(UUID id, String filename, String mediaType, String description, byte[] content) {
    jdbc.update("insert into personal.documents (id, filename, media_type, description, content) values (?, ?, ?, ?, ?)",
        id, filename, mediaType, description, content);
    return find(id).orElseThrow().metadata();
  }

  @Override
  public List<DocumentMetadata> list(int limit) {
    return jdbc.query("select id, filename, media_type, description, octet_length(content) as size_bytes, created_at from personal.documents order by created_at desc limit ?",
        (rs, row) -> new DocumentMetadata(rs.getObject("id", UUID.class), rs.getString("filename"),
            rs.getString("media_type"), rs.getString("description"), rs.getLong("size_bytes"),
            rs.getObject("created_at", java.time.OffsetDateTime.class)), limit);
  }

  @Override
  public Optional<Document> find(UUID id) {
    return jdbc.query("select *, octet_length(content) as size_bytes from personal.documents where id = ?",
        (rs, row) -> new Document(new DocumentMetadata(rs.getObject("id", UUID.class), rs.getString("filename"),
            rs.getString("media_type"), rs.getString("description"), rs.getLong("size_bytes"),
            rs.getObject("created_at", java.time.OffsetDateTime.class)), rs.getBytes("content")), id).stream().findFirst();
  }
}
