package ingressos.service;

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

    public Cliente cadastrarCliente(String nome, String login, String senha, String cpf) {
        throw new UnsupportedOperationException("TODO J-02");
    }

    public Usuario login(String login, String senha) {
        throw new UnsupportedOperationException("TODO J-02");
    }
}