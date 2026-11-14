package ingressos.exception;

public class IngressoEsgotadoException extends NegocioException {
    public IngressoEsgotadoException(String mensagem) {
        super(mensagem);
    }
}