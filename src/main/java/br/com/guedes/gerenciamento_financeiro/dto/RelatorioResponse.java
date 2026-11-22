package br.com.guedes.gerenciamento_financeiro.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public class RelatorioResponse {

    private LocalDate periodoInicio;
    private LocalDate periodoFim;
    private BigDecimal totalReceitas;
    private BigDecimal totalDespesas;
    private BigDecimal saldo;
    private Map<String, String> distribuicaoPorCategoria; // Alterado de BigDecimal para String para receber o valor e a porcentagem formatados
    private String statusFinanceiro;

    public RelatorioResponse(LocalDate periodoInicio, LocalDate periodoFim, BigDecimal totalReceitas, 
                                       BigDecimal totalDespesas, BigDecimal saldo, 
                                       Map<String, String> distribuicaoPorCategoria, String statusFinanceiro) {
        this.periodoInicio = periodoInicio;
        this.periodoFim = periodoFim;
        this.totalReceitas = totalReceitas;
        this.totalDespesas = totalDespesas;
        this.saldo = saldo;
        this.distribuicaoPorCategoria = distribuicaoPorCategoria;
        this.statusFinanceiro = statusFinanceiro;
    }

    // Getters
    public LocalDate getPeriodoInicio() { return periodoInicio; }
    public LocalDate getPeriodoFim() { return periodoFim; }
    public BigDecimal getTotalReceitas() { return totalReceitas; }
    public BigDecimal getTotalDespesas() { return totalDespesas; }
    public BigDecimal getSaldo() { return saldo; }
    public Map<String, String> getDistribuicaoPorCategoria() { return distribuicaoPorCategoria; }
    public String getStatusFinanceiro() { return statusFinanceiro; }
}