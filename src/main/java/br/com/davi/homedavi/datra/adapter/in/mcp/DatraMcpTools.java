package br.com.davi.homedavi.datra.adapter.in.mcp;

import br.com.davi.homedavi.datra.application.port.in.SearchApprovedDatraKnowledgeUseCase;
import br.com.davi.homedavi.datra.application.port.in.SubmitDatraDocumentUseCase;
import br.com.davi.homedavi.datra.application.port.in.UpdateDatraDocumentUseCase;
import br.com.davi.homedavi.datra.domain.DatraDocument;
import java.util.List;
import java.util.UUID;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/** Retrieval tools for Hermes' Datra profile. Only approved sources are reachable here. */
@Component
public class DatraMcpTools {
  private final SearchApprovedDatraKnowledgeUseCase knowledge;
  private final SubmitDatraDocumentUseCase submitDocument;
  private final UpdateDatraDocumentUseCase updateDocument;

  public DatraMcpTools(
      SearchApprovedDatraKnowledgeUseCase knowledge,
      SubmitDatraDocumentUseCase submitDocument,
      UpdateDatraDocumentUseCase updateDocument) {
    this.knowledge = knowledge;
    this.submitDocument = submitDocument;
    this.updateDocument = updateDocument;
  }

  @Tool(
      name = "datra_inserir_documento",
      description =
          "Insere um novo documento na base Datra para revisão humana. O documento é criado como"
              + " PENDING_APPROVAL e não fica disponível ao RAG até que uma pessoa o aprove. Não"
              + " use para inserir conversas brutas de clientes como conhecimento aprovado.")
  public DatraDocument insertDatraDocument(
      @ToolParam(description = "Título objetivo do documento") String title,
      @ToolParam(description = "Conteúdo completo a ser revisado") String content,
      @ToolParam(required = false, description = "URL da fonte, se existir") String sourceUrl,
      @ToolParam(required = false, description = "Referência ou origem interna do conteúdo")
          String sourceReference,
      @ToolParam(required = false, description = "Tags separadas por vírgula") String tags) {
    return submitDocument.submit(
        new SubmitDatraDocumentUseCase.SubmitDatraDocumentCommand(
            title, content, sourceUrl, sourceReference, tags));
  }

  @Tool(
      name = "datra_atualizar_documento",
      description =
          "Atualiza integralmente um documento Datra existente. Qualquer alteração devolve o"
              + " documento para PENDING_APPROVAL e remove sua disponibilidade no RAG, até nova"
              + " aprovação humana. Envie todos os campos de conteúdo novamente.")
  public DatraDocument updateDatraDocument(
      @ToolParam(description = "UUID do documento a atualizar") String documentId,
      @ToolParam(description = "Novo título completo") String title,
      @ToolParam(description = "Novo conteúdo completo") String content,
      @ToolParam(required = false, description = "URL da fonte, se existir") String sourceUrl,
      @ToolParam(required = false, description = "Referência ou origem interna do conteúdo")
          String sourceReference,
      @ToolParam(required = false, description = "Tags separadas por vírgula") String tags) {
    return updateDocument.update(
        new UpdateDatraDocumentUseCase.UpdateDatraDocumentCommand(
            UUID.fromString(documentId), title, content, sourceUrl, sourceReference, tags));
  }

  @Tool(
      name = "datra_pesquisar_conhecimento",
      description =
          "Pesquisa a base de conhecimento aprovada da Datra. Use para responder sobre emissão de"
              + " notas fiscais via WhatsApp, DAS/MEI, produto e processos internos. Retorna apenas"
              + " documentos que foram aprovados por uma pessoa; cite o título e a fonte ao responder.")
  public List<DatraDocument> searchDatraKnowledge(
      @ToolParam(description = "Pergunta ou termos para pesquisar na base Datra") String query,
      @ToolParam(required = false, description = "Máximo de documentos, de 1 a 20; padrão 10")
          Integer limit) {
    return knowledge.search(query, limit == null ? 10 : limit);
  }

  @Tool(
      name = "datra_ler_documento",
      description =
          "Lê um documento específico já aprovado na base Datra. Não use documentos não aprovados"
              + " como fonte de informação.")
  public DatraDocument readDatraDocument(
      @ToolParam(description = "UUID retornado por searchDatraKnowledge") String documentId) {
    return knowledge.getApproved(UUID.fromString(documentId));
  }

  @Tool(
      name = "datra_listar_documentos_aprovados",
      description =
          "Lista os documentos aprovados mais recentemente na base de conhecimento Datra. Útil para"
              + " descobrir as fontes disponíveis antes de uma pergunta ampla.")
  public List<DatraDocument> listApprovedDatraDocuments(
      @ToolParam(required = false, description = "Máximo de documentos, de 1 a 20; padrão 10")
          Integer limit) {
    return knowledge.listApproved(limit == null ? 10 : limit);
  }
}
