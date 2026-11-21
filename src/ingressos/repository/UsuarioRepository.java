package ingressos.repository;

import com.google.gson.reflect.TypeToken;
import ingressos.model.Cliente;
import ingressos.model.Organizador;
import ingressos.model.Usuario;
import java.util.List;
import java.time.LocalDate;

public class UsuarioRepository {

    private static final String ARQ_ORGANIZADORES = "dados/organizadores.json";
    private static final String ARQ_CLIENTES = "dados/clientes.json";

    private final List<Organizador> organizadores;
    private final List<Cliente> clientes;

    public UsuarioRepository() {
        organizadores = ArquivoJson.carregar(ARQ_ORGANIZADORES, 
                new TypeToken<List<Organizador>>(){}.getType());
        clientes = ArquivoJson.carregar(ARQ_CLIENTES,
                new TypeToken<List<Cliente>>(){}.getType());

        if (organizadores.isEmpty()) {
            organizadores.add(new Organizador(1, "Organizador Padrão", "admin", "admin",
                    "111.111.111-11", LocalDate.of(1990, 1, 1), "IMD Eventos"));
            organizadores.add(new Organizador(2, "Outra Produtora", "org2", "org2", 
                    "222.222.222-22", LocalDate.of(1985, 6, 15), "Produtora 2"));
            
            ArquivoJson.salvar(ARQ_ORGANIZADORES, organizadores);
        }
    }

    public Usuario buscarPorLogin(String login) {
        for (Organizador o : organizadores) {
            if (o.getLogin().equals(login)) {
                return o;
            }
        }
        for (Cliente c : clientes) {
            if (c.getLogin().equals(login)) {
                return c;
            }
        }
        return null;
    }

    public Cliente buscarClientePorId(int id) {
        for (Cliente c : clientes) {
            if (c.getId() == id) {
                return c;
            }
        }
        for (Organizador o : organizadores) {
            if (o.getId() == id) {
                return o;
            }
        }
        return null;
    }

    public void salvarCliente(Cliente cliente) {
        if (buscarClientePorId(cliente.getId()) == null) {
            clientes.add(cliente);
        }
        ArquivoJson.salvar(ARQ_CLIENTES, clientes);
    }

    public int proximoId() {
        int maior = 0;
        for (Organizador o : organizadores) {
            if (o.getId() > maior) {
                maior = o.getId();
            }
        }
        for (Cliente c : clientes) {
            if (c.getId() > maior) {
                maior = c.getId();
            }
        }
        return maior + 1;
    }
}