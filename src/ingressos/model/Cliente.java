package ingressos.model;

public class Cliente extends Usuario {
    private String cpf;

    public Cliente(int id, String nome, String login, String senha, String cpf) {
        super(id, nome, login, senha);
        exigirTexto(cpf, "CPF");
        this.cpf = cpf;
    }

    public String getCpf() {
        return cpf;
    }
}