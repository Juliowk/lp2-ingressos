package ingressos.service;

import java.time.LocalDate;

import ingressos.exception.AcessoNegadoException;
import ingressos.exception.DadoInvalidoException;
import ingressos.model.Cliente;
import ingressos.model.Usuario;
import ingressos.repository.UsuarioRepository;

/**
 * AuthService
 */
public class AuthService {

    private final UsuarioRepository usuarios;

    public AuthService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public Cliente cadastrarCliente(String nome, String login, String senha, String cpf, LocalDate dataNascimento) {
        if (usuarios.buscarPorLogin(login) != null)
            throw new DadoInvalidoException("Login já está em uso");

        Cliente cliente = new Cliente(usuarios.proximoId(), nome, login, senha, cpf, dataNascimento);
        usuarios.salvarCliente(cliente);

        return cliente;
    }

    public Usuario login(String login, String senha) {
        Usuario usuario = usuarios.buscarPorLogin(login);

        if (usuario == null || !usuario.autenticar(senha))
            throw new AcessoNegadoException("Login ou senha inválidos");

        return usuario;
    }
}