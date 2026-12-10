package br.com.davi.homedavi.sales.adapter.out.persistence;

import br.com.davi.homedavi.sales.application.port.out.SalesChunkRepository;
import br.com.davi.homedavi.sales.domain.SalesDocumentChunk;
import br.com.davi.homedavi.sales.domain.SalesDocumentType;
import br.com.davi.homedavi.sales.domain.SalesKnowledgeHit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** PostgreSQL full-text retrieval. Vector retrieval will use the same approved-only boundary. */
@Repository
public class JdbcSalesChunkRepository implements SalesChunkRepository {
  private static final String FIND_APPROVED =
      """
      select d.id as document_id, d.title, d.document_type, d.author, d.source_url,
             d.source_reference, d.tags, c.chunk_index, c.content
      from sales.document_chunks c
      join sales.documents d on d.id = c.document_id
      where d.status = 'APPROVED'
        and c.search_vector @@ websearch_to_tsquery('portuguese', :query)
      order by ts_rank_cd(c.search_vector, websearch_to_tsquery('portuguese', :query)) desc,
               d.approved_at desc
      limit :limit
      """;

  private final NamedParameterJdbcTemplate jdbc;

  public JdbcSalesChunkRepository(NamedParameterJdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public void replaceForDocument(UUID documentId, List<SalesDocumentChunk> chunks) {
    jdbc.update("delete from sales.document_chunks where document_id = :documentId", Map.of("documentId", documentId));
    for (SalesDocumentChunk chunk : chunks) {
      jdbc.update(
          """
          insert into sales.document_chunks (id, document_id, chunk_index, content)
          values (:id, :documentId, :chunkIndex, :content)
          """,
          Map.of("id", chunk.id(), "documentId", documentId, "chunkIndex", chunk.index(), "content", chunk.content()));
    }
  }

  @Override
  public List<SalesKnowledgeHit> searchApproved(String query, int limit) {
    return jdbc.query(
        FIND_APPROVED,
        Map.of("query", query, "limit", limit),
        (row, ignored) ->
            new SalesKnowledgeHit(
                row.getObject("document_id", UUID.class),
                row.getString("title"),
                SalesDocumentType.valueOf(row.getString("document_type")),
                row.getString("author"),
                row.getString("source_url"),
                row.getString("source_reference"),
                row.getString("tags"),
                row.getInt("chunk_index"),
                row.getString("content")));
  }
}
