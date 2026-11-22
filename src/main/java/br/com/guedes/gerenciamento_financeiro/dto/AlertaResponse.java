package br.com.guedes.gerenciamento_financeiro.dto;

import java.time.LocalDate;

public class AlertaResponse {

    private Long idAlerta;
    private String tipo;      
    private String mensagem;
    private LocalDate data;
    private String status;    

    public AlertaResponse(Long idAlerta, String tipo, String mensagem, LocalDate data, String status) {
        this.idAlerta = idAlerta;
        this.tipo = tipo;
        this.mensagem = mensagem;
        this.data = data;
        this.status = status;
    }

    public Long getIdAlerta() { return idAlerta; }
    public String getTipo() { return tipo; }
    public String getMensagem() { return mensagem; }
    public LocalDate getData() { return data; }
    public String getStatus() { return status; }
}