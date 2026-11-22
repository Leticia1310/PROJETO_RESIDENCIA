package br.com.guedes.gerenciamento_financeiro.service;

import br.com.guedes.gerenciamento_financeiro.dto.DistribuicaoGastosResponse;
import br.com.guedes.gerenciamento_financeiro.dto.EvolucaoFinanceiraResponse;
import br.com.guedes.gerenciamento_financeiro.dto.SituacaoFinanceiraResponse;
import br.com.guedes.gerenciamento_financeiro.model.TipoTransacao;
import br.com.guedes.gerenciamento_financeiro.model.Transacao;
import br.com.guedes.gerenciamento_financeiro.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnaliseFinanceiraService {

    private final TransacaoRepository transacaoRepository;

    public AnaliseFinanceiraService(TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    // 1. SITUAÇÃO FINANCEIRA
    public SituacaoFinanceiraResponse calcularSituacaoFinanceira(LocalDate inicio, LocalDate fim) {
        
        List<Transacao> transacoes = transacaoRepository.findByDataBetween(inicio, fim);

        BigDecimal totalReceitas = BigDecimal.ZERO;
        BigDecimal totalDespesas = BigDecimal.ZERO;

        for (Transacao t : transacoes) {
            if (t.getTipo() == TipoTransacao.RECEITA) {
                totalReceitas = totalReceitas.add(t.getValor());
            } else if (t.getTipo() == TipoTransacao.DESPESA) {
                totalDespesas = totalDespesas.add(t.getValor());
            }
        }

        BigDecimal saldoDisponivel = totalReceitas.subtract(totalDespesas);
        
        
        BigDecimal economiaAcumulada = saldoDisponivel.compareTo(BigDecimal.ZERO) > 0 ? saldoDisponivel : BigDecimal.ZERO;

        
        Double percentualComprometimento = 0.0;
        if (totalReceitas.compareTo(BigDecimal.ZERO) > 0) {
            percentualComprometimento = totalDespesas
                    .divide(totalReceitas, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        }

        return new SituacaoFinanceiraResponse(inicio, fim, totalReceitas, totalDespesas, saldoDisponivel, 
                                                economiaAcumulada, percentualComprometimento);
    }

    // 2. DISTRIBUIÇÃO DE GASTOS POR CATEGORIA
    public DistribuicaoGastosResponse calcularDistribuicaoGastos(LocalDate inicio, LocalDate fim) {
        List<Transacao> transacoes = transacaoRepository.findByDataBetween(inicio, fim);
        
        Map<String, BigDecimal> mapaCategorias = new HashMap<>();

        for (Transacao t : transacoes) {
            
            if (t.getTipo() == TipoTransacao.DESPESA) {
                String nomeCategoria = (t.getCategoria() != null) ? t.getCategoria().getNome() : "Sem Categoria";
                BigDecimal valorAtual = mapaCategorias.getOrDefault(nomeCategoria, BigDecimal.ZERO);
                mapaCategorias.put(nomeCategoria, valorAtual.add(t.getValor()));
            }
        }

        
        List<DistribuicaoGastosResponse.ItemDistribuicao> itens = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : mapaCategorias.entrySet()) {
            itens.add(new DistribuicaoGastosResponse.ItemDistribuicao(entry.getKey(), entry.getValue()));
        }

        return new DistribuicaoGastosResponse(itens);
    }

    // 3. EVOLUÇÃO FINANCEIRA (Exemplo agrupado por Mês/Ano)
    public EvolucaoFinanceiraResponse calcularEvolucaoFinanceira() {
        List<Transacao> transacoes = transacaoRepository.findAll();
        Map<String, Map<TipoTransacao, BigDecimal>> evolucaoMap = new HashMap<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (Transacao t : transacoes) {
            String periodoKey = t.getData().format(formatter); 
            
            evolucaoMap.putIfAbsent(periodoKey, new HashMap<>());
            Map<TipoTransacao, BigDecimal> valoresTipo = evolucaoMap.get(periodoKey);

            BigDecimal valorAtual = valoresTipo.getOrDefault(t.getTipo(), BigDecimal.ZERO);
            valoresTipo.put(t.getTipo(), valorAtual.add(t.getValor()));
        }

        List<EvolucaoFinanceiraResponse.ItemEvolucao> itensEvolucao = new ArrayList<>();
        for (Map.Entry<String, Map<TipoTransacao, BigDecimal>> entry : evolucaoMap.entrySet()) {
            String periodo = entry.getKey();
            BigDecimal receitas = entry.getValue().getOrDefault(TipoTransacao.RECEITA, BigDecimal.ZERO);
            BigDecimal despesas = entry.getValue().getOrDefault(TipoTransacao.DESPESA, BigDecimal.ZERO);

            itensEvolucao.add(new EvolucaoFinanceiraResponse.ItemEvolucao(periodo, receitas, despesas));
        }

        return new EvolucaoFinanceiraResponse(itensEvolucao);
    }
}