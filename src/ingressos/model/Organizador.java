package ingressos.model;

import java.time.LocalDate;

public class Organizador extends Cliente {
    private String empresa;

    public Organizador(int id, String nome, String login, String senha, String cpf, LocalDate dataNascimento, String empresa) {
        super(id, nome, login, senha, cpf, dataNascimento);
        exigirTexto(empresa, "Empresa");
        this.empresa = empresa;
    }

    public String getEmpresa() {
        return empresa;
    }
}