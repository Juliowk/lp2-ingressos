package ingressos.service;

import ingressos.exception.NaoEncontradoException;
import ingressos.model.ClassificacaoIndicativa;
import ingressos.model.Cliente;
import ingressos.model.Evento;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
import ingressos.model.Organizador;

import ingressos.repository.EventoRepository;
import ingressos.repository.IngressoRepository;
import ingressos.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventoService {

    private final EventoRepository eventos;
    private final IngressoRepository ingressos;
    private final UsuarioRepository usuarios;

    public EventoService(EventoRepository eventos, IngressoRepository ingressos, UsuarioRepository usuarios) {
        this.eventos = eventos;
        this.ingressos = ingressos;
        this.usuarios = usuarios;
    }

    public EventoPresencial criarEventoPresencial(Organizador organizador, String nome, LocalDateTime dataHora,
            int capacidade, ClassificacaoIndicativa classificacao, String endereco) {

        EventoPresencial evento = new EventoPresencial(eventos.proximoId(), nome, dataHora, capacidade,
                organizador.getId(), classificacao, endereco);

        eventos.salvar(evento);
        return evento;
    }

    public EventoOnline criarEventoOnline(Organizador organizador, String nome, LocalDateTime dataHora, int capacidade,
            ClassificacaoIndicativa classificacao,
            String link) {

        EventoOnline evento = new EventoOnline(eventos.proximoId(), nome, dataHora, capacidade, organizador.getId(),
                classificacao, link);

        eventos.salvar(evento);
        return evento;
    }

    public void adicionarLote(Organizador organizador, int eventoId, double preco, int quantidade) {
        Evento evento = buscarEvento(eventoId);
        evento.verificarDono(organizador);
        evento.adicionarLote(preco, quantidade);
        eventos.salvar(evento);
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
        LocalDateTime agora = LocalDateTime.now();
        List<Evento> disponiveis = new ArrayList<>();
        
        for (Evento evento : eventos.listarTodos()) {
            if (evento.estaAbertoParaVenda(agora)) disponiveis.add(evento);
        }

        return disponiveis;
    }

    public List<Evento> listarDoOrganizador(Organizador organizador) {
        List<Evento> disponiveis = new ArrayList<>();

        for (Evento evento : eventos.listarTodos()) {
            if (evento.getOrganizadorId() == organizador.getId()) disponiveis.add(evento);
        }

        return disponiveis;
    }

    public Evento buscarEvento(int eventoId) {
        Evento evento = eventos.buscarPorId(eventoId);
        if (evento == null)
            throw new NaoEncontradoException("Evento " + eventoId + " nao encontrado");

        return evento;
    }

    public List<Evento> recomendarEventos(Cliente cliente) {
        throw new UnsupportedOperationException("TODO J-13");
    }

}