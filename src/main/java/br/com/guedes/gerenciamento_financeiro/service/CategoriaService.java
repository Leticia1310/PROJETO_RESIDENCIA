package br.com.guedes.gerenciamento_financeiro.service;

import br.com.guedes.gerenciamento_financeiro.dto.CategoriaRequest;
import br.com.guedes.gerenciamento_financeiro.dto.CategoriaResponse;
import br.com.guedes.gerenciamento_financeiro.model.Categoria;
import br.com.guedes.gerenciamento_financeiro.repository.CategoriaRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @PostConstruct
    public void criarCategoriasPadrao() {
        List<String> categoriasPadrao = Arrays.asList(
            "Alimentação", "Moradia", "Transporte", "Saúde", 
            "Educação", "Lazer", "Compras", "Investimentos", 
            "Assinaturas", "Impostos", "Contas e Serviços", "Outros"
        );

        for (String nomeCategoria : categoriasPadrao) {
            if (!categoriaRepository.existsByNomeIgnoreCase(nomeCategoria)) {
                categoriaRepository.save(new Categoria(nomeCategoria));
            }
        }
    }

    @Transactional
    public CategoriaResponse cadastrarCategoria(CategoriaRequest request) {
        if (categoriaRepository.existsByNomeIgnoreCase(request.getNome().trim())) {
            throw new IllegalArgumentException("Já existe uma categoria com o nome: " + request.getNome());
        }

        Categoria categoria = new Categoria(request.getNome().trim());
        Categoria salva = categoriaRepository.save(categoria);
        return mapToResponse(salva);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarCategorias() {
        return categoriaRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscarCategoriaPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoria com o ID " + id + " não encontrada."));
        return mapToResponse(categoria);
    }

    @Transactional
    public CategoriaResponse editarCategoria(Long id, CategoriaRequest request) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoria com o ID " + id + " não encontrada."));

        String novoNome = request.getNome().trim();
        if (!categoria.getNome().equalsIgnoreCase(novoNome) && categoriaRepository.existsByNomeIgnoreCase(novoNome)) {
            throw new IllegalArgumentException("Já existe uma categoria com o nome: " + novoNome);
        }

        categoria.setNome(novoNome);
        Categoria atualizada = categoriaRepository.save(categoria);
        return mapToResponse(atualizada);
    }

    private CategoriaResponse mapToResponse(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome());
    }

    @Transactional
public void deletarCategoria(Long id) {
    Categoria categoria = categoriaRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Categoria com o ID " + id + " não encontrada."));

    if ("Outros".equalsIgnoreCase(categoria.getNome().trim())) {
        throw new IllegalArgumentException("A categoria Outros não pode ser excluída.");
    }

    categoriaRepository.delete(categoria);
}
}