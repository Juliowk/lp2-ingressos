package ingressos.service;

import ingressos.exception.NaoEncontradoException;
import ingressos.exception.NegocioException;
import ingressos.model.ClassificacaoIndicativa;
import ingressos.model.Cliente;
import ingressos.model.Evento;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
import ingressos.model.FaixaEtaria;
import ingressos.model.Ingresso;
import ingressos.model.Organizador;
import ingressos.model.StatusIngresso;
import ingressos.repository.EventoRepository;
import ingressos.repository.IngressoRepository;
import ingressos.repository.UsuarioRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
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
        Evento evento = buscarEvento(eventoId);
        evento.verificarDono(organizador);
        evento.alterarDados(novoNome, novaDataHora);
        eventos.salvar(evento);
    }

    public void removerEvento(Organizador organizador, int eventoId) {
        Evento evento = buscarEvento(eventoId);
        evento.verificarDono(organizador);

        if (!ingressos.listarPorEvento(eventoId).isEmpty())
            throw new NegocioException("Evento com ingressos nao pode ser removido. Use cancelar.");

        eventos.remover(eventoId);
    }

    public int cancelarEvento(Organizador organizador, int eventoId) {
        LocalDateTime agora = LocalDateTime.now();
        Evento evento = buscarEvento(eventoId);
        evento.verificarDono(organizador);
        evento.cancelar(agora);
        eventos.salvar(evento);

        int cancelados = 0;
        for (Ingresso ingresso : ingressos.listarPorEvento(eventoId)) {
            if (ingresso.getStatus() == StatusIngresso.RESERVADO || ingresso.getStatus() == StatusIngresso.PAGO) {
                ingresso.cancelar(1.0);
                ingressos.salvar(ingresso);
                cancelados++;
            }
        }

        return cancelados;
    }

    public List<Evento> listarDisponiveis() {
        LocalDateTime agora = LocalDateTime.now();
        List<Evento> disponiveis = new ArrayList<>();

        for (Evento evento : eventos.listarTodos()) {
            if (evento.estaAbertoParaVenda(agora))
                disponiveis.add(evento);
        }

        return disponiveis;
    }

    public List<Evento> listarDoOrganizador(Organizador organizador) {
        List<Evento> disponiveis = new ArrayList<>();

        for (Evento evento : eventos.listarTodos()) {
            if (evento.getOrganizadorId() == organizador.getId())
                disponiveis.add(evento);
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
        LocalDate hoje = LocalDate.now();
        FaixaEtaria minhaFaixa = cliente.faixaEtaria(hoje);
        List<Evento> recomendados = new ArrayList<>();

        for (Evento evento : listarDisponiveis())
            if (cliente.idade(hoje) >= evento.getClassificacao().getIdadeMinima())
                recomendados.add(evento);

        recomendados.sort(
                Comparator.comparingInt((Evento evento) -> compradoresDaFaixa(evento, minhaFaixa, hoje)).reversed());
        return recomendados;
    }

    private int compradoresDaFaixa(Evento evento, FaixaEtaria faixa, LocalDate hoje) {
        int total = 0;
        for (Ingresso ingresso : ingressos.listarPorEvento(evento.getId())) {
            Cliente cliente = usuarios.buscarClientePorId(ingresso.getClienteId());
            if (ingresso.estaAtivo() && cliente != null && cliente.faixaEtaria(hoje) == faixa)
                total++;
        }

        return total;
    }

}