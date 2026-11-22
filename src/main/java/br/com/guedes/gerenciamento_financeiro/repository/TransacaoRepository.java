package br.com.guedes.gerenciamento_financeiro.repository;

import br.com.guedes.gerenciamento_financeiro.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository 
public interface TransacaoRepository extends JpaRepository<Transacao, Long> {


    List<Transacao> findByAtivoTrueOrderByDataDesc();

    List<Transacao> findByAtivoTrueAndDataBetweenOrderByDataDesc(LocalDate dataInicio, LocalDate dataFim);

    Optional<Transacao> findByIdAndAtivoTrue(Long id);

    List<Transacao> findByDataBetween(LocalDate inicio, LocalDate fim);
}