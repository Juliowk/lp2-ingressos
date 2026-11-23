package ingressos.exception;

public class PagamentoRecusadoException extends NegocioException {
    public PagamentoRecusadoException(String mensagem) {
        super(mensagem);
    }
}