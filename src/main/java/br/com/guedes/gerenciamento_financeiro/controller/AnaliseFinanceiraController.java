package br.com.guedes.gerenciamento_financeiro.controller;

import br.com.guedes.gerenciamento_financeiro.dto.DistribuicaoGastosResponse;
import br.com.guedes.gerenciamento_financeiro.dto.EvolucaoFinanceiraResponse;
import br.com.guedes.gerenciamento_financeiro.dto.SituacaoFinanceiraResponse;
import br.com.guedes.gerenciamento_financeiro.service.AnaliseFinanceiraService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/v1/analises")
public class AnaliseFinanceiraController {

    private final AnaliseFinanceiraService analiseFinanceiraService;

    public AnaliseFinanceiraController(AnaliseFinanceiraService analiseFinanceiraService) {
        this.analiseFinanceiraService = analiseFinanceiraService;
    }

    // Exemplo de URL no Postman: /v1/analises/situacao?inicio=2026-01-01&fim=2026-10-31
    @GetMapping("/situacao")
    public ResponseEntity<SituacaoFinanceiraResponse> obterSituacaoFinanceira(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        
        SituacaoFinanceiraResponse response = analiseFinanceiraService.calcularSituacaoFinanceira(inicio, fim);
        return ResponseEntity.ok(response);
    }

    // Exemplo de URL no Postman: /v1/analises/distribuicao?inicio=2026-01-01&fim=2026-10-31
    @GetMapping("/distribuicao")
    public ResponseEntity<DistribuicaoGastosResponse> obterDistribuicaoGastos(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        
        DistribuicaoGastosResponse response = analiseFinanceiraService.calcularDistribuicaoGastos(inicio, fim);
        return ResponseEntity.ok(response);
    }

    // Exemplo de URL no Postman: /v1/analises/evolucao
    @GetMapping("/evolucao")
    public ResponseEntity<EvolucaoFinanceiraResponse> obterEvolucaoFinanceira() {
        EvolucaoFinanceiraResponse response = analiseFinanceiraService.calcularEvolucaoFinanceira();
        return ResponseEntity.ok(response);
    }
}