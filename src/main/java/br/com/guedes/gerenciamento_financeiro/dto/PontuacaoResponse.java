package br.com.guedes.gerenciamento_financeiro.dto;

import java.time.LocalDate;

public class PontuacaoResponse {

    private int pontuacao;
    private String classificacao; // CRITICA, ATENCAO, BOA, EXCELENTE
    private LocalDate dataCalculo;
    private String mensagemAnalise; // Opcional: Um feedback descritivo baseado na pontuação

    public PontuacaoResponse(int pontuacao, String classificacao, LocalDate dataCalculo, String mensagemAnalise) {
        this.pontuacao = pontuacao;
        this.classificacao = classificacao;
        this.dataCalculo = dataCalculo;
        this.mensagemAnalise = mensagemAnalise;
    }

    // Getters
    public int getPontuacao() { return pontuacao; }
    public String getClassificacao() { return classificacao; }
    public LocalDate getDataCalculo() { return dataCalculo; }
    public String getMensagemAnalise() { return mensagemAnalise; }
}