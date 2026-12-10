package br.com.davi.homedavi.sales.application.service;

import java.util.UUID;

public class SalesDocumentNotFoundException extends RuntimeException {
  public SalesDocumentNotFoundException(UUID documentId) {
    super("Documento de vendas não encontrado: " + documentId);
  }
}
