package ingressos.model;

public class Lote {
    private int numero;
    private double preco;
    private int quantidade;
    private int vendidos;

    public Lote(int numero, double preco, int quantidade) {
        this.numero = numero;
        this.preco = preco;
        this.quantidade = quantidade;
        this.vendidos = 0;
    }

    public boolean temVaga() {
        throw new UnsupportedOperationException("TODO B-04");
    }

    public void ocuparVaga() {
        throw new UnsupportedOperationException("TODO B-04");
    }

    public void liberarVaga() {
        throw new UnsupportedOperationException("TODO B-04");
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