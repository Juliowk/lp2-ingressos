package ingressos.testes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import ingressos.exception.IngressoEsgotadoException;
import ingressos.model.ClassificacaoIndicativa;
import ingressos.model.Cliente;
import ingressos.model.Evento;
import ingressos.model.Ingresso;
import ingressos.model.Organizador;
import ingressos.repository.EventoRepository;
import ingressos.repository.IngressoRepository;
import ingressos.repository.UsuarioRepository;
import ingressos.service.AuthService;
import ingressos.service.EventoService;
import ingressos.service.IngressoService;

public class TesteConcorrencia {

    public static void main(String[] args) throws InterruptedException {
        UsuarioRepository usuarios = new UsuarioRepository();
        EventoRepository eventos = new EventoRepository();
        IngressoRepository ingressos = new IngressoRepository();

        AuthService auth = new AuthService(usuarios);
        EventoService eventoService = new EventoService(eventos, ingressos, usuarios);
        IngressoService ingressoService = new IngressoService(eventos, ingressos, usuarios);

        Organizador org = (Organizador) auth.login("admin", "admin");
        Evento show = eventoService.criarEventoPresencial(org, "Show Lotado", LocalDateTime.now().plusDays(10), 20,
                ClassificacaoIndicativa.LIVRE, "IMD");
        eventoService.adicionarLote(org, show.getId(), 40.0, 10);

        List<Cliente> clientes = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            clientes.add(auth.cadastrarCliente("Cliente " + i, "c" + i, "1234", "cpf" + i, LocalDate.of(2000, 1, 1)));
        }

        AtomicInteger vendas = new AtomicInteger();
        AtomicInteger esgotados = new AtomicInteger();
        AtomicInteger erros = new AtomicInteger();
        CountDownLatch largada = new CountDownLatch(1);

        List<Thread> threads = new ArrayList<>();
        for (Cliente cliente : clientes) {
            threads.add(new Thread(() -> {
                try {
                    largada.await();
                    ingressoService.reservarInteira(cliente, show.getId());
                    vendas.incrementAndGet();
                } catch (IngressoEsgotadoException e) {
                    esgotados.incrementAndGet();
                } catch (Exception e) {
                    erros.incrementAndGet();
                    System.out.println("Erro inesperado: " + e);
                }
            }));
        }

        for (Thread thread : threads) {
            thread.start();
        }

        largada.countDown();

        for (Thread thread : threads) {
            thread.join();
        }

        List<Ingresso> doShow = ingressos.listarPorEvento(show.getId());
        Set<Integer> ids = new HashSet<>();

        for (Ingresso ingresso : doShow) {
            ids.add(ingresso.getId());
        }

        System.out.println("Vendas: " + vendas + " (esperado 10)");
        System.out.println("Esgotados: " + esgotados + " (esperado 20)");
        System.out.println("Erros inesperados: " + erros + " (esperado 0)");
        System.out.println("Vendidos no lote: " + eventos.buscarPorId(show.getId()).getLotes().get(0).getVendidos()
                + " (esperado 10)");
        System.out.println(
                "Ingressos salvos: " + doShow.size() + ", ids diferentes: " + ids.size() + " (esperado 10 e 10)");
    }
}