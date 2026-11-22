package br.com.guedes.gerenciamento_financeiro.controller;

import br.com.guedes.gerenciamento_financeiro.dto.MetaFinanceiraResponse;
import br.com.guedes.gerenciamento_financeiro.model.MetaFinanceira;
import br.com.guedes.gerenciamento_financeiro.service.MetaFinanceiraService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/v1/metas")
public class MetaFinanceiraController {

    private final MetaFinanceiraService metaFinanceiraService;

    public MetaFinanceiraController(MetaFinanceiraService metaFinanceiraService) {
        this.metaFinanceiraService = metaFinanceiraService;
    }

    // 1. Cadastrar uma nova meta
    // POST: http://localhost:8080/v1/metas
    @PostMapping
    public ResponseEntity<MetaFinanceira> criarMeta(@RequestBody MetaFinanceira meta) {
        MetaFinanceira novaMeta = metaFinanceiraService.salvar(meta);
        return ResponseEntity.ok(novaMeta);
    }

    // 2. Listar todas as metas com o progresso calculado (percentual, restante e valor mensal necessário)
    // GET: http://localhost:8080/v1/metas
    @GetMapping
    public ResponseEntity<List<MetaFinanceiraResponse>> listarMetasComProgresso() {
        List<MetaFinanceiraResponse> metas = metaFinanceiraService.listarComProgresso();
        return ResponseEntity.ok(metas);
    }

    // 3. Atualizar uma meta existente (ex: atualizar o valor acumulado ou prazo)
    // PUT: http://localhost:8080/v1/metas/{id}
    @PutMapping("/{id}")
    public ResponseEntity<MetaFinanceira> atualizarMeta(@PathVariable Long id, @RequestBody MetaFinanceira metaAtualizada) {
        // Garantimos que a meta existe antes de atualizar (ou tratamos no service)
        metaAtualizada.setId(id);
        MetaFinanceira metaSalva = metaFinanceiraService.salvar(metaAtualizada);
        return ResponseEntity.ok(metaSalva);
    }

    // PATCH: http://localhost:8080/v1/metas/{id}/depositar
    @PatchMapping("/{id}/depositar")
    public ResponseEntity<MetaFinanceira> depositarNaMeta(@PathVariable Long id, @RequestBody BigDecimal valorDeposito) {
    MetaFinanceira metaAtualizada = metaFinanceiraService.depositar(id, valorDeposito);
    return ResponseEntity.ok(metaAtualizada);
    }

    // 4. Excluir uma meta caso o cliente não queira mais
    // DELETE: http://localhost:8080/v1/metas/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarMeta(@PathVariable Long id) {
        // Precisamos criar um método no service para remover pelo ID, ou chamar o repository diretamente
        metaFinanceiraService.deletar(id);
        return ResponseEntity.noContent().build(); // Retorna 204 No Content indicando sucesso sem corpo
    }
}