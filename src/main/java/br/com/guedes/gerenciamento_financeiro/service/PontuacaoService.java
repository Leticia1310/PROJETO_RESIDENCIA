package br.com.guedes.gerenciamento_financeiro.service;

import br.com.guedes.gerenciamento_financeiro.dto.PontuacaoResponse;
import br.com.guedes.gerenciamento_financeiro.model.TipoTransacao;
import br.com.guedes.gerenciamento_financeiro.model.Transacao;
import br.com.guedes.gerenciamento_financeiro.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class PontuacaoService {

    private final TransacaoRepository transacaoRepository;

    public PontuacaoService(TransacaoRepository transacaoRepository) {
        this.transacaoRepository = transacaoRepository;
    }

    public PontuacaoResponse calcularPontuacao() {
        List<Transacao> transacoes = transacaoRepository.findAll();

        
        if (transacoes.isEmpty()) {
            return new PontuacaoResponse(50, "ATENCAO", LocalDate.now(), 
                "Ainda não há dados suficientes cadastrados para uma análise completa.");
        }

        BigDecimal totalReceitas = transacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.RECEITA)
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDespesas = transacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.DESPESA)
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        
        int pontosEconomia = 0;
        if (totalReceitas.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal saldo = totalReceitas.subtract(totalDespesas);
            BigDecimal taxaPoupanca = saldo.divide(totalReceitas, 4, RoundingMode.HALF_UP);
            
            if (taxaPoupanca.compareTo(new BigDecimal("0.20")) >= 0) {
                pontosEconomia = 40; 
            } else if (taxaPoupanca.compareTo(new BigDecimal("0.10")) >= 0) {
                pontosEconomia = 30; 
            } else if (taxaPoupanca.compareTo(BigDecimal.ZERO) > 0) {
                pontosEconomia = 20; 
            } else {
                pontosEconomia = 0; 
            }
        }

        int pontosControle = 40;
        if (totalReceitas.compareTo(BigDecimal.ZERO) > 0 && totalDespesas.compareTo(totalReceitas) > 0) {
            pontosControle = 0; 
        } else if (totalDespesas.compareTo(totalReceitas.multiply(new BigDecimal("0.8"))) > 0) {
            pontosControle = 20; 
        }

        
        int pontosConsistencia = transacoes.size() >= 5 ? 20 : 10;

        int pontuacaoFinal = pontosEconomia + pontosControle + pontosConsistencia;
        if (pontuacaoFinal > 100) pontuacaoFinal = 100;
        if (pontuacaoFinal < 0) pontuacaoFinal = 0;

        
        String classificacao;
        String mensagem;

        if (pontuacaoFinal <= 39) {
            classificacao = "CRITICA";
            mensagem = "Sua situação financeira exige atenção imediata. Suas despesas estão muito altas em relação às receitas.";
        } else if (pontuacaoFinal <= 59) {
            classificacao = "ATENCAO";
            mensagem = "Você está em zona de atenção. Tente poupar uma porcentagem maior da sua renda mensal.";
        } else if (pontuacaoFinal <= 79) {
            classificacao = "BOA";
            mensagem = "Parabéns! Sua saúde financeira está boa. Você mantém um bom controle entre ganhos e gastos.";
        } else {
            classificacao = "EXCELENTE";
            mensagem = "Excelente! Sua gestão financeira está impecável, com alto poder de retenção e equilíbrio.";
        }

        return new PontuacaoResponse(pontuacaoFinal, classificacao, LocalDate.now(), mensagem);
    }
}