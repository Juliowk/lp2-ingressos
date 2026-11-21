package ingressos.repository;

import com.google.gson.*;
import ingressos.exception.PersistenciaException;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ArquivoJson {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDateTime.class, 
                    (JsonSerializer<LocalDateTime>) (valor, tipo, ctx) -> new JsonPrimitive(valor.toString()))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonDeserializer<LocalDateTime>) (json, tipo, ctx) -> LocalDateTime.parse(json.getAsString()))
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (valor, tipo, ctx) -> new JsonPrimitive(valor.toString()))
            .registerTypeAdapter(LocalDate.class,
                    (JsonDeserializer<LocalDate>) (json, tipo, ctx) -> LocalDate.parse(json.getAsString()))
                .create();

    public static <T> void salvar(String caminho, List<T> lista) {
        try {
            Path arquivo = Path.of(caminho);
            Files.createDirectories(arquivo.getParent());
            Files.writeString(arquivo, GSON.toJson(lista));
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao salvar " + caminho + ": " + e.getMessage());
        }
    }

    public static <T> List<T> carregar(String caminho, Type tipoDaLista) {
        Path arquivo = Path.of(caminho);
        if (!Files.exists(arquivo)) {
            return new ArrayList<>();
        }
        try {
            List<T> lista = GSON.fromJson(Files.readString(arquivo), tipoDaLista);
            return lista == null ? new ArrayList<>() : lista;
        } catch (IOException | JsonParseException e) {
            throw new PersistenciaException("Erro ao ler " + caminho + ": " + e.getMessage());
        }
    }
}
