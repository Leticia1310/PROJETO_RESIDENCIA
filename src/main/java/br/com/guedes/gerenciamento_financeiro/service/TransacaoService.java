package br.com.guedes.gerenciamento_financeiro.service;

import br.com.guedes.gerenciamento_financeiro.dto.TransacaoRequest;
import br.com.guedes.gerenciamento_financeiro.dto.TransacaoResponse;
import br.com.guedes.gerenciamento_financeiro.model.Categoria;
import br.com.guedes.gerenciamento_financeiro.model.TipoTransacao;
import br.com.guedes.gerenciamento_financeiro.model.Transacao;
import br.com.guedes.gerenciamento_financeiro.repository.CategoriaRepository;
import br.com.guedes.gerenciamento_financeiro.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final CategoriaRepository categoriaRepository;

    public TransacaoService(TransacaoRepository transacaoRepository, CategoriaRepository categoriaRepository) {
        this.transacaoRepository = transacaoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public TransacaoResponse criarTransacao(TransacaoRequest request) {
        Categoria categoria = null;

        
        if (request.getTipo() == TipoTransacao.DESPESA) {
            if (request.getCategoriaId() == null) {
                throw new IllegalArgumentException("A categoria é obrigatória para transações do tipo DESPESA.");
            }
            categoria = categoriaRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada com o ID: " + request.getCategoriaId()));
        }

        Transacao transacao = new Transacao(
                request.getDescricao(),
                request.getValor(),
                request.getData(),
                request.getTipo(),
                categoria
        );

        Transacao salva = transacaoRepository.save(transacao);
        return mapToResponse(salva);
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponse> consultarHistorico(LocalDate dataInicio, LocalDate dataFim) {
        List<Transacao> transacoes;

        
        if (dataInicio != null && dataFim != null) {
            transacoes = transacaoRepository.findByAtivoTrueAndDataBetweenOrderByDataDesc(dataInicio, dataFim);
        } else {
            transacoes = transacaoRepository.findByAtivoTrueOrderByDataDesc();
        }

        return transacoes.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TransacaoResponse editarTransacao(Long id, TransacaoRequest request) {
        Transacao transacao = transacaoRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada ou inativa com o ID: " + id));

        Categoria categoria = null;
        if (request.getTipo() == TipoTransacao.DESPESA) {
            if (request.getCategoriaId() == null) {
                throw new IllegalArgumentException("A categoria é obrigatória para transações do tipo DESPESA.");
            }
            categoria = categoriaRepository.findById(request.getCategoriaId())
                    .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada com o ID: " + request.getCategoriaId()));
        }

        transacao.setDescricao(request.getDescricao());
        transacao.setValor(request.getValor());
        transacao.setData(request.getData());
        transacao.setTipo(request.getTipo());
        transacao.setCategoria(categoria);

        Transacao atualizada = transacaoRepository.save(transacao);
        return mapToResponse(atualizada);
    }

    @Transactional
    public void excluirTransacaoSoft(Long id) {
        Transacao transacao = transacaoRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada com o ID: " + id));
        
        transacao.setAtivo(false);
        transacaoRepository.save(transacao);
    }

    @Transactional
    public void excluirTransacaoHard(Long id) {
        Transacao transacao = transacaoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada com o ID: " + id));
        
        transacaoRepository.delete(transacao);
    }
    
    private TransacaoResponse mapToResponse(Transacao transacao) {
        String nomeCategoria = transacao.getCategoria() != null ? transacao.getCategoria().getNome() : null;
        return new TransacaoResponse(
                transacao.getId(),
                transacao.getDescricao(),
                transacao.getValor(),
                transacao.getData(),
                transacao.getTipo(),
                nomeCategoria
        );
    }
}