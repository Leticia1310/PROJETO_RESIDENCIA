package br.com.guedes.gerenciamento_financeiro.dto;

import java.math.BigDecimal;
import java.util.List;

public class EvolucaoFinanceiraResponse {

    private List<ItemEvolucao> periodos;

    public EvolucaoFinanceiraResponse(List<ItemEvolucao> periodos) {
        this.periodos = periodos;
    }

    public static class ItemEvolucao {
        private String periodo;
        private BigDecimal receitas;
        private BigDecimal despesas;

        public ItemEvolucao(String periodo, BigDecimal receitas, BigDecimal despesas) {
            this.periodo = periodo;
            this.receitas = receitas;
            this.despesas = despesas;
        }

        public String getPeriodo() { return periodo; }
        public BigDecimal getReceitas() { return receitas; }
        public BigDecimal getDespesas() { return despesas; }
    }

    public List<ItemEvolucao> getPeriodos() { return periodos; }
}