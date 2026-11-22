package br.com.guedes.gerenciamento_financeiro.repository;

import br.com.guedes.gerenciamento_financeiro.model.Orcamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository 
public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {
    
    // Busca orçamentos de um mês específico (ex: "2026-11")
    List<Orcamento> findByMesAno(String mesAno);

    // Busca o orçamento de uma categoria específica em um mês específico
    Optional<Orcamento> findByCategoriaIdAndMesAno(Long categoriaId, String mesAno);
}