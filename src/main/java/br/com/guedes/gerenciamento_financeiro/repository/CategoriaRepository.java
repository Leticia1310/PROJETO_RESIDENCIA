package br.com.guedes.gerenciamento_financeiro.repository;

import br.com.guedes.gerenciamento_financeiro.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository 
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNomeIgnoreCase(String nome);
    Optional<Categoria> findByNomeIgnoreCase(String nome);
}