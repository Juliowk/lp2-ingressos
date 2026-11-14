package ingressos.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Evento {
    private int id;
    private String nome;
    private LocalDateTime dataHora;
    private int capacidade;
    private int organizadorId;
    private boolean cancelado;
    private List<Lote> lotes;

    public Evento(int id, String nome, LocalDateTime dataHora, int capacidade, int organizadorId) {
        this.id = id;
        this.nome = nome;
        this.dataHora = dataHora;
        this.capacidade = capacidade;
        this.organizadorId = organizadorId;
        this.cancelado = false;
        this.lotes = new ArrayList<>();
    }

    public abstract double percentualReembolso(LocalDateTime dataSolicitacao);

    public void adicionarLote(double preco, int quantidade) {
        throw new UnsupportedOperationException("TODO B-05");
    }

    public Lote getLoteAtual() {
        throw new UnsupportedOperationException("TODO B-05");
    }

    public Lote buscarLote(int numero) {
        throw new UnsupportedOperationException("TODO B-05");
    }

    public int cotaCortesias() {
        throw new UnsupportedOperationException("TODO B-05");
    }

    public int totalVendidos() {
        throw new UnsupportedOperationException("TODO B-05");
    }

    public boolean estaAbertoParaVenda(LocalDateTime agora) {
        throw new UnsupportedOperationException("TODO B-05");
    }

    public void alterarDados(String novoNome, LocalDateTime novaDataHora) {
        throw new UnsupportedOperationException("TODO B-05");
    }

    public void cancelar(LocalDateTime agora) {
        throw new UnsupportedOperationException("TODO B-05");
    }

    public void verificarDono(Organizador organizador) {
        throw new UnsupportedOperationException("TODO B-05");
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public int getOrganizadorId() {
        return organizadorId;
    }

    public boolean isCancelado() {
        return cancelado;
    }

    public List<Lote> getLotes() {
        return lotes;
    }
}