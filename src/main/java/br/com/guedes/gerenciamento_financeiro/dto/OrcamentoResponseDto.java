package br.com.guedes.gerenciamento_financeiro.dto;

import java.math.BigDecimal;

public class OrcamentoResponseDto {

    private Long id;
    private String mesAno;
    private String nomeCategoria;
    private BigDecimal valorLimite;
    private BigDecimal valorGasto;
    private BigDecimal valorRestante;
    private Double percentualUtilizado;
    private String statusConsumo;

    public OrcamentoResponseDto(Long id, String mesAno, String nomeCategoria, BigDecimal valorLimite, 
                                BigDecimal valorGasto, BigDecimal valorRestante, Double percentualUtilizado, String statusConsumo) {

        this.id = id;
        this.mesAno = mesAno;
        this.nomeCategoria = nomeCategoria;
        this.valorLimite = valorLimite;
        this.valorGasto = valorGasto;
        this.valorRestante = valorRestante;
        this.percentualUtilizado = percentualUtilizado;
        this.statusConsumo = statusConsumo;
    }

   
    public Long getId() { 
        return id; 
    }
    public String getMesAno() {
         return mesAno; 
        }
    public String getNomeCategoria() { 
        return nomeCategoria; 
        }
    public BigDecimal getValorLimite() {
         return valorLimite; 
        }
    public BigDecimal getValorGasto() { 
        return valorGasto; 
        }
    public BigDecimal getValorRestante() {
         return valorRestante;
        }
    public Double getPercentualUtilizado() { 
        return percentualUtilizado; 
        }
    public String getStatusConsumo() {
        return statusConsumo;
        }
    }
