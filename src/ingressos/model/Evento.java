package ingressos.model;

import ingressos.exception.AcessoNegadoException;
import ingressos.exception.DadoInvalidoException;
import ingressos.exception.IdadeMinimaException;
import ingressos.exception.IngressoEsgotadoException;
import ingressos.exception.NaoEncontradoException;
import ingressos.exception.NegocioException;
import ingressos.exception.TransicaoInvalidaException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Evento {
    private int id;
    private String nome;
    private LocalDateTime dataHora;
    private int capacidade;
    private int organizadorId;
    private ClassificacaoIndicativa classificacao;
    private boolean cancelado;
    private List<Lote> lotes;

    public Evento(int id, String nome, LocalDateTime dataHora, int capacidade, int organizadorId, ClassificacaoIndicativa classificacao) {
        if (nome == null || nome.isBlank()) {
            throw new DadoInvalidoException("Nome do evento é obrigatório");
        }
        if (capacidade <= 0) {
            throw new DadoInvalidoException("Capacidade do evento deve ser maior que zero");
        }
        if (dataHora == null || !dataHora.isAfter(LocalDateTime.now())) {
            throw new DadoInvalidoException("A data do evento precisa ser no futuro");
        }
        if (classificacao == null) {
            throw new DadoInvalidoException("Classificação indicativa é obrigatória");
        }
        this.id = id;
        this.nome = nome;
        this.dataHora = dataHora;
        this.capacidade = capacidade;
        this.organizadorId = organizadorId;
        this.classificacao = classificacao;
        this.cancelado = false;
        this.lotes = new ArrayList<>();
    }

    public abstract double percentualReembolso(LocalDateTime dataSolicitacao);

    public void verificarIdade(Cliente cliente, LocalDate hoje) {
        if (cliente.idade(hoje) < classificacao.getIdadeMinima()) {
            throw new IdadeMinimaException("Evento para maiores de " + classificacao.getIdadeMinima() + " anos");
        }
    }

    public void adicionarLote(double preco, int quantidade) {
        if (cancelado) {
            throw new NegocioException("Evento cancelado");
        }
        if (!lotes.isEmpty()) {
            Lote ultimoLote = lotes.get(lotes.size() - 1);
            if (preco < ultimoLote.getPreco()) {
                throw new NegocioException("Novo lote não pode ser mais barato que o anterior");
            }
        }
        int somaAtual = 0;
        for (Lote l : lotes) {
            somaAtual += l.getQuantidade();
        }
        if (somaAtual + quantidade > capacidade - cotaCortesias()) {
            throw new NegocioException("Lotes passariam da capacidade do evento");
        }
        lotes.add(new Lote(lotes.size() + 1, preco, quantidade));
    }

    public Lote getLoteAtual() {
        for (Lote l : lotes) {
            if (l.temVaga()) {
                return l;
            }
        }
        throw new IngressoEsgotadoException("Ingressos esgotados para " + nome);
    }

    public Lote buscarLote(int numero) {
        for (Lote l : lotes) {
            if (l.getNumero() == numero) {
                return l;
            }
        }
        throw new NaoEncontradoException("Lote " + numero + " não encontrado");
    }

    public int cotaCortesias() {
        return capacidade / 10;
    }

    public int totalVendidos() {
        int total = 0;
        for (Lote l : lotes) {
            total += l.getVendidos();
        }
        return total;
    }

    public boolean estaAbertoParaVenda(LocalDateTime agora) {
        return !cancelado && agora.isBefore(dataHora);
    }

    public void alterarDados(String novoNome, LocalDateTime novaDataHora) {
        if (cancelado) {
            throw new NegocioException("Não é possível editar um evento cancelado");
        }
        if (novoNome == null || novoNome.isBlank()) {
            throw new DadoInvalidoException("Nome do evento é obrigatório");
        }
        if (novaDataHora == null || !novaDataHora.isAfter(LocalDateTime.now())) {
            throw new DadoInvalidoException("A data do evento precisa ser no futuro");
        }
        this.nome = novoNome;
        this.dataHora = novaDataHora;
    }

    public void cancelar(LocalDateTime agora) {
        if (cancelado) {
            throw new TransicaoInvalidaException("Evento já cancelado");
        }
        if (!agora.isBefore(dataHora)) {
            throw new NegocioException("Evento já começou");
        }
        this.cancelado = true;
    }

    public void verificarDono(Organizador organizador) {
        if (organizador == null || organizador.getId() != organizadorId) {
            throw new AcessoNegadoException("Só o organizador deste evento pode fazer isso");
        }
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

    public ClassificacaoIndicativa getClassificacao() {
        return classificacao;
    }

    public boolean isCancelado() {
        return cancelado;
    }

    public List<Lote> getLotes() {
        return Collections.unmodifiableList(lotes);
    }
}