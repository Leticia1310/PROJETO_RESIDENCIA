package br.com.guedes.gerenciamento_financeiro.service;

import br.com.guedes.gerenciamento_financeiro.dto.AlertaResponse;
import br.com.guedes.gerenciamento_financeiro.dto.OrcamentoResponseDto;
import br.com.guedes.gerenciamento_financeiro.model.TipoTransacao;
import br.com.guedes.gerenciamento_financeiro.model.Transacao;
import br.com.guedes.gerenciamento_financeiro.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AlertaService {

    private final OrcamentoService orcamentoService;
    private final TransacaoRepository transacaoRepository;

    public AlertaService(OrcamentoService orcamentoService, TransacaoRepository transacaoRepository) {
        this.orcamentoService = orcamentoService;
        this.transacaoRepository = transacaoRepository;
    }

    public List<AlertaResponse> gerarAlertasEInsights() {
        List<AlertaResponse> alertas = new ArrayList<>();
        LocalDate hoje = LocalDate.now();
        String mesAnoAtual = hoje.getYear() + "-" + String.format("%02d", hoje.getMonthValue());

        long idContador = 1L;

        // =========================================================================
        // PARTE 1: Alertas baseados em Orçamento (Como já tínhamos)
        // =========================================================================
        try {
            List<OrcamentoResponseDto> orcamentosDoMes = orcamentoService.calcularOrcamentosDoMes(mesAnoAtual);

            for (OrcamentoResponseDto o : orcamentosDoMes) {
                if ("LIMITE EXCEDIDO".equals(o.getStatusConsumo())) {
                    alertas.add(new AlertaResponse(
                        idContador++,
                        "ORCAMENTO_ESTOURADO",
                        "O orçamento de " + o.getNomeCategoria() + " ultrapassou o limite definido.",
                        hoje,
                        "NAO_LIDO"
                    ));
                } else if ("SITUAÇÃO DE RISCO".equals(o.getStatusConsumo()) || "SITUAÇÃO DE ATENÇÃO".equals(o.getStatusConsumo())) {
                    alertas.add(new AlertaResponse(
                        idContador++,
                        "ORCAMENTO_RISCO",
                        "O orçamento de " + o.getNomeCategoria() + " está próximo do limite (" + o.getPercentualUtilizado() + "% utilizado).",
                        hoje,
                        "NAO_LIDO"
                    ));
                }
            }
        } catch (Exception e) {
            // Ignora se não houver orçamentos no mês
        }

        // =========================================================================
        // PARTE 2: Insights Históricos (Indo além do orçamento - Aumento de Despesas)
        // =========================================================================
        try {
            // Define o período do mês atual
            LocalDate inicioMesAtual = hoje.withDayOfMonth(1);
            LocalDate fimMesAtual = hoje; // Até o dia de hoje

            // Define o período do mês anterior equivalente
            LocalDate inicioMesAnterior = inicioMesAtual.minusMonths(1);
            LocalDate fimMesAnterior = hoje.minusMonths(1);

            List<Transacao> transacoesAtual = transacaoRepository.findByDataBetween(inicioMesAtual, fimMesAtual);
            List<Transacao> transacoesAnterior = transacaoRepository.findByDataBetween(inicioMesAnterior, fimMesAnterior);

            // Agrupa gastos do mês atual por categoria
            Map<String, BigDecimal> gastosAtualPorCat = new HashMap<>();
            for (Transacao t : transacoesAtual) {
                if (t.getTipo() == TipoTransacao.DESPESA && t.getCategoria() != null) {
                    String cat = t.getCategoria().getNome();
                    gastosAtualPorCat.put(cat, gastosAtualPorCat.getOrDefault(cat, BigDecimal.ZERO).add(t.getValor()));
                }
            }

            // Agrupa gastos do mês anterior por categoria
            Map<String, BigDecimal> gastosAnteriorPorCat = new HashMap<>();
            for (Transacao t : transacoesAnterior) {
                if (t.getTipo() == TipoTransacao.DESPESA && t.getCategoria() != null) {
                    String cat = t.getCategoria().getNome();
                    gastosAnteriorPorCat.put(cat, gastosAnteriorPorCat.getOrDefault(cat, BigDecimal.ZERO).add(t.getValor()));
                }
            }

            // Compara categoria por categoria para detectar aumento relevante (Ex: aumento superior a 30%)
            for (Map.Entry<String, BigDecimal> entry : gastosAtualPorCat.entrySet()) {
                String categoria = entry.getKey();
                BigDecimal gastoAtual = entry.getValue();
                BigDecimal gastoAnterior = gastosAnteriorPorCat.getOrDefault(categoria, BigDecimal.ZERO);

                // Só analisa se no mês anterior houve gasto relevante (> 0) para evitar distorções
                if (gastoAnterior.compareTo(BigDecimal.ZERO) > 0) {
                    // Calcula a diferença percentual
                    BigDecimal diferenca = gastoAtual.subtract(gastoAnterior);
                    BigDecimal percentualAumento = diferenca.divide(gastoAnterior, 2, RoundingMode.HALF_UP)
                                                           .multiply(BigDecimal.valueOf(100));

                    // Se o aumento foi igual ou superior a 30%, gera um insight analítico!
                    if (percentualAumento.compareTo(BigDecimal.valueOf(30)) >= 0) {
                        alertas.add(new AlertaResponse(
                            idContador++,
                            "AUMENTO_DESPESAS",
                            "Os seus gastos com " + categoria + " aumentaram " + percentualAumento + "% em relação ao período anterior.",
                            hoje,
                            "NAO_LIDO"
                        ));
                    }
                }
            }

        } catch (Exception e) {
            // Caso falte dados históricos ou ocorra erro na comparação, o sistema protege a execução
        }

        return alertas;
    }
}