package br.com.guedes.gerenciamento_financeiro.service;

import br.com.guedes.gerenciamento_financeiro.dto.MetaFinanceiraResponse;
import br.com.guedes.gerenciamento_financeiro.model.MetaFinanceira;
import br.com.guedes.gerenciamento_financeiro.repository.MetaFinanceiraRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class MetaFinanceiraService {

    private final MetaFinanceiraRepository metaFinanceiraRepository;

    public MetaFinanceiraService(MetaFinanceiraRepository metaFinanceiraRepository) {
        this.metaFinanceiraRepository = metaFinanceiraRepository;
    }


    public MetaFinanceira salvar(MetaFinanceira meta) {
        return metaFinanceiraRepository.save(meta);
    }


    public MetaFinanceira atualizar(Long id, MetaFinanceira metaAtualizada) {
        MetaFinanceira metaExistente = metaFinanceiraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meta financeira não encontrada com o ID: " + id));

       
        metaExistente.setNome(metaAtualizada.getNome());
        metaExistente.setValorObjetivo(metaAtualizada.getValorObjetivo());
        metaExistente.setDataDesejada(metaAtualizada.getDataDesejada());
        
        if (metaAtualizada.getValorAcumulado() != null) {
            metaExistente.setValorAcumulado(metaAtualizada.getValorAcumulado());
        }


        return metaFinanceiraRepository.save(metaExistente);
    }

    public MetaFinanceira depositar(Long id, BigDecimal valorDeposito) {
    MetaFinanceira meta = metaFinanceiraRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Meta financeira não encontrada com o ID: " + id));

    if (valorDeposito == null || valorDeposito.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException("O valor do depósito deve ser maior que zero.");
    }

    BigDecimal totalAtualizado = meta.getValorAcumulado().add(valorDeposito);
    meta.setValorAcumulado(totalAtualizado);

    return metaFinanceiraRepository.save(meta);
}

    public void deletar(Long id) {
        if (!metaFinanceiraRepository.existsById(id)) {
            throw new RuntimeException("Meta financeira não encontrada com o ID: " + id);
        }
        metaFinanceiraRepository.deleteById(id);
    }

    public List<MetaFinanceiraResponse> listarComProgresso() {
        List<MetaFinanceira> metas = metaFinanceiraRepository.findAll();
        List<MetaFinanceiraResponse> resposta = new ArrayList<>();

        LocalDate hoje = LocalDate.now();

        for (MetaFinanceira meta : metas) {
            BigDecimal valorObjetivo = meta.getValorObjetivo();
            BigDecimal valorAcumulado = meta.getValorAcumulado();

            BigDecimal valorRestante = BigDecimal.ZERO;
            BigDecimal valorExcedente = BigDecimal.ZERO;
            String status;

            
            if (valorAcumulado.compareTo(valorObjetivo) >= 0) {
                status = "CONCLUÍDA / SUPERADA";
                valorRestante = BigDecimal.ZERO;
                valorExcedente = valorAcumulado.subtract(valorObjetivo);
            } else {
                status = "EM ANDAMENTO";
                valorRestante = valorObjetivo.subtract(valorAcumulado);
            }

            
            Double percentualRealizado = 0.0;
            if (valorObjetivo.compareTo(BigDecimal.ZERO) > 0) {
                percentualRealizado = valorAcumulado
                        .divide(valorObjetivo, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .doubleValue();
            }

         
            BigDecimal valorMensalNecessario = BigDecimal.ZERO;
            if (valorRestante.compareTo(BigDecimal.ZERO) > 0) {
                long mesesRestantes = ChronoUnit.MONTHS.between(hoje, meta.getDataDesejada());
                if (mesesRestantes <= 0) {
                    mesesRestantes = 1; 
                }

                valorMensalNecessario = valorRestante
                        .divide(BigDecimal.valueOf(mesesRestantes), 2, RoundingMode.HALF_UP);
            }

        
            resposta.add(new MetaFinanceiraResponse(
                meta.getId(),
                meta.getNome(),
                valorObjetivo,
                valorAcumulado,
                percentualRealizado,
                valorRestante,
                valorMensalNecessario,
                status,
                valorExcedente
            ));
        }

        return resposta;
    }
}
