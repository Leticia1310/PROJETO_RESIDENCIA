package br.com.guedes.gerenciamento_financeiro.controller;

import br.com.guedes.gerenciamento_financeiro.dto.PontuacaoResponse;
import br.com.guedes.gerenciamento_financeiro.service.PontuacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/pontuacao")
public class PontuacaoController {

    private final PontuacaoService pontuacaoService;

    public PontuacaoController(PontuacaoService saudeFinanceiraService) {
        this.pontuacaoService = saudeFinanceiraService;
    }

    @GetMapping
    public ResponseEntity<PontuacaoResponse> consultarSaudeFinanceira() {
        PontuacaoResponse resultado = pontuacaoService.calcularPontuacao();
        return ResponseEntity.ok(resultado);
    }

    @PutMapping("/recalcular")
    public ResponseEntity<PontuacaoResponse> recalcularSaudeFinanceira() {
    
        PontuacaoResponse resultado = pontuacaoService.calcularPontuacao();
        return ResponseEntity.ok(resultado);
    }
}