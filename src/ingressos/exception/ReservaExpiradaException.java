package ingressos.exception;

public class ReservaExpiradaException extends NegocioException {
    public ReservaExpiradaException(String mensagem) {
        super(mensagem);
    }
}