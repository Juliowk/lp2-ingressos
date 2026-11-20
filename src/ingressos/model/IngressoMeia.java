package ingressos.model;

import ingressos.exception.DadoInvalidoException;
import java.time.LocalDateTime;

public class IngressoMeia extends Ingresso {
    private TipoComprovante tipoComprovante;
    private String numeroComprovante;

    public IngressoMeia(int id, int eventoId, int clienteId, int numeroLote, double precoLote, LocalDateTime dataReserva,
                        TipoComprovante tipoComprovante, String numeroComprovante) {
        super(id, eventoId, clienteId, numeroLote, precoLote, dataReserva);
        if (tipoComprovante == null || numeroComprovante == null || numeroComprovante.isBlank()) {
            throw new DadoInvalidoException("Meia-entrada exige comprovante");
        }
        this.tipoComprovante = tipoComprovante;
        this.numeroComprovante = numeroComprovante;
    }

    @Override
    public double calcularValor() {
        return getPrecoLote() * 0.5;
    }

    public TipoComprovante getTipoComprovante() {
        return tipoComprovante;
    }

    public String getNumeroComprovante() {
        return numeroComprovante;
    }
}