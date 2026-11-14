package ingressos.exception;

public class DadoInvalidoException extends NegocioException {
    public DadoInvalidoException(String mensagem) {
        super(mensagem);
    }
}