package ingressos.model;

import ingressos.exception.DadoInvalidoException;
import ingressos.exception.IngressoEsgotadoException;

public class Lote {
    private int numero;
    private double preco;
    private int quantidade;
    private int vendidos;

    public Lote(int numero, double preco, int quantidade) {
        if (preco <= 0) {
            throw new DadoInvalidoException("O preço do lote deve ser maior que zero");
        }
        if (quantidade <= 0) {
            throw new DadoInvalidoException("A quantidade de ingressos do lote deve ser maior que zero");
        }
        this.numero = numero;
        this.preco = preco;
        this.quantidade = quantidade;
        this.vendidos = 0;
    }

    public boolean temVaga() {
        return vendidos < quantidade;
    }

    public void ocuparVaga() {
        if (!temVaga()) {
            throw new IngressoEsgotadoException("Lote " + numero + " esgotado");
        }
        vendidos++;
    }

    public void liberarVaga() {
        if (vendidos > 0) {
            vendidos--;
        }
    }

    public int getNumero() {
        return numero;
    }

    public double getPreco() {
        return preco;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public int getVendidos() {
        return vendidos;
    }
}