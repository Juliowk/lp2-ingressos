package ingressos.repository;

import ingressos.model.Cliente;
import ingressos.model.Usuario;

public class UsuarioRepository {

    public UsuarioRepository() {
    }

    public Usuario buscarPorLogin(String login) {
        throw new UnsupportedOperationException("TODO L-03");
    }

    public Cliente buscarClientePorId(int id) {
        throw new UnsupportedOperationException("TODO L-03");
    }

    public void salvarCliente(Cliente cliente) {
        throw new UnsupportedOperationException("TODO L-03");
    }

    public int proximoId() {
        throw new UnsupportedOperationException("TODO L-03");
    }
}
