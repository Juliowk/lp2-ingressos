package ingressos.exception;

public class NaoEncontradoException extends NegocioException {
    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}