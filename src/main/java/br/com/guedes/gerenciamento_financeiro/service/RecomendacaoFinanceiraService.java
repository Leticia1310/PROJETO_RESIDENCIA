package br.com.guedes.gerenciamento_financeiro.service;

import br.com.guedes.gerenciamento_financeiro.dto.RecomendacaoFinanceiraResponse;
import br.com.guedes.gerenciamento_financeiro.dto.RecomendacaoFinanceiraResponse.*;
import br.com.guedes.gerenciamento_financeiro.model.MetaFinanceira;
import br.com.guedes.gerenciamento_financeiro.model.TipoTransacao;
import br.com.guedes.gerenciamento_financeiro.model.Transacao;
import br.com.guedes.gerenciamento_financeiro.repository.MetaFinanceiraRepository;
import br.com.guedes.gerenciamento_financeiro.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RecomendacaoFinanceiraService {

    private final TransacaoRepository transacaoRepository;
    private final MetaFinanceiraRepository metaFinanceiraRepository;

    public RecomendacaoFinanceiraService(TransacaoRepository transacaoRepository,
                                         MetaFinanceiraRepository metaFinanceiraRepository) {
        this.transacaoRepository = transacaoRepository;
        this.metaFinanceiraRepository = metaFinanceiraRepository;
    }

    public RecomendacaoFinanceiraResponse gerarRecomendacoes() {
        LocalDate hoje = LocalDate.now();
        LocalDate inicioMesAtual = hoje.withDayOfMonth(1);
        LocalDate fimMesAtual = hoje.withDayOfMonth(hoje.lengthOfMonth());

        List<Transacao> todasTransacoes = transacaoRepository.findAll();
        List<MetaFinanceira> todasMetas = metaFinanceiraRepository.findAll();

        BigDecimal rendaMesAtual = todasTransacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.RECEITA)
                .filter(t -> !t.getData().isBefore(inicioMesAtual) && !t.getData().isAfter(fimMesAtual))
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (rendaMesAtual.compareTo(BigDecimal.ZERO) == 0) {
            rendaMesAtual = calcularMediaMensalPorTipo(todasTransacoes, TipoTransacao.RECEITA);
        }

        BigDecimal necessidades = rendaMesAtual.multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal desejos = rendaMesAtual.multiply(new BigDecimal("0.30")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal investimentosReserva = rendaMesAtual.multiply(new BigDecimal("0.20")).setScale(2, RoundingMode.HALF_UP);

        DistribuicaoRendaDto distribuicaoDto = new DistribuicaoRendaDto(
                rendaMesAtual, necessidades, desejos, investimentosReserva
        );

        BigDecimal mediaDespesaMensal = calcularMediaMensalPorTipo(todasTransacoes, TipoTransacao.DESPESA);
        BigDecimal valorReservaRecomendado = mediaDespesaMensal.multiply(BigDecimal.valueOf(6)).setScale(2, RoundingMode.HALF_UP);

        ReservaEmergenciaDto reservaDto = new ReservaEmergenciaDto(mediaDespesaMensal, valorReservaRecomendado);

        EvolucaoPatrimonioDto evolucaoDto = calcularEvolucaoPatrimonio(todasTransacoes, todasMetas, inicioMesAtual);

        List<ItemRecomendacaoDto> listaRecomendacoes = montarListaRecomendacoes(
                rendaMesAtual, mediaDespesaMensal, necessidades, investimentosReserva, valorReservaRecomendado, todasMetas
        );

        return new RecomendacaoFinanceiraResponse(
                distribuicaoDto,
                reservaDto,
                evolucaoDto,
                listaRecomendacoes
        );
    }

    private BigDecimal calcularMediaMensalPorTipo(List<Transacao> transacoes, TipoTransacao tipo) {
        List<Transacao> filtradas = transacoes.stream()
                .filter(t -> t.getTipo() == tipo)
                .toList();

        if (filtradas.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal somaTotal = filtradas.stream()
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Set<YearMonth> mesesDistintos = filtradas.stream()
                .map(t -> YearMonth.from(t.getData()))
                .collect(Collectors.toSet());

        int quantidadeMeses = Math.max(1, mesesDistintos.size());
        return somaTotal.divide(BigDecimal.valueOf(quantidadeMeses), 2, RoundingMode.HALF_UP);
    }

    private EvolucaoPatrimonioDto calcularEvolucaoPatrimonio(List<Transacao> transacoes,
                                                             List<MetaFinanceira> metas,
                                                             LocalDate inicioMesAtual) {
        BigDecimal totalEmMetas = metas.stream()
                .map(MetaFinanceira::getValorAcumulado) 
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal receitasAnteriores = transacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.RECEITA && t.getData().isBefore(inicioMesAtual))
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal despesasAnteriores = transacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.DESPESA && t.getData().isBefore(inicioMesAtual))
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal patrimonioAnterior = receitasAnteriores.subtract(despesasAnteriores);

        BigDecimal receitasTotais = transacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.RECEITA)
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal despesasTotais = transacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.DESPESA)
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal patrimonioAtual = receitasTotais.subtract(despesasTotais).add(totalEmMetas);
        BigDecimal variacaoAbsoluta = patrimonioAtual.subtract(patrimonioAnterior);

        BigDecimal variacaoPercentual = BigDecimal.ZERO;
        if (patrimonioAnterior.compareTo(BigDecimal.ZERO) > 0) {
            variacaoPercentual = variacaoAbsoluta
                    .divide(patrimonioAnterior, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return new EvolucaoPatrimonioDto(patrimonioAnterior, patrimonioAtual, variacaoAbsoluta, variacaoPercentual);
    }

    private List<ItemRecomendacaoDto> montarListaRecomendacoes(BigDecimal renda,
                                                               BigDecimal mediaDespesas,
                                                               BigDecimal tetoNecessidades,
                                                               BigDecimal valorInvestimentoMinimo,
                                                               BigDecimal reservaRecomendada,
                                                               List<MetaFinanceira> metas) {
        List<ItemRecomendacaoDto> recomendacoes = new ArrayList<>();

        if (renda.compareTo(BigDecimal.ZERO) <= 0) {
            recomendacoes.add(new ItemRecomendacaoDto(
                    "CADASTRO_RENDA",
                    "Registre suas receitas mensais para que o sistema calcule a distribuição ideal 50/30/20."
            ));
            return recomendacoes;
        }

        boolean possuiMetaReserva = metas.stream()
                .anyMatch(m -> m.getNome() != null && m.getNome().toLowerCase().contains("reserva"));

        if (!possuiMetaReserva && reservaRecomendada.compareTo(BigDecimal.ZERO) > 0) {
            recomendacoes.add(new ItemRecomendacaoDto(
                    "RESERVA_EMERGENCIA",
                    "Destinação de recursos para formação da reserva de emergência. Sugerimos criar uma meta de R$ " + reservaRecomendada + " (equivalente a 6 meses de despesas)."
            ));
        } else if (possuiMetaReserva) {
            recomendacoes.add(new ItemRecomendacaoDto(
                    "MANUTENCAO_RESERVA",
                    "Continue realizando aportes mensais na sua meta de Reserva de Emergência até atingir o valor ideal de R$ " + reservaRecomendada + "."
            ));
        }

        recomendacoes.add(new ItemRecomendacaoDto(
                "INVESTIMENTO_MINIMO",
                "Separe pelo menos R$ " + valorInvestimentoMinimo + " por mês (20% da sua renda líquida) para investimentos e construção de patrimônio."
        ));

        BigDecimal limiteGastosTotais = renda.multiply(new BigDecimal("0.80")); 
        if (mediaDespesas.compareTo(limiteGastosTotais) > 0) {
            recomendacoes.add(new ItemRecomendacaoDto(
                    "CONTROLE_DESPESAS",
                    "Sua média de despesas (R$ " + mediaDespesas + ") ultrapassa 80% da sua renda. Revise gastos não essenciais para preservar sua capacidade de poupança."
            ));
        }

        if (metas.isEmpty()) {
            recomendacoes.add(new ItemRecomendacaoDto(
                    "SUGESTAO_META",
                    "Você ainda não possui metas financeiras cadastradas. Crie objetivos de curto ou longo prazo para direcionar seus R$ " + valorInvestimentoMinimo + " mensais."
            ));
        }

        return recomendacoes;
    }
}