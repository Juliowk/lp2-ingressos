package ingressos.model;

import java.time.LocalDateTime;

public class IngressoCortesia extends Ingresso {
    private String motivo;

    public IngressoCortesia(int id, int eventoId, int clienteId, LocalDateTime dataReserva, String motivo) {
        super(id, eventoId, clienteId, 0, 0.0, dataReserva);
        this.motivo = motivo;
    }

    @Override
    public double calcularValor() {
        throw new UnsupportedOperationException("TODO B-08");
    }

    public String getMotivo() {
        return motivo;
    }
}