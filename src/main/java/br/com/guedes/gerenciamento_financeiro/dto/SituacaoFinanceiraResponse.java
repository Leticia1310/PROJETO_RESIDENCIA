package br.com.guedes.gerenciamento_financeiro.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SituacaoFinanceiraResponse {

    private PeriodoDTO periodo;
    private BigDecimal totalReceitas;
    private BigDecimal totalDespesas;
    private BigDecimal saldoDisponivel;
    private BigDecimal economiaAcumulada;
    private Double percentualComprometimentoRenda;

    public SituacaoFinanceiraResponse(LocalDate inicio, LocalDate fim, BigDecimal totalReceitas, BigDecimal totalDespesas, BigDecimal saldoDisponivel, BigDecimal economiaAcumulada, Double percentualComprometimentoRenda) {
        this.periodo = new PeriodoDTO(inicio, fim);
        this.totalReceitas = totalReceitas;
        this.totalDespesas = totalDespesas;
        this.saldoDisponivel = saldoDisponivel;
        this.economiaAcumulada = economiaAcumulada;
        this.percentualComprometimentoRenda = percentualComprometimentoRenda;
    }

    public static class PeriodoDTO {
        private LocalDate inicio;
        private LocalDate fim;

        public PeriodoDTO(LocalDate inicio, LocalDate fim) {
            this.inicio = inicio;
            this.fim = fim;
        }

        public LocalDate getInicio() { return inicio; }
        public LocalDate getFim() { return fim; }
    }

    public PeriodoDTO getPeriodo() { return periodo; }
    public BigDecimal getTotalReceitas() { return totalReceitas; }
    public BigDecimal getTotalDespesas() { return totalDespesas; }
    public BigDecimal getSaldoDisponivel() { return saldoDisponivel; }
    public BigDecimal getEconomiaAcumulada() { return economiaAcumulada; }
    public Double getPercentualComprometimentoRenda() { return percentualComprometimentoRenda; }
}