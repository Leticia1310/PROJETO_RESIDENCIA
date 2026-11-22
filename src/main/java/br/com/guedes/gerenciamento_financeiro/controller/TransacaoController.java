package br.com.guedes.gerenciamento_financeiro.controller;

import br.com.guedes.gerenciamento_financeiro.dto.TransacaoRequest;
import br.com.guedes.gerenciamento_financeiro.dto.TransacaoResponse;
import br.com.guedes.gerenciamento_financeiro.service.TransacaoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/v1/transacoes")
public class TransacaoController {

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @PostMapping
    public ResponseEntity<TransacaoResponse> criarTransacao(@Valid @RequestBody TransacaoRequest request) {
        TransacaoResponse response = transacaoService.criarTransacao(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TransacaoResponse>> consultarHistorico(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return ResponseEntity.ok(transacaoService.consultarHistorico(dataInicio, dataFim));
    }


    @PutMapping("/{id}")
    public ResponseEntity<TransacaoResponse> editarTransacao(@PathVariable Long id, @Valid @RequestBody TransacaoRequest request) {
        return ResponseEntity.ok(transacaoService.editarTransacao(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirTransacao(@PathVariable Long id) {
        transacaoService.excluirTransacaoSoft(id);
        return ResponseEntity.noContent().build();
    }
}