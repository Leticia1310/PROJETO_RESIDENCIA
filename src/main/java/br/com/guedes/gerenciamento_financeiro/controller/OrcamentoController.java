package br.com.guedes.gerenciamento_financeiro.controller;

import br.com.guedes.gerenciamento_financeiro.dto.OrcamentoResponseDto;
import br.com.guedes.gerenciamento_financeiro.model.Orcamento;
import br.com.guedes.gerenciamento_financeiro.service.OrcamentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/v1/orcamentos")
public class OrcamentoController {

    private final OrcamentoService orcamentoService;

    public OrcamentoController(OrcamentoService orcamentoService) {
        this.orcamentoService = orcamentoService;
    }
    
    @PostMapping
    public ResponseEntity<Orcamento> criarOrcamento(@RequestBody Orcamento orcamento) {
        Orcamento novoOrcamento = orcamentoService.salvar(orcamento);
        return ResponseEntity.ok(novoOrcamento);
    }


   
    @GetMapping("/{mesAno}")
    public ResponseEntity<List<OrcamentoResponseDto>> listarOrcamentosDoMes(@PathVariable String mesAno) {
        List<OrcamentoResponseDto> relatorio = orcamentoService.calcularOrcamentosDoMes(mesAno);
        return ResponseEntity.ok(relatorio);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Orcamento> atualizarOrcamento(
        @PathVariable Long id,
        @RequestBody Orcamento orcamento) {
    Orcamento atualizado = orcamentoService.atualizar(id, orcamento);
    return ResponseEntity.ok(atualizado);
}

    @DeleteMapping ("/{id}")
    public ResponseEntity<Void> deletarOrcamento(@PathVariable Long id) {
        orcamentoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}