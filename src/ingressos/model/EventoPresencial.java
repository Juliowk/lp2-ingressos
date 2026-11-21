package ingressos.model;

import ingressos.exception.DadoInvalidoException;
import java.time.Duration;
import java.time.LocalDateTime;

public class EventoPresencial extends Evento {
    private String endereco;

    public EventoPresencial(int id, String nome, LocalDateTime dataHora, int capacidade, int organizadorId,
                            ClassificacaoIndicativa classificacao, String endereco) {
        super(id, nome, dataHora, capacidade, organizadorId, classificacao);
        if (endereco == null || endereco.isBlank()) {
            throw new DadoInvalidoException("Endereço do evento presencial é obrigatório");
        }
        this.endereco = endereco;
    }

    @Override
    public double percentualReembolso(LocalDateTime dataSolicitacao) {
        long horas = Duration.between(dataSolicitacao, getDataHora()).toHours();
        if (horas >= 7 * 24) {
            return 1.0;
        }
        if (horas >= 48) {
            return 0.5;
        }
        return 0.0;
    }

    public String getEndereco() {
        return endereco;
    }
}