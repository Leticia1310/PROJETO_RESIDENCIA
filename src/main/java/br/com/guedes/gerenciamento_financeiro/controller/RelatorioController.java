package br.com.guedes.gerenciamento_financeiro.controller;

import br.com.guedes.gerenciamento_financeiro.dto.RelatorioResponse;
import br.com.guedes.gerenciamento_financeiro.service.RelatorioFinanceiroService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/v1/relatorios")
public class RelatorioController {

    private final RelatorioFinanceiroService relatorioFinanceiroService;

    public RelatorioController(RelatorioFinanceiroService relatorioFinanceiroService) {
        this.relatorioFinanceiroService = relatorioFinanceiroService;
    }

    @GetMapping
    public ResponseEntity<RelatorioResponse> gerarRelatorio(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        
        RelatorioResponse relatorio = relatorioFinanceiroService.gerarRelatorio(inicio, fim);
        return ResponseEntity.ok(relatorio);
    }
}