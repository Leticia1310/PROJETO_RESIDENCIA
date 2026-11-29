package br.com.guedes.gerenciamento_financeiro.service;

import br.com.guedes.gerenciamento_financeiro.dto.OrcamentoResponseDto;
import br.com.guedes.gerenciamento_financeiro.model.Orcamento;
import br.com.guedes.gerenciamento_financeiro.model.TipoTransacao;
import br.com.guedes.gerenciamento_financeiro.model.Transacao;
import br.com.guedes.gerenciamento_financeiro.repository.OrcamentoRepository;
import br.com.guedes.gerenciamento_financeiro.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrcamentoService {

    private final OrcamentoRepository orcamentoRepository;

    private final TransacaoRepository transacaoRepository;

    public OrcamentoService(OrcamentoRepository orcamentoRepository, TransacaoRepository transacaoRepository) {
        this.orcamentoRepository = orcamentoRepository;
        this.transacaoRepository = transacaoRepository;
    }

    public List<OrcamentoResponseDto> calcularOrcamentosDoMes(String mesAno) {
        
        List<Orcamento> orcamentos = orcamentoRepository.findByMesAno(mesAno);
        List<OrcamentoResponseDto> resposta = new ArrayList<>();

        String[] partes = mesAno.split("-");
        int ano = Integer.parseInt(partes[0]);
        int mes = Integer.parseInt(partes[1]);
        LocalDate inicioMes = LocalDate.of(ano, mes, 1);
        LocalDate fimMes = inicioMes.withDayOfMonth(inicioMes.lengthOfMonth());

        List<Transacao> transacoesDoMes = transacaoRepository.findByDataBetween(inicioMes, fimMes);

        for (Orcamento orcamento : orcamentos) {
            BigDecimal valorGasto = BigDecimal.ZERO;

            for (Transacao t : transacoesDoMes) {
                if (t.getTipo() == TipoTransacao.DESPESA && 
                    t.getCategoria() != null && 
                    t.getCategoria().getId().equals(orcamento.getCategoria().getId())) {
                    valorGasto = valorGasto.add(t.getValor());
                }
            }

            BigDecimal valorRestante = orcamento.getValorLimite().subtract(valorGasto);

            Double percentualUtilizado = 0.0;
            if (orcamento.getValorLimite().compareTo(BigDecimal.ZERO) > 0) {
                percentualUtilizado = valorGasto
                        .divide(orcamento.getValorLimite(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .doubleValue();
            }
            
            
            String statusConsumo;
            if (percentualUtilizado > 100.0) {
                statusConsumo = "LIMITE EXCEDIDO";
            } else if (percentualUtilizado >= 90.0) {
                statusConsumo = "SITUAÇÃO DE RISCO";
            } else if (percentualUtilizado >= 71.0) {
                statusConsumo = "SITUAÇÃO DE ATENÇÃO";
            } else {
                statusConsumo = "NORMAL";
            }

            resposta.add(new OrcamentoResponseDto(
                orcamento.getId(),
                orcamento.getMesAno(),
                orcamento.getCategoria().getNome(),
                orcamento.getValorLimite(),
                valorGasto,
                valorRestante,
                percentualUtilizado,
                statusConsumo
            ));
        }

        return resposta;
    }

    public Orcamento salvar(Orcamento orcamento) {
        return orcamentoRepository.save(orcamento);
    }

    public Orcamento atualizar(Long id, Orcamento dadosAtualizados) {
    Orcamento existente = orcamentoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Orçamento não encontrado com id: " + id));

    if (dadosAtualizados.getValorLimite() != null) {
        if (dadosAtualizados.getValorLimite().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor limite deve ser maior que zero.");
        }
        existente.setValorLimite(dadosAtualizados.getValorLimite());
    }

    if (dadosAtualizados.getMesAno() != null && !dadosAtualizados.getMesAno().isBlank()) {
        existente.setMesAno(dadosAtualizados.getMesAno());
    }

    if (dadosAtualizados.getCategoria() != null) {
        existente.setCategoria(dadosAtualizados.getCategoria());
    }

    return orcamentoRepository.save(existente);
}

public void deletar(Long id) {
    Orcamento existente = orcamentoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Orçamento não encontrado com id: " + id));

    orcamentoRepository.delete(existente);
}
}