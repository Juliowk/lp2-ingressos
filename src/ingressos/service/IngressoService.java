package ingressos.service;

import java.util.List;

import ingressos.model.Cliente;
import ingressos.model.Ingresso;
import ingressos.model.MeioPagamento;
import ingressos.model.Organizador;
import ingressos.model.Pagamento;
import ingressos.model.TipoComprovante;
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

    public Ingresso reservarInteira(Cliente cliente, int eventoId) {
        throw new UnsupportedOperationException("TODO J-04");
    }

    public Ingresso reservarMeia(Cliente cliente, int eventoId, TipoComprovante tipo, String numeroComprovante) {
        throw new UnsupportedOperationException("TODO J-04");
    }

    public Pagamento pagar(Cliente cliente, int ingressoId, MeioPagamento meio) {
        throw new UnsupportedOperationException("TODO J-05");
    }

    public double cancelar(Cliente cliente, int ingressoId) {
        throw new UnsupportedOperationException("TODO J-06");
    }

    public void transferir(Cliente cliente, int ingressoId, String loginDestino) {
        throw new UnsupportedOperationException("TODO J-06");
    }

    public Ingresso emitirCortesia(Organizador organizador, int eventoId, String loginCliente, String motivo) {
        throw new UnsupportedOperationException("TODO J-07");
    }

    public List<Ingresso> listarDoCliente(Cliente cliente) {
        throw new UnsupportedOperationException("TODO J-05");
    }

    public int expirarReservasVencidas() {
        throw new UnsupportedOperationException("TODO J-05");
    }

    public void fazerCheckIn(Organizador organizador, int ingressoId) {
        throw new UnsupportedOperationException("TODO J-07");
    }
}