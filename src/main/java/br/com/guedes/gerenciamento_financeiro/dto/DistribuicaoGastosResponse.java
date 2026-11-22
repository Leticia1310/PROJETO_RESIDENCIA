package br.com.guedes.gerenciamento_financeiro.dto;

import java.math.BigDecimal;
import java.util.List;

public class DistribuicaoGastosResponse {

    private List<ItemDistribuicao> categorias;

    public DistribuicaoGastosResponse(List<ItemDistribuicao> categorias) {
        this.categorias = categorias;
    }

    public static class ItemDistribuicao {
        private String categoria;
        private BigDecimal total;

        public ItemDistribuicao(String categoria, BigDecimal total) {
            this.categoria = categoria;
            this.total = total;
        }

        public String getCategoria() { return categoria; }
        public BigDecimal getTotal() { return total; }
    }

    public List<ItemDistribuicao> getCategorias() { return categorias; }
}