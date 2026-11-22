package br.com.guedes.gerenciamento_financeiro.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "metasFinanceiras")
public class MetaFinanceira {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private BigDecimal valorObjetivo;

    @Column(nullable = false)
    private LocalDate dataDesejada;

    @Column(nullable = false)
    private BigDecimal valorAcumulado = BigDecimal.ZERO; // Começa com 0 por padrão se não enviado

    public MetaFinanceira() {}

    public Long getId() { 
        return id; 
    }
    public void setId(Long id) {
        this.id = id; 
    }

    public String getNome() { 
        return nome; 
    }

    public void setNome(String nome) { 
        this.nome = nome; 
    }

    public BigDecimal getValorObjetivo() { 
        return valorObjetivo; 
    }
    public void setValorObjetivo(BigDecimal valorObjetivo) { 
        this.valorObjetivo = valorObjetivo; 
    }

    public LocalDate getDataDesejada() { 
        return dataDesejada; 
    }
    public void setDataDesejada(LocalDate dataDesejada) { 
        this.dataDesejada = dataDesejada; 
    }

    public BigDecimal getValorAcumulado() { 
        return valorAcumulado; 
    }
    public void setValorAcumulado(BigDecimal valorAcumulado) { 
        this.valorAcumulado = valorAcumulado != null ? valorAcumulado : BigDecimal.ZERO; 
    }
}