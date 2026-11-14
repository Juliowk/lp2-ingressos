package ingressos.model;

import java.time.LocalDateTime;

public class EventoPresencial extends Evento {
    private String endereco;

    public EventoPresencial(int id, String nome, LocalDateTime dataHora, int capacidade, int organizadorId, String endereco) {
        super(id, nome, dataHora, capacidade, organizadorId);
        this.endereco = endereco;
    }

    @Override
    public double percentualReembolso(LocalDateTime dataSolicitacao) {
        throw new UnsupportedOperationException("TODO B-06");
    }

    public String getEndereco() {
        return endereco;
    }
}