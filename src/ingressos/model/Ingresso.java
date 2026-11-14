package ingressos.model;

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
        throw new UnsupportedOperationException("TODO B-07");
    }

    public boolean estaVencida(LocalDateTime agora) {
        throw new UnsupportedOperationException("TODO B-07");
    }

    public void pagar(FormaPagamento forma, LocalDateTime agora) {
        throw new UnsupportedOperationException("TODO B-07");
    }

    public void expirar(LocalDateTime agora) {
        throw new UnsupportedOperationException("TODO B-07");
    }

    public void utilizar(LocalDateTime dataHoraEvento, LocalDateTime agora) {
        throw new UnsupportedOperationException("TODO B-07");
    }

    public double cancelar(double percentualReembolso) {
        throw new UnsupportedOperationException("TODO B-07");
    }

    public boolean estaAtivo() {
        throw new UnsupportedOperationException("TODO B-07");
    }

    public void verificarTitular(Cliente cliente) {
        throw new UnsupportedOperationException("TODO B-07");
    }

    protected void alterarTitular(int novoClienteId) {
        throw new UnsupportedOperationException("TODO B-07");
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