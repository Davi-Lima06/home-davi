package br.com.davi.homedavi.finance.adapter.in.finance.mcp;

import br.com.davi.homedavi.finance.application.port.in.finance.GetAccountBalanceUseCase;
import br.com.davi.homedavi.finance.application.port.in.finance.GetFinancialSnapshotUseCase;
import br.com.davi.homedavi.finance.application.port.in.finance.ListFinancialAccountsUseCase;
import br.com.davi.homedavi.finance.application.port.in.finance.ListFinancialTransactionsUseCase;
import br.com.davi.homedavi.finance.domain.finance.AccountBalance;
import br.com.davi.homedavi.finance.domain.finance.FinancialAccount;
import br.com.davi.homedavi.finance.domain.finance.FinancialSnapshot;
import br.com.davi.homedavi.finance.domain.finance.TransactionsByType;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Ferramentas MCP do tópico finance. Cada tópico expõe suas próprias tools por um
 * ToolCallbackProvider.
 */
@Component
public class FinanceMcpTools {
  private static final Logger log = LoggerFactory.getLogger(FinanceMcpTools.class);

  private final ListFinancialTransactionsUseCase listTransactions;
  private final GetAccountBalanceUseCase getAccountBalance;
  private final ListFinancialAccountsUseCase listAccounts;
  private final GetFinancialSnapshotUseCase getFinancialSnapshot;

  public FinanceMcpTools(
      ListFinancialTransactionsUseCase listTransactions,
      GetAccountBalanceUseCase getAccountBalance,
      ListFinancialAccountsUseCase listAccounts,
      GetFinancialSnapshotUseCase getFinancialSnapshot) {
    this.listTransactions = listTransactions;
    this.getAccountBalance = getAccountBalance;
    this.listAccounts = listAccounts;
    this.getFinancialSnapshot = getFinancialSnapshot;
  }

  @Tool(
      name = "financa_obter_resumo",
      description =
          "Retorna um snapshot financeiro consolidado em uma única chamada: status e horário da"
              + " última sincronização, contas e saldos atuais, transações sincronizadas desde a"
              + " última janela conhecida, transações pendentes, faturas de cartão em aberto,"
              + " conexões bancárias (items) e seus estados, investimentos, empréstimos e"
              + " erros/limitações. Consulte esta ferramenta primeiro para avaliar se os dados estão"
              + " completos e confiáveis; use as tools específicas para aprofundar em um recurso.")
  public FinancialSnapshot getFinancialSnapshot() {
    return getFinancialSnapshot.getFinancialSnapshot();
  }

  @Tool(
      name = "financa_listar_contas",
      description =
          "Lista as contas já sincronizadas no Home Davi. Use esta ferramenta primeiro para obter o"
              + " accountId antes de consultar saldo ou transações.")
  public List<FinancialAccount> listAccounts() {
    return listAccounts.listAccounts();
  }

  @Tool(
      name = "financa_listar_transacoes",
      description =
          "Lista as transações do banco por tipo de conta e período. type: 'credit' (cartão) ou"
              + " 'bank' (pix); se nulo, retorna os dois separados. from/to no formato yyyy-MM-dd;"
              + " se nulos, usa os últimos 30 dias. O retorno separa as transações em 'credit' e"
              + " 'bank'.")
  public TransactionsByType getTransactions(
      @ToolParam(required = false, description = "Tipo da conta: 'credit' (cartão) ou 'bank' (pix); nulo = ambos")
          String type,
      @ToolParam(required = false, description = "Data inicial (yyyy-MM-dd); nulo = 30 dias atrás")
          String from,
      @ToolParam(required = false, description = "Data final (yyyy-MM-dd); nulo = hoje") String to) {
    log.info("MCP tool getTransactions called: type={}, from={}, to={}", type, from, to);
    return listTransactions.getTransactions(blankToNull(type), parseDate(from), parseDate(to));
  }

  private static String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }

  private static LocalDate parseDate(String value) {
    return value == null || value.isBlank() ? null : LocalDate.parse(value.trim());
  }

  @Tool(
      name = "financa_obter_saldo_conta",
      description =
          "Busca na Pluggy o saldo atual de uma conta pelo identificador (UUID) da conta.")
  public AccountBalance getAccountBalance(
      @ToolParam(description = "Identificador (UUID) da conta na Pluggy") String accountId) {
    log.info("MCP tool getAccountBalance called: accountId={}", accountId);
    return getAccountBalance.getAccountBalance(UUID.fromString(accountId));
  }
}
