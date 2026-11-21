package ingressos.model;

import ingressos.exception.AcessoNegadoException;
import ingressos.exception.NegocioException;
import ingressos.exception.ReservaExpiradaException;
import ingressos.exception.TransicaoInvalidaException;
import java.time.LocalDateTime;

public abstract class Ingresso {
    public static final int MINUTOS_PARA_PAGAR = 10;

    private int id;
    private int eventoId;
    private int clienteId;
    private int numeroLote;
    private double precoLote;
    private StatusIngresso status;
    private LocalDateTime dataReserva;
    private Pagamento pagamento;

    public Ingresso(int id, int eventoId, int clienteId, int numeroLote, double precoLote, LocalDateTime dataReserva) {
        this.id = id;
        this.eventoId = eventoId;
        this.clienteId = clienteId;
        this.numeroLote = numeroLote;
        this.precoLote = precoLote;
        this.status = StatusIngresso.RESERVADO;
        this.dataReserva = dataReserva;
        this.pagamento = null;
    }

    public abstract double calcularValor();

    public void transferirPara(int novoClienteId) {
        throw new NegocioException("Somente ingresso inteira pode ser transferido");
    }

    public boolean estaVencida(LocalDateTime agora) {
        return status == StatusIngresso.RESERVADO
                && agora.isAfter(dataReserva.plusMinutes(MINUTOS_PARA_PAGAR));
    }

    public void pagar(MeioPagamento meio, LocalDateTime agora) {
        if (status != StatusIngresso.RESERVADO) {
            throw new TransicaoInvalidaException("Só é possível pagar um ingresso RESERVADO. Status atual: " + status);
        }
        if (estaVencida(agora)) {
            throw new ReservaExpiradaException("O prazo de " + MINUTOS_PARA_PAGAR + " minutos para pagar acabou");
        }
        double total = meio.calcularTotal(calcularValor());
        meio.autorizar(total);
        this.pagamento = new Pagamento(total, meio.getForma(), meio.getParcelas(), agora);
        this.status = StatusIngresso.PAGO;
    }

    public void confirmarSemCobranca(FormaPagamento forma, LocalDateTime agora) {
        if (status != StatusIngresso.RESERVADO) {
            throw new TransicaoInvalidaException("Só é possível confirmar um ingresso RESERVADO. Status atual: " + status);
        }
        if (calcularValor() != 0) {
            throw new NegocioException("Só ingresso gratuito dispensa pagamento");
        }
        this.pagamento = new Pagamento(0.0, forma, 1, agora);
        this.status = StatusIngresso.PAGO;
    }

    public void expirar(LocalDateTime agora) {
        if (!estaVencida(agora)) {
            throw new TransicaoInvalidaException("Reserva ainda está no prazo");
        }
        this.status = StatusIngresso.EXPIRADO;
    }

    public void utilizar(LocalDateTime dataHoraEvento, LocalDateTime agora) {
        if (status == StatusIngresso.UTILIZADO) {
            throw new TransicaoInvalidaException("Ingresso já foi utilizado");
        }
        if (status != StatusIngresso.PAGO) {
            throw new TransicaoInvalidaException("Só ingresso PAGO pode entrar. Status: " + status);
        }
        if (!agora.toLocalDate().equals(dataHoraEvento.toLocalDate())) {
            throw new NegocioException("Check-in só é permitido no dia do evento");
        }
        this.status = StatusIngresso.UTILIZADO;
    }

    public double cancelar(double percentualReembolso) {
        if (status == StatusIngresso.RESERVADO) {
            this.status = StatusIngresso.CANCELADO;
            return 0.0;
        }
        if (status == StatusIngresso.PAGO) {
            double valor = pagamento.getValor() * percentualReembolso;
            pagamento.registrarReembolso(valor);
            this.status = StatusIngresso.CANCELADO;
            return valor;
        }
        throw new TransicaoInvalidaException("Não é possível cancelar um ingresso " + status);
    }

    public boolean estaAtivo() {
        return status == StatusIngresso.RESERVADO
                || status == StatusIngresso.PAGO
                || status == StatusIngresso.UTILIZADO;
    }

    public void verificarTitular(Cliente cliente) {
        if (cliente == null || cliente.getId() != clienteId) {
            throw new AcessoNegadoException("Este ingresso não é seu");
        }
    }

    protected void alterarTitular(int novoClienteId) {
        this.clienteId = novoClienteId;
    }

    public int getId() {
        return id;
    }

    public int getEventoId() {
        return eventoId;
    }

    public int getClienteId() {
        return clienteId;
    }

    public int getNumeroLote() {
        return numeroLote;
    }

    public double getPrecoLote() {
        return precoLote;
    }

    public StatusIngresso getStatus() {
        return status;
    }

    public LocalDateTime getDataReserva() {
        return dataReserva;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }
}