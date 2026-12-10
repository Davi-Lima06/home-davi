package br.com.davi.homedavi.personal.adapter.in;

import br.com.davi.homedavi.personal.application.PersonalDocumentStore;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Component
public class PersonalMcpTools {
  private static final int MAX_BYTES = 10 * 1024 * 1024;
  private final PersonalDocumentStore store;
  public PersonalMcpTools(PersonalDocumentStore store) { this.store = store; }

  @Tool(name = "pessoal_guardar_documento", description = "Guarda um documento pessoal original em base64, até 10 MiB. Somente com autorização do usuário.")
  public PersonalDocumentStore.DocumentMetadata save(
      @ToolParam(description = "Nome do arquivo") String filename,
      @ToolParam(description = "Tipo MIME do arquivo") String mediaType,
      @ToolParam(description = "Conteúdo binário codificado em base64") String contentBase64,
      @ToolParam(required = false, description = "Descrição opcional") String description) {
    if (filename == null || filename.isBlank() || mediaType == null || mediaType.isBlank())
      throw new IllegalArgumentException("Nome e tipo MIME são obrigatórios");
    if (contentBase64 == null || contentBase64.length() > 4 * ((MAX_BYTES + 2) / 3))
      throw new IllegalArgumentException("Arquivo ausente ou maior que 10 MiB");
    byte[] content = Base64.getDecoder().decode(contentBase64);
    if (content.length == 0 || content.length > MAX_BYTES) throw new IllegalArgumentException("Tamanho inválido");
    return store.save(UUID.randomUUID(), filename.trim(), mediaType.trim(), description, content);
  }

  @Tool(name = "pessoal_listar_documentos", description = "Lista metadados dos documentos pessoais, sem retornar conteúdo.")
  public List<PersonalDocumentStore.DocumentMetadata> list(@ToolParam(required = false, description = "Máximo de resultados, até 100") Integer limit) {
    return store.list(limit == null ? 20 : Math.max(1, Math.min(limit, 100)));
  }

  @Tool(name = "pessoal_obter_documento", description = "Retorna um documento pessoal pelo UUID como base64. Envie somente quando solicitado pelo usuário.")
  public DocumentResponse get(@ToolParam(description = "UUID do documento") String id) {
    var document = store.find(UUID.fromString(id)).orElseThrow(() -> new IllegalArgumentException("Documento não encontrado"));
    return new DocumentResponse(document.metadata(), Base64.getEncoder().encodeToString(document.content()));
  }
  public record DocumentResponse(PersonalDocumentStore.DocumentMetadata metadata, String contentBase64) {}

  @Configuration
  static class Config {
    @Bean ToolCallbackProvider personalToolCallbackProvider(PersonalMcpTools tools) {
      return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
  }
}
