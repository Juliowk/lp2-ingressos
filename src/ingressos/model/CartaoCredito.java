package ingressos.model;

import ingressos.exception.DadoInvalidoException;
import ingressos.exception.PagamentoRecusadoException;

public class CartaoCredito extends MeioPagamento {
    public static final int MAX_PARCELAS = 6;
    public static final int PARCELAS_SEM_JUROS = 3;
    public static final double JUROS_POR_PARCELA = 0.02;
    public static final double PARCELA_MINIMA = 10.0;

    private String numero;
    private String titular;
    private int parcelas;

    public CartaoCredito(String numero, String titular, int parcelas) {
        if (numero == null || numero.isBlank() || numero.length() < 4) {
            throw new DadoInvalidoException("Número do cartão inválido");
        }
        if (titular == null || titular.isBlank()) {
            throw new DadoInvalidoException("Titular do cartão é obrigatório");
        }
        if (parcelas < 1 || parcelas > MAX_PARCELAS) {
            throw new DadoInvalidoException("O cartão aceita de 1 a 6 parcelas");
        }
        this.numero = numero;
        this.titular = titular;
        this.parcelas = parcelas;
    }

    @Override
    public double calcularTotal(double valorIngresso) {
        if (parcelas <= PARCELAS_SEM_JUROS) {
            return valorIngresso;
        }
        return valorIngresso * (1 + JUROS_POR_PARCELA * parcelas);
    }

    @Override
    public void autorizar(double total) {
        if (total / parcelas < PARCELA_MINIMA) {
            throw new PagamentoRecusadoException("Parcela mínima é R$ 10,00. Use menos parcelas.");
        }
        if (numero.endsWith("0000")) {
            throw new PagamentoRecusadoException("Cartão recusado pela operadora");
        }
    }

    @Override
    public FormaPagamento getForma() {
        return FormaPagamento.CARTAO;
    }

    @Override
    public int getParcelas() {
        return parcelas;
    }

    public String getFinalCartao() {
        return numero.substring(numero.length() - 4);
    }
}