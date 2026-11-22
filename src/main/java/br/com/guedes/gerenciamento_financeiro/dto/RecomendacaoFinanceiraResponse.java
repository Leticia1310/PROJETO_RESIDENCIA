package br.com.guedes.gerenciamento_financeiro.dto;

import java.math.BigDecimal;
import java.util.List;

public class RecomendacaoFinanceiraResponse {

    private DistribuicaoRendaDto distribuicaoRenda;
    private ReservaEmergenciaDto reservaEmergencia;
    private EvolucaoPatrimonioDto evolucaoPatrimonio; // Atende ao card "Calcular evolução financeira"
    private List<ItemRecomendacaoDto> recomendacoes;

    public RecomendacaoFinanceiraResponse(
            DistribuicaoRendaDto distribuicaoRenda,
            ReservaEmergenciaDto reservaEmergencia,
            EvolucaoPatrimonioDto evolucaoPatrimonio,
            List<ItemRecomendacaoDto> recomendacoes) {
        this.distribuicaoRenda = distribuicaoRenda;
        this.reservaEmergencia = reservaEmergencia;
        this.evolucaoPatrimonio = evolucaoPatrimonio;
        this.recomendacoes = recomendacoes;
    }

    // Getters
    public DistribuicaoRendaDto getDistribuicaoRenda() { return distribuicaoRenda; }
    public ReservaEmergenciaDto getReservaEmergencia() { return reservaEmergencia; }
    public EvolucaoPatrimonioDto getEvolucaoPatrimonio() { return evolucaoPatrimonio; }
    public List<ItemRecomendacaoDto> getRecomendacoes() { return recomendacoes; }

    // --- Sub-DTOs internos para manter a organização limpa ---

    public static class DistribuicaoRendaDto {
        private BigDecimal rendaBaseConsiderada;
        private BigDecimal necessidades;        // 50%
        private BigDecimal desejos;             // 30%
        private BigDecimal investimentosReserva;// 20%

        public DistribuicaoRendaDto(BigDecimal rendaBaseConsiderada, BigDecimal necessidades, BigDecimal desejos, BigDecimal investimentosReserva) {
            this.rendaBaseConsiderada = rendaBaseConsiderada;
            this.necessidades = necessidades;
            this.desejos = desejos;
            this.investimentosReserva = investimentosReserva;
        }

        public BigDecimal getRendaBaseConsiderada() { return rendaBaseConsiderada; }
        public BigDecimal getNecessidades() { return necessidades; }
        public BigDecimal getDesejos() { return desejos; }
        public BigDecimal getInvestimentosReserva() { return investimentosReserva; }
    }

    public static class ReservaEmergenciaDto {
        private BigDecimal mediaDespesaMensal;
        private BigDecimal valorRecomendado; // 6x a média das despesas

        public ReservaEmergenciaDto(BigDecimal mediaDespesaMensal, BigDecimal valorRecomendado) {
            this.mediaDespesaMensal = mediaDespesaMensal;
            this.valorRecomendado = valorRecomendado;
        }

        public BigDecimal getMediaDespesaMensal() { return mediaDespesaMensal; }
        public BigDecimal getValorRecomendado() { return valorRecomendado; }
    }

    public static class EvolucaoPatrimonioDto {
        private BigDecimal patrimonioPeriodoAnterior;
        private BigDecimal patrimonioPeriodoAtual;
        private BigDecimal variacaoAbsoluta;
        private BigDecimal variacaoPercentual;

        public EvolucaoPatrimonioDto(BigDecimal patrimonioPeriodoAnterior, BigDecimal patrimonioPeriodoAtual, BigDecimal variacaoAbsoluta, BigDecimal variacaoPercentual) {
            this.patrimonioPeriodoAnterior = patrimonioPeriodoAnterior;
            this.patrimonioPeriodoAtual = patrimonioPeriodoAtual;
            this.variacaoAbsoluta = variacaoAbsoluta;
            this.variacaoPercentual = variacaoPercentual;
        }

        public BigDecimal getPatrimonioPeriodoAnterior() { return patrimonioPeriodoAnterior; }
        public BigDecimal getPatrimonioPeriodoAtual() { return patrimonioPeriodoAtual; }
        public BigDecimal getVariacaoAbsoluta() { return variacaoAbsoluta; }
        public BigDecimal getVariacaoPercentual() { return variacaoPercentual; }
    }

    public static class ItemRecomendacaoDto {
        private String tipo;
        private String descricao;

        public ItemRecomendacaoDto(String tipo, String descricao) {
            this.tipo = tipo;
            this.descricao = descricao;
        }

        public String getTipo() { return tipo; }
        public String getDescricao() { return descricao; }
    }
}