package br.com.guedes.gerenciamento_financeiro.controller;

import br.com.guedes.gerenciamento_financeiro.dto.AlertaResponse;
import br.com.guedes.gerenciamento_financeiro.service.AlertaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/alertas-insights")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }
    // GET: http://localhost:8080/v1/alertas-insights
    @GetMapping
    public ResponseEntity<List<AlertaResponse>> consultarAlertas() {
        List<AlertaResponse> alertas = alertaService.gerarAlertasEInsights();
        return ResponseEntity.ok(alertas);
    }
}