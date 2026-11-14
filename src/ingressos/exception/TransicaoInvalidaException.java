package ingressos.exception;

public class TransicaoInvalidaException extends NegocioException {
    public TransicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}