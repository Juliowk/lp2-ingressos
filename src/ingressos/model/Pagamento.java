package ingressos.model;

import java.time.LocalDateTime;

public class Pagamento {
    private double valor;
    private FormaPagamento forma;
    private LocalDateTime dataHora;
    private double valorReembolsado;

    public Pagamento(double valor, FormaPagamento forma, LocalDateTime dataHora) {
        this.valor = valor;
        this.forma = forma;
        this.dataHora = dataHora;
        this.valorReembolsado = 0.0;
    }

    public void registrarReembolso(double valorDevolvido) {
        throw new UnsupportedOperationException("TODO B-04");
    }

    public double getValor() {
        return valor;
    }

    public FormaPagamento getForma() {
        return forma;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public double getValorReembolsado() {
        return valorReembolsado;
    }
}