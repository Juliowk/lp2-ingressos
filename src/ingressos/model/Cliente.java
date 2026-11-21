package ingressos.model;

import ingressos.exception.DadoInvalidoException;
import java.time.LocalDate;
import java.time.Period;

public class Cliente extends Usuario {
    private String cpf;
    private LocalDate dataNascimento;

    public Cliente(int id, String nome, String login, String senha, String cpf, LocalDate dataNascimento) {
        super(id, nome, login, senha);
        exigirTexto(cpf, "CPF");
        if (dataNascimento == null || dataNascimento.isAfter(LocalDate.now())) {
            throw new DadoInvalidoException("Data de nascimento inválida");
        }
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
    }

    public int idade(LocalDate hoje) {
        return Period.between(dataNascimento, hoje).getYears();
    }

    public FaixaEtaria faixaEtaria(LocalDate hoje) {
        return FaixaEtaria.daIdade(idade(hoje));
    }

    public String getCpf() {
        return cpf;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }
}