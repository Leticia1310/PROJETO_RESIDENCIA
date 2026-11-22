package br.com.guedes.gerenciamento_financeiro.service;

import br.com.guedes.gerenciamento_financeiro.dto.RelatorioResponse;
import br.com.guedes.gerenciamento_financeiro.model.TipoTransacao;
import br.com.guedes.gerenciamento_financeiro.model.Transacao;
import br.com.guedes.gerenciamento_financeiro.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RelatorioFinanceiroService {

    private final TransacaoRepository transacaoRepository;

    public RelatorioFinanceiroService(TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    public RelatorioResponse gerarRelatorio(LocalDate inicio, LocalDate fim) {
        List<Transacao> transacoes = transacaoRepository.findByDataBetween(inicio, fim);

        BigDecimal totalReceitas = BigDecimal.ZERO;
        BigDecimal totalDespesas = BigDecimal.ZERO;
        Map<String, BigDecimal> gastosPorCategoriaBruto = new HashMap<>();

        for (Transacao t : transacoes) {
            if (t.getTipo() == TipoTransacao.RECEITA) {
                totalReceitas = totalReceitas.add(t.getValor());
            } else if (t.getTipo() == TipoTransacao.DESPESA) {
                totalDespesas = totalDespesas.add(t.getValor());

                if (t.getCategoria() != null) {
                    String nomeCat = t.getCategoria().getNome();
                    gastosPorCategoriaBruto.put(nomeCat, gastosPorCategoriaBruto.getOrDefault(nomeCat, BigDecimal.ZERO).add(t.getValor()));
                }
            }
        }

        BigDecimal saldo = totalReceitas.subtract(totalDespesas);

       
        final BigDecimal totalDespesasFinal = totalDespesas;

        Map<String, String> distribuicaoComPercentual = new LinkedHashMap<>();
        
        if (totalDespesasFinal.compareTo(BigDecimal.ZERO) > 0) {
            distribuicaoComPercentual = gastosPorCategoriaBruto.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()) 
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> {
                        BigDecimal valor = entry.getValue();
                        
                        BigDecimal percentual = valor.divide(totalDespesasFinal, 4, RoundingMode.HALF_UP)
                                                    .multiply(BigDecimal.valueOf(100));
                                                    
                        return "R$ " + valor + " (" + percentual.setScale(2, RoundingMode.HALF_UP) + "%)";
                    },
                    (e1, e2) -> e1,
                    LinkedHashMap::new
                ));
        }

        String statusFinanceiro;
        int comparacao = saldo.compareTo(BigDecimal.ZERO);
        if (comparacao > 0) {
            statusFinanceiro = "Saldo Positivo";
        } else if (comparacao < 0) {
            statusFinanceiro = "Gastos acima das receitas";
        } else {
            statusFinanceiro = "EQUILIBRADO";
        }

        return new RelatorioResponse(
            inicio,
            fim,
            totalReceitas,
            totalDespesas,
            saldo,
            distribuicaoComPercentual,
            statusFinanceiro
        );
    }
}