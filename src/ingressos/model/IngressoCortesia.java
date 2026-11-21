package ingressos.model;

import ingressos.exception.DadoInvalidoException;
import java.time.LocalDateTime;

public class IngressoCortesia extends Ingresso {
    private String motivo;

    public IngressoCortesia(int id, int eventoId, int clienteId, LocalDateTime dataReserva, String motivo) {
        super(id, eventoId, clienteId, 0, 0.0, dataReserva);
        if (motivo == null || motivo.isBlank()) {
            throw new DadoInvalidoException("Motivo da cortesia é obrigatório");
        }
        this.motivo = motivo;
    }

    @Override
    public double calcularValor() {
        return 0.0;
    }

    public String getMotivo() {
        return motivo;
    }
}