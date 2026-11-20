package ingressos.service;

import ingressos.model.Organizador;
import ingressos.repository.EventoRepository;
import ingressos.repository.IngressoRepository;

public class RelatorioService {

    private final EventoRepository eventos;
    private final IngressoRepository ingressos;

    public RelatorioService(EventoRepository eventos, IngressoRepository ingressos) {
        this.eventos = eventos;
        this.ingressos = ingressos;
    }

    public String relatorioDeVendas(Organizador organizador, int eventoId) {
        throw new UnsupportedOperationException("TODO J-09");
    }
}