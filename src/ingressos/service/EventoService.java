package ingressos.service;

import ingressos.model.Evento;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
import ingressos.model.Organizador;

import ingressos.repository.EventoRepository;
import ingressos.repository.IngressoRepository;

import java.time.LocalDateTime;
import java.util.List;

public class EventoService {

    private final EventoRepository eventos;
    private final IngressoRepository ingressos;

    public EventoService(EventoRepository eventos, IngressoRepository ingressos) {
        this.eventos = eventos;
        this.ingressos = ingressos;
    }

    public EventoPresencial criarEventoPresencial(Organizador organizador, String nome, LocalDateTime dataHora,
            int capacidade, String endereco) {
        throw new UnsupportedOperationException("TODO J-03");
    }

    public EventoOnline criarEventoOnline(Organizador organizador, String nome, LocalDateTime dataHora, int capacidade,
            String link) {
        throw new UnsupportedOperationException("TODO J-03");
    }

    public void adicionarLote(Organizador organizador, int eventoId, double preco, int quantidade) {
        throw new UnsupportedOperationException("TODO J-03");
    }

    public void editarEvento(Organizador organizador, int eventoId, String novoNome, LocalDateTime novaDataHora) {
        throw new UnsupportedOperationException("TODO J-08");
    }

    public void removerEvento(Organizador organizador, int eventoId) {
        throw new UnsupportedOperationException("TODO J-08");
    }

    public int cancelarEvento(Organizador organizador, int eventoId) {
        throw new UnsupportedOperationException("TODO J-08");
    }

    public List<Evento> listarDisponiveis() {
        throw new UnsupportedOperationException("TODO J-03");
    }

    public List<Evento> listarDoOrganizador(Organizador organizador) {
        throw new UnsupportedOperationException("TODO J-03");
    }

    public Evento buscarEvento(int eventoId) {
        throw new UnsupportedOperationException("TODO J-03");
    }

}