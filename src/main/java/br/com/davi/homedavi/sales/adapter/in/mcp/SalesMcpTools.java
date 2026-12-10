package br.com.davi.homedavi.sales.adapter.in.mcp;

import br.com.davi.homedavi.sales.application.port.in.SearchSalesKnowledgeUseCase;
import br.com.davi.homedavi.sales.application.port.in.SubmitSalesDocumentUseCase;
import br.com.davi.homedavi.sales.application.port.in.UpdateSalesDocumentUseCase;
import br.com.davi.homedavi.sales.domain.SalesDocument;
import br.com.davi.homedavi.sales.domain.SalesDocumentType;
import br.com.davi.homedavi.sales.domain.SalesKnowledgeHit;
import java.util.List;
import java.util.UUID;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/** MCP boundary for the sales-specialist profile. Approval deliberately remains a human operation. */
@Component
public class SalesMcpTools {
  private final SearchSalesKnowledgeUseCase knowledge;
  private final SubmitSalesDocumentUseCase submit;
  private final UpdateSalesDocumentUseCase update;

  public SalesMcpTools(
      SearchSalesKnowledgeUseCase knowledge,
      SubmitSalesDocumentUseCase submit,
      UpdateSalesDocumentUseCase update) {
    this.knowledge = knowledge;
    this.submit = submit;
    this.update = update;
  }

  @Tool(
      name = "vendas_inserir_documento",
      description =
          "Adiciona uma fonte de vendas para revisão humana. O resultado fica PENDING_APPROVAL e"
              + " não pode ser usado pelo bot até aprovação explícita.")
  public SalesDocument insert(
      @ToolParam(description = "Título objetivo da fonte") String title,
      @ToolParam(description = "Texto completo extraído do livro, artigo ou playbook") String content,
      @ToolParam(description = "BOOK, ARTICLE, PLAYBOOK ou NOTE") SalesDocumentType documentType,
      @ToolParam(required = false, description = "Autor da obra, se houver") String author,
      @ToolParam(required = false, description = "URL pública ou origem da fonte") String sourceUrl,
      @ToolParam(required = false, description = "Referência bibliográfica ou interna") String sourceReference,
      @ToolParam(required = false, description = "Tags separadas por vírgula") String tags) {
    return submit.submit(
        new SubmitSalesDocumentUseCase.SubmitSalesDocumentCommand(
            title, content, documentType, author, sourceUrl, sourceReference, tags));
  }

  @Tool(
      name = "vendas_atualizar_documento",
      description =
          "Substitui o conteúdo integral de uma fonte de vendas. A alteração remove a aprovação"
              + " anterior e exige nova revisão humana antes de entrar no RAG.")
  public SalesDocument update(
      @ToolParam(description = "UUID do documento") String documentId,
      @ToolParam(description = "Novo título completo") String title,
      @ToolParam(description = "Novo conteúdo completo") String content,
      @ToolParam(description = "BOOK, ARTICLE, PLAYBOOK ou NOTE") SalesDocumentType documentType,
      @ToolParam(required = false, description = "Autor da obra, se houver") String author,
      @ToolParam(required = false, description = "URL pública ou origem da fonte") String sourceUrl,
      @ToolParam(required = false, description = "Referência bibliográfica ou interna") String sourceReference,
      @ToolParam(required = false, description = "Tags separadas por vírgula") String tags) {
    return update.update(
        new UpdateSalesDocumentUseCase.UpdateSalesDocumentCommand(
            UUID.fromString(documentId), title, content, documentType, author, sourceUrl, sourceReference, tags));
  }

  @Tool(
      name = "vendas_pesquisar_conhecimento",
      description =
          "Busca trechos aprovados na base de vendas. Use os trechos como fonte e informe título"
              + " e autor/origem na resposta. Nunca trate documentos pendentes como conhecimento.")
  public List<SalesKnowledgeHit> search(
      @ToolParam(description = "Pergunta ou termos de vendas para pesquisar") String query,
      @ToolParam(required = false, description = "Máximo de trechos, de 1 a 20; padrão 10") Integer limit) {
    return knowledge.search(query, limit == null ? 10 : limit);
  }

  @Tool(name = "vendas_ler_documento", description = "Lê uma fonte de vendas já aprovada pelo UUID.")
  public SalesDocument read(@ToolParam(description = "UUID retornado pela busca") String documentId) {
    return knowledge.getApproved(UUID.fromString(documentId));
  }

  @Tool(name = "vendas_listar_documentos_aprovados", description = "Lista fontes de vendas aprovadas recentemente.")
  public List<SalesDocument> listApproved(
      @ToolParam(required = false, description = "Máximo de documentos, de 1 a 20; padrão 10") Integer limit) {
    return knowledge.listApproved(limit == null ? 10 : limit);
  }
}
