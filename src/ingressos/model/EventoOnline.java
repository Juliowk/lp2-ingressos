package ingressos.model;

import java.time.LocalDateTime;

public class EventoOnline extends Evento {
    private String linkTransmissao;

    public EventoOnline(int id, String nome, LocalDateTime dataHora, int capacidade, int organizadorId, String linkTransmissao) {
        super(id, nome, dataHora, capacidade, organizadorId);
        this.linkTransmissao = linkTransmissao;
    }

    @Override
    public double percentualReembolso(LocalDateTime dataSolicitacao) {
        throw new UnsupportedOperationException("TODO B-06");
    }

    public String getLinkTransmissao() {
        return linkTransmissao;
    }
}