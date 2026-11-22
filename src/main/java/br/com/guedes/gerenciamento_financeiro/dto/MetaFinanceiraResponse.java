package br.com.guedes.gerenciamento_financeiro.dto;

import java.math.BigDecimal;

public class MetaFinanceiraResponse {

    private Long idMeta;
    private String nome;
    private BigDecimal valorObjetivo;
    private BigDecimal valorAcumulado;
    private Double percentualRealizado;
    private BigDecimal valorRestante;
    private BigDecimal valorMensalNecessario;
    private String statusMeta;
    private BigDecimal valorExcedente;

    public MetaFinanceiraResponse(Long idMeta, String nome, BigDecimal valorObjetivo, BigDecimal valorAcumulado,
                           Double percentualRealizado, BigDecimal valorRestante, BigDecimal valorMensalNecessario,
                           String statusMeta, BigDecimal valorExcedente) {
        this.idMeta = idMeta;
        this.nome = nome;
        this.valorObjetivo = valorObjetivo;
        this.valorAcumulado = valorAcumulado;
        this.percentualRealizado = percentualRealizado;
        this.valorRestante = valorRestante;
        this.valorMensalNecessario = valorMensalNecessario;
        this.statusMeta = statusMeta;
        this.valorExcedente = valorExcedente;
    }

    public Long getIdMeta() { 
        return idMeta; 
        }

    public String getNome() {
         return nome; 
        }

    public BigDecimal getValorObjetivo() { 
        return valorObjetivo; 
        }

    public BigDecimal getValorAcumulado() { 
        return valorAcumulado; 
        }

    public Double getPercentualRealizado() { 
        return percentualRealizado; 
        }

    public BigDecimal getValorRestante() { 
        return valorRestante; 
        }

    public BigDecimal getValorMensalNecessario() { 
        return valorMensalNecessario; 
        }

    public String getStatusMeta() { 
        return statusMeta;  
        }

    public BigDecimal getValorExcedente() { 
        return valorExcedente; 
        }
}