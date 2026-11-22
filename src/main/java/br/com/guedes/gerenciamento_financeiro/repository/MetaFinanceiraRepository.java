package br.com.guedes.gerenciamento_financeiro.repository;

import br.com.guedes.gerenciamento_financeiro.model.MetaFinanceira;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MetaFinanceiraRepository extends JpaRepository<MetaFinanceira, Long> {
}