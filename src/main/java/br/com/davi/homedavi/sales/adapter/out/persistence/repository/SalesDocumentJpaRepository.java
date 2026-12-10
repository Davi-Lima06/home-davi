package br.com.davi.homedavi.sales.adapter.out.persistence.repository;

import br.com.davi.homedavi.sales.adapter.out.persistence.entity.SalesDocumentEntity;
import br.com.davi.homedavi.sales.domain.SalesDocumentStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesDocumentJpaRepository extends JpaRepository<SalesDocumentEntity, UUID> {
  List<SalesDocumentEntity> findByStatusOrderByApprovedAtDescUpdatedAtDesc(
      SalesDocumentStatus status, Pageable pageable);
}
