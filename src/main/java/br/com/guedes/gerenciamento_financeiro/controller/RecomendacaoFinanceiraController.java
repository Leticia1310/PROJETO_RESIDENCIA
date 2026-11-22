package br.com.guedes.gerenciamento_financeiro.controller;

import br.com.guedes.gerenciamento_financeiro.dto.RecomendacaoFinanceiraResponse;
import br.com.guedes.gerenciamento_financeiro.service.RecomendacaoFinanceiraService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/recomendacoes-financeiras")
public class RecomendacaoFinanceiraController {

    private final RecomendacaoFinanceiraService recomendacaoService;

    public RecomendacaoFinanceiraController(RecomendacaoFinanceiraService recomendacaoService) {
        this.recomendacaoService = recomendacaoService;
    }

    @GetMapping
    public ResponseEntity<RecomendacaoFinanceiraResponse> gerarRecomendacoes() {
        return ResponseEntity.ok(recomendacaoService.gerarRecomendacoes());
    }
}