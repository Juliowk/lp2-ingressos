package ingressos.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import ingressos.exception.DadoInvalidoException;
import ingressos.exception.IngressoEsgotadoException;
import ingressos.exception.LimiteIngressosException;
import ingressos.exception.NaoEncontradoException;
import ingressos.exception.NegocioException;
import ingressos.model.Cliente;
import ingressos.model.Evento;
import ingressos.model.FaixaEtaria;
import ingressos.model.FormaPagamento;
import ingressos.model.Ingresso;
import ingressos.model.IngressoCortesia;
import ingressos.model.IngressoInteira;
import ingressos.model.IngressoMeia;
import ingressos.model.Lote;
import ingressos.model.MeioPagamento;
import ingressos.model.Organizador;
import ingressos.model.Pagamento;
import ingressos.model.TipoComprovante;
import ingressos.model.Usuario;
import ingressos.repository.EventoRepository;
import ingressos.repository.IngressoRepository;
import ingressos.repository.UsuarioRepository;

public class IngressoService {

    public static final int LIMITE_POR_CLIENTE = 4;

    private final EventoRepository eventos;
    private final IngressoRepository ingressos;
    private final UsuarioRepository usuarios;

    public IngressoService(EventoRepository eventos, IngressoRepository ingressos, UsuarioRepository usuarios) {
        this.eventos = eventos;
        this.ingressos = ingressos;
        this.usuarios = usuarios;
    }

    public synchronized Ingresso reservarInteira(Cliente cliente, int eventoId) {
        Evento evento = buscarEventoAberto(eventoId);

        evento.verificarIdade(cliente, LocalDate.now());

        if (evento.getOrganizadorId() == cliente.getId())
            throw new NegocioException("O organizador nao compra ingresso do proprio evento. Use a cortesia.");

        validarLimite(cliente.getId(), eventoId);

        Lote lote = evento.getLoteAtual();
        Ingresso novo = new IngressoInteira(ingressos.proximoId(), eventoId, cliente.getId(), lote.getNumero(),
                lote.getPreco(), LocalDateTime.now());
        lote.ocuparVaga();

        ingressos.salvar(novo);
        eventos.salvar(evento);
        return novo;
    }

    public synchronized Ingresso reservarMeia(Cliente cliente, int eventoId, TipoComprovante tipo,
            String numeroComprovante) {
        Evento evento = buscarEventoAberto(eventoId);

        evento.verificarIdade(cliente, LocalDate.now());

        if (tipo == TipoComprovante.IDOSO && cliente.faixaEtaria(LocalDate.now()) != FaixaEtaria.IDOSO)
            throw new DadoInvalidoException("Meia-entrada de idoso e so para quem tem 60 anos ou mais");

        if (evento.getOrganizadorId() == cliente.getId())
            throw new NegocioException("O organizador nao compra ingresso do proprio evento. Use a cortesia.");

        validarLimite(cliente.getId(), eventoId);

        Lote lote = evento.getLoteAtual();
        Ingresso novo = new IngressoMeia(ingressos.proximoId(), eventoId, cliente.getId(), lote.getNumero(),
                lote.getPreco(), LocalDateTime.now(), tipo, numeroComprovante);
        lote.ocuparVaga();

        ingressos.salvar(novo);
        eventos.salvar(evento);
        return novo;
    }

    public synchronized Pagamento pagar(Cliente cliente, int ingressoId, MeioPagamento meio) {
        expirarReservasVencidas();

        Ingresso ingresso = buscarDoCliente(cliente, ingressoId);
        ingresso.pagar(meio, LocalDateTime.now());
        ingressos.salvar(ingresso);

        return ingresso.getPagamento();
    }

    public synchronized double cancelar(Cliente cliente, int ingressoId) {
        LocalDateTime agora = LocalDateTime.now();
        Ingresso ingresso = buscarDoCliente(cliente, ingressoId);
        Evento evento = buscarEventoAberto(ingresso.getEventoId());

        double percentual = evento.percentualReembolso(agora);
        double devolvido = ingresso.cancelar(percentual);

        liberarVaga(ingresso);
        ingressos.salvar(ingresso);

        return devolvido;
    }

    public synchronized void transferir(Cliente cliente, int ingressoId, String loginDestino) {
        Ingresso ingresso = buscarDoCliente(cliente, ingressoId);
        Usuario destino = usuarios.buscarPorLogin(loginDestino);

        if (!(destino instanceof Cliente))
            throw new NaoEncontradoException("Cliente destino nao encontrado");

        Evento evento = eventos.buscarPorId(ingresso.getEventoId());
        evento.verificarIdade((Cliente) destino, LocalDate.now());

        validarLimite(destino.getId(), ingresso.getEventoId());

        ingresso.transferirPara(destino.getId());
        ingressos.salvar(ingresso);
    }

    public synchronized Ingresso emitirCortesia(Organizador organizador, int eventoId, String loginCliente,
            String motivo) {
        LocalDateTime agora = LocalDateTime.now();
        Evento evento = buscarEventoAberto(eventoId);
        evento.verificarDono(organizador);

        Usuario destino = usuarios.buscarPorLogin(loginCliente);
        if (!(destino instanceof Cliente))
            throw new NaoEncontradoException("Cliente " + loginCliente + " nao encontrado");

        evento.verificarIdade((Cliente) destino, LocalDate.now());
        int emitidas = 0;
        for (Ingresso ingresso : ingressos.listarPorEvento(eventoId)) {
            if (ingresso instanceof IngressoCortesia && ingresso.estaAtivo())
                emitidas++;
        }

        if (emitidas >= evento.cotaCortesias())
            throw new IngressoEsgotadoException("Cota de cortesias esgotada (maximo " + evento.cotaCortesias() + ")");

        validarLimite(destino.getId(), eventoId);
        IngressoCortesia cortesia = new IngressoCortesia(ingressos.proximoId(), eventoId, destino.getId(), agora,
                motivo);

        cortesia.confirmarSemCobranca(FormaPagamento.CORTESIA, agora);

        ingressos.salvar(cortesia);
        return cortesia;
    }

    public List<Ingresso> listarDoCliente(Cliente cliente) {
        return ingressos.listarPorCliente(cliente.getId());
    }

    public synchronized int expirarReservasVencidas() {
        LocalDateTime agora = LocalDateTime.now();
        int expiradas = 0;

        for (Ingresso ingresso : ingressos.listarTodos()) {
            if (ingresso.estaVencida(agora)) {
                ingresso.expirar(agora);
                liberarVaga(ingresso);
                ingressos.salvar(ingresso);
                expiradas++;
            }
        }

        return expiradas;
    }

    public synchronized void fazerCheckIn(Organizador organizador, int ingressoId) {
        Ingresso ingresso = ingressos.buscarPorId(ingressoId);
        if (ingresso == null)
            throw new NaoEncontradoException("Ingresso " + ingressoId + " nao encontrado");

        Evento evento = eventos.buscarPorId(ingresso.getEventoId());
        evento.verificarDono(organizador);

        ingresso.utilizar(evento.getDataHora(), LocalDateTime.now());

        ingressos.salvar(ingresso);
    }

    private Evento buscarEventoAberto(int eventoId) {
        Evento evento = eventos.buscarPorId(eventoId);

        if (evento == null)
            throw new NaoEncontradoException("Evento " + eventoId + " nao encontrado");
        if (!evento.estaAbertoParaVenda(LocalDateTime.now()))
            throw new NegocioException("Evento cancelado ou ja realizado");

        return evento;
    }

    private void validarLimite(int clientId, int eventoId) {
        int ativos = 0;
        for (Ingresso i : ingressos.listarPorEvento(eventoId)) {
            if (i.getClienteId() == clientId && i.estaAtivo())
                ativos++;
        }

        if (ativos >= LIMITE_POR_CLIENTE)
            throw new LimiteIngressosException(
                    "Limite de " + LIMITE_POR_CLIENTE + " ingressos por cliente nesse evento");
    }

    private Ingresso buscarDoCliente(Cliente cliente, int ingressoId) {
        Ingresso ingresso = ingressos.buscarPorId(ingressoId);

        if (ingresso == null) {
            throw new NaoEncontradoException("Ingresso " + ingressoId + " nao encontrado");
        }

        ingresso.verificarTitular(cliente);
        return ingresso;
    }

    private void liberarVaga(Ingresso ingresso) {
        if (ingresso.getNumeroLote() > 0) {
            Evento evento = eventos.buscarPorId(ingresso.getEventoId());
            evento.buscarLote(ingresso.getNumeroLote()).liberarVaga();
            eventos.salvar(evento);
        }
    }
}