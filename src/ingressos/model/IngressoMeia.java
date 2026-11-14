package ingressos.model;

import java.time.LocalDateTime;

public class IngressoMeia extends Ingresso {
    private TipoComprovante tipoComprovante;
    private String numeroComprovante;

    public IngressoMeia(int id, int eventoId, int clienteId, int numeroLote, double precoLote, LocalDateTime dataReserva,
                        TipoComprovante tipoComprovante, String numeroComprovante) {
        super(id, eventoId, clienteId, numeroLote, precoLote, dataReserva);
        this.tipoComprovante = tipoComprovante;
        this.numeroComprovante = numeroComprovante;
    }

    @Override
    public double calcularValor() {
        throw new UnsupportedOperationException("TODO B-08");
    }

    public TipoComprovante getTipoComprovante() {
        return tipoComprovante;
    }

    public String getNumeroComprovante() {
        return numeroComprovante;
    }
}