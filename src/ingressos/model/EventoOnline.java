package ingressos.model;

import ingressos.exception.DadoInvalidoException;
import java.time.Duration;
import java.time.LocalDateTime;

public class EventoOnline extends Evento {
    private String linkTransmissao;

    public EventoOnline(int id, String nome, LocalDateTime dataHora, int capacidade, int organizadorId,
                        ClassificacaoIndicativa classificacao, String linkTransmissao) {
        super(id, nome, dataHora, capacidade, organizadorId, classificacao);
        if (linkTransmissao == null || linkTransmissao.isBlank()) {
            throw new DadoInvalidoException("Link de transmissão do evento online é obrigatório");
        }
        this.linkTransmissao = linkTransmissao;
    }

    @Override
    public double percentualReembolso(LocalDateTime dataSolicitacao) {
        long horas = Duration.between(dataSolicitacao, getDataHora()).toHours();
        return horas >= 24 ? 1.0 : 0.0;
    }

    public String getLinkTransmissao() {
        return linkTransmissao;
    }
}