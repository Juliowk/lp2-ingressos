package ingressos.model;

public class Pix extends MeioPagamento {
    public static final double DESCONTO = 0.05;

    @Override
    public double calcularTotal(double valorIngresso) {
        return valorIngresso * (1 - DESCONTO);
    }

    @Override
    public void autorizar(double total) {
        // o Pix é aprovado na hora
    }

    @Override
    public FormaPagamento getForma() {
        return FormaPagamento.PIX;
    }
}