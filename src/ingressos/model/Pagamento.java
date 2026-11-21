package ingressos.model;

import ingressos.exception.DadoInvalidoException;
import ingressos.exception.NegocioException;
import java.time.LocalDateTime;

public class Pagamento {
    private double valor;
    private FormaPagamento forma;
    private int parcelas;
    private LocalDateTime dataHora;
    private double valorReembolsado;

    public Pagamento(double valor, FormaPagamento forma, int parcelas, LocalDateTime dataHora) {
        if (valor < 0) {
            throw new DadoInvalidoException("Valor do pagamento não pode ser negativo");
        }
        if (forma == null) {
            throw new DadoInvalidoException("Forma de pagamento é obrigatória");
        }
        if (parcelas < 1) {
            throw new DadoInvalidoException("Número de parcelas inválido");
        }
        if (dataHora == null) {
            throw new DadoInvalidoException("Data e hora do pagamento são obrigatórias");
        }
        this.valor = valor;
        this.forma = forma;
        this.parcelas = parcelas;
        this.dataHora = dataHora;
        this.valorReembolsado = 0.0;
    }

    public void registrarReembolso(double valorDevolvido) {
        if (valorDevolvido < 0 || valorDevolvido > valor) {
            throw new DadoInvalidoException("Valor de reembolso inválido");
        }
        if (valorReembolsado > 0) {
            throw new NegocioException("Pagamento já reembolsado");
        }
        this.valorReembolsado = valorDevolvido;
    }

    public double getValor() {
        return valor;
    }

    public FormaPagamento getForma() {
        return forma;
    }

    public int getParcelas() {
        return parcelas;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public double getValorReembolsado() {
        return valorReembolsado;
    }
}