package ingressos.model;

import java.time.LocalDateTime;

public class IngressoInteira extends Ingresso {
    private int transferencias;

    public IngressoInteira(int id, int eventoId, int clienteId, int numeroLote, double precoLote, LocalDateTime dataReserva) {
        super(id, eventoId, clienteId, numeroLote, precoLote, dataReserva);
        this.transferencias = 0;
    }

    @Override
    public double calcularValor() {
        throw new UnsupportedOperationException("TODO B-08");
    }

    @Override
    public void transferirPara(int novoClienteId) {
        throw new UnsupportedOperationException("TODO B-08");
    }

    public int getTransferencias() {
        return transferencias;
    }
}