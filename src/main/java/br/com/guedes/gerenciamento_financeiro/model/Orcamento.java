package br.com.guedes.gerenciamento_financeiro.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "orcamentos")
public class Orcamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String mesAno; 
    @Column(nullable = false)
    private BigDecimal valorLimite;

    
    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    public Orcamento() {}

    public Orcamento(String mesAno, BigDecimal valorLimite, Categoria categoria) {
        this.mesAno = mesAno;
        this.valorLimite = valorLimite;
        this.categoria = categoria;
    }

   
    public Long getId() {
        return id; 
    }
    public void setId(Long id) { 
        this.id = id; 
    }

    public String getMesAno() { 
        return mesAno; 
    }

    public void setMesAno(String mesAno) {
        this.mesAno = mesAno; 
        }

    public BigDecimal getValorLimite() { 
        return valorLimite; 
    }

    public void setValorLimite(BigDecimal valorLimite) {
        this.valorLimite = valorLimite; 
        }

    public Categoria getCategoria() { 
        return categoria; 
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria; 
        }
}