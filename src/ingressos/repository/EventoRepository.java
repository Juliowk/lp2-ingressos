package ingressos.repository;

import com.google.gson.reflect.TypeToken;
import ingressos.model.Evento;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
import java.util.ArrayList;
import java.util.List;

public class EventoRepository {

    private static final String ARQ_PRESENCIAIS = "dados/eventos_presenciais.json";
    private static final String ARQ_ONLINE = "dados/eventos_online.json";

    private final List<EventoPresencial> presenciais;
    private final List<EventoOnline> online;

    public EventoRepository() {
        presenciais = ArquivoJson.carregar(ARQ_PRESENCIAIS,
                new TypeToken<List<EventoPresencial>>(){}.getType());
        online = ArquivoJson.carregar(ARQ_ONLINE, 
                new TypeToken<List<EventoOnline>>(){}.getType());
    }

    public List<Evento> listarTodos() {
        List<Evento> todos = new ArrayList<>();
        todos.addAll(presenciais);
        todos.addAll(online);
        return todos;
    }

    public Evento buscarPorId(int id) {
        for (Evento e : listarTodos()) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }

    public void salvar(Evento evento) {
        if (buscarPorId(evento.getId()) == null) {
            if (evento instanceof EventoPresencial p) {
                presenciais.add(p);
            } else if (evento instanceof EventoOnline o) {
                online.add(o);
            }
        }
        ArquivoJson.salvar(ARQ_PRESENCIAIS, presenciais);
        ArquivoJson.salvar(ARQ_ONLINE, online);
    }

    public void remover(int id) {
        presenciais.removeIf(e -> e.getId() == id);
        online.removeIf(e -> e.getId() == id);
        ArquivoJson.salvar(ARQ_PRESENCIAIS, presenciais);
        ArquivoJson.salvar(ARQ_ONLINE, online);
    }

    public int proximoId() {
        int maior = 0;
        for (Evento e : listarTodos()) {
            if (e.getId() > maior) {
                maior = e.getId();
            }
        }
        return maior + 1;
    }
}
