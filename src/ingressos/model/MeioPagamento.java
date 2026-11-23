package ingressos.model;

public abstract class MeioPagamento {
    public abstract double calcularTotal(double valorIngresso);

    public abstract void autorizar(double total);

    public abstract FormaPagamento getForma();

    public int getParcelas() {
        return 1;
    }
}