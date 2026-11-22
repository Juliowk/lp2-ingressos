package ingressos.repository;

import com.google.gson.reflect.TypeToken;
import ingressos.model.Ingresso;
import ingressos.model.IngressoCortesia;
import ingressos.model.IngressoInteira;
import ingressos.model.IngressoMeia;
import java.util.ArrayList;
import java.util.List;

public class IngressoRepository {

    private static final String ARQ_INTEIRA = "dados/ingressos_inteira.json";
    private static final String ARQ_MEIA = "dados/ingressos_meia.json";
    private static final String ARQ_CORTESIA = "dados/ingressos_cortesia.json";

    private final List<IngressoInteira> inteiras;
    private final List<IngressoMeia> meias;
    private final List<IngressoCortesia> cortesias;

    public IngressoRepository() {
        inteiras = ArquivoJson.carregar(ARQ_INTEIRA, 
                new TypeToken<List<IngressoInteira>>(){}.getType());
        meias = ArquivoJson.carregar(ARQ_MEIA, 
                new TypeToken<List<IngressoMeia>>(){}.getType());
        cortesias = ArquivoJson.carregar(ARQ_CORTESIA, 
                new TypeToken<List<IngressoCortesia>>(){}.getType());
    }

    public List<Ingresso> listarTodos() {
        List<Ingresso> todos = new ArrayList<>();
        todos.addAll(inteiras);
        todos.addAll(meias);
        todos.addAll(cortesias);
        return todos;
    }

    public Ingresso buscarPorId(int id) {
        for (Ingresso i : listarTodos()) {
            if (i.getId() == id) {
                return i;
            }
        }
        return null;
    }

    public List<Ingresso> listarPorEvento(int eventoId) {
        List<Ingresso> resultado = new ArrayList<>();
        for (Ingresso i : listarTodos()) {
            if (i.getEventoId() == eventoId) {
                resultado.add(i);
            }
        }
        return resultado;
    }

    public List<Ingresso> listarPorCliente(int clienteId) {
        List<Ingresso> resultado = new ArrayList<>();
        for (Ingresso i : listarTodos()) {
            if (i.getClienteId() == clienteId) {
                resultado.add(i);
            }
        }
        return resultado;
    }

    public void salvar(Ingresso ingresso) {
        if (buscarPorId(ingresso.getId()) == null) {
            if (ingresso instanceof IngressoInteira inteira) {
                inteiras.add(inteira);
            } else if (ingresso instanceof IngressoMeia meia) {
                meias.add(meia);
            } else if (ingresso instanceof IngressoCortesia cortesia) {
                cortesias.add(cortesia);
            }
        }
        ArquivoJson.salvar(ARQ_INTEIRA, inteiras);
        ArquivoJson.salvar(ARQ_MEIA, meias);
        ArquivoJson.salvar(ARQ_CORTESIA, cortesias);
    }

    public int proximoId() {
        int maior = 0;
        for (Ingresso i : listarTodos()) {
            if (i.getId() > maior) {
                maior = i.getId();
            }
        }
        return maior + 1;
    }
}
