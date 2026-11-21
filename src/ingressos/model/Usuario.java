package ingressos.model;

import ingressos.exception.DadoInvalidoException;

public abstract class Usuario {
    private int id;
    private String nome;
    private String login;
    private String senha;

    public Usuario(int id, String nome, String login, String senha) {
        exigirTexto(nome, "Nome");
        exigirTexto(login, "Login");
        exigirTexto(senha, "Senha");
        if (senha.length() < 4) {
            throw new DadoInvalidoException("Senha precisa ter ao menos 4 caracteres");
        }
        this.id = id;
        this.nome = nome;
        this.login = login;
        this.senha = senha;
    }

    protected static void exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DadoInvalidoException(campo + " é obrigatório");
        }
    }

    public boolean autenticar(String senhaDigitada) {
        return this.senha.equals(senhaDigitada);
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getLogin() {
        return login;
    }
}