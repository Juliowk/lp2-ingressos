package ingressos.testes;

import java.time.LocalDate;
import java.time.LocalDateTime;

import ingressos.exception.AcessoNegadoException;
import ingressos.exception.DadoInvalidoException;
import ingressos.exception.NaoEncontradoException;
import ingressos.exception.NegocioException;
import ingressos.model.ClassificacaoIndicativa;
import ingressos.model.Cliente;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
import ingressos.model.Organizador;
import ingressos.model.Usuario;
import ingressos.repository.EventoRepository;
import ingressos.repository.IngressoRepository;
import ingressos.repository.UsuarioRepository;
import ingressos.service.AuthService;
import ingressos.service.EventoService;
import ingressos.service.IngressoService;
import ingressos.service.RelatorioService;

public class TesteServicos {
    public static void main(String[] args) {
        UsuarioRepository usuarios = new UsuarioRepository();
        EventoRepository eventos = new EventoRepository();
        IngressoRepository ingressos = new IngressoRepository();

        AuthService auth = new AuthService(usuarios);
        EventoService eventoService = new EventoService(eventos, ingressos, usuarios);
        IngressoService ingressoService = new IngressoService(eventos, ingressos, usuarios);
        RelatorioService relatorioService = new RelatorioService(eventos, ingressos);

        testarAuth(auth);
        testarEventos(eventoService, usuarios);
    }

    private static void testarAuth(AuthService auth) {
        System.out.println("===== J-02: AuthService =====");

        Cliente ana = auth.cadastrarCliente("Ana", "ana", "1234", "111.111.111-11", LocalDate.of(2000, 1, 1));
        System.out.println("OK 1 - cadastrou '" + ana.getLogin() + "' com id " + ana.getId());

        try {
            auth.cadastrarCliente("Outra Ana", "ana", "9999", "222.222.222-22", LocalDate.of(2000, 1, 1));
            System.out.println("FALHOU 2 - aceitou um login repetido");
        } catch (DadoInvalidoException e) {
            System.out.println("OK 2 - login repetido barrado: " + e.getMessage());
        }

        Usuario usuario = auth.login("ana", "1234");
        System.out.println("OK 3 - entrou como " + usuario.getNome());

        try {
            auth.login("ana", "senhaErrada");
            System.out.println("FALHOU 4 - entrou com a senha errada");
        } catch (AcessoNegadoException e) {
            System.out.println("OK 4 - senha errada barrada: " + e.getMessage());
        }
    }

    private static void testarEventos(EventoService eventoService, UsuarioRepository usuarioRepository) {
        System.out.println("===== J-03: EventoService =====");

        Organizador admin = (Organizador) usuarioRepository.buscarPorLogin("admin");
        Organizador org2 = (Organizador) usuarioRepository.buscarPorLogin("org2");

        EventoPresencial show = eventoService.criarEventoPresencial(admin, "Show da turma",
                LocalDateTime.now().plusDays(10), 20, ClassificacaoIndicativa.LIVRE, "Auditorio do IMD");

        System.out.println("OK 1 - criou o presencial '" + show.getNome() + "' com id " + show.getId());

        EventoOnline live = eventoService.criarEventoOnline(admin, "Live de Java", LocalDateTime.now().plusDays(2), 10,
                ClassificacaoIndicativa.DEZOITO_ANOS, "www.algumacoisa.com");

        System.out.println("OK 2 - criou o online '" + live.getNome() + "' com id " + live.getId());

        eventoService.adicionarLote(admin, show.getId(), 40, 2);
        int lotes = eventoService.buscarEvento(show.getId()).getLotes().size();

        if (lotes == 1)
            System.out.println("OK 3 - o show ganhou o lote 1 (R$ 40 x 2)");
        else
            System.out.println("FALHOU 3 - o show tem " + lotes + " lotes (esperado 1)");

        try {
            eventoService.adicionarLote(admin, show.getId(), 30, 5);
            System.out.println("FALHOU 4 - aceitou um lote mais barato que o anterior (RN05)");
        } catch (NegocioException e) {
            System.out.println("OK 4 - RN05 barrada: " + e.getMessage());
        }

        eventoService.adicionarLote(admin, show.getId(), 60, 13);
        lotes = eventoService.buscarEvento(show.getId()).getLotes().size();

        if (lotes == 2)
            System.out.println("OK 5 - o show ganhou o lote 2 (R$ 60 x 13)");
        else
            System.out.println("FALHOU 5 - o show tem " + lotes + " lotes (esperado 2)");

        try {
            eventoService.adicionarLote(admin, show.getId(), 60, 4);
            System.out.println("FALHOU 6 - aceitou lotes acima da capacidade (RN06)");
        } catch (NegocioException e) {
            System.out.println("OK 6 - RN06 barrada: " + e.getMessage());
        }

        try {
            eventoService.adicionarLote(org2, show.getId(), 80, 1);
            System.out.println("FALHOU 7 - outro organizador adicionou lote no evento do admin");

        } catch (AcessoNegadoException e) {
            System.out.println("OK 7 - organizador errado barrado: " + e.getMessage());
        }

        try {
            eventoService.buscarEvento(999);
            System.out.println("FALHOU 8 - achou um evento que não existe");
        } catch (NaoEncontradoException e) {
            System.out.println("OK 8 - evento inexistente barrado: " + e.getMessage());
        }

        int disponiveis = eventoService.listarDisponiveis().size();
        if (disponiveis == 2)
            System.out.println("OK 9 - listarDisponiveis trouxe os 2 eventos");
        else
            System.out.println("FALHOU 9 - listarDisponiveis trouxe " + disponiveis + " (esperado 2)");

        int doAdmin = eventoService.listarDoOrganizador(admin).size();
        int doOrg2 = eventoService.listarDoOrganizador(org2).size();

        if (doAdmin == 2 && doOrg2 == 0)
            System.out.println("OK 10 - admin tem 2 eventos e org2 tem 0");
        else
            System.out.println(
                    "FALHOU 10 - admin tem " + doAdmin + " (esperado 2) e org2 tem " + doOrg2 + " (esperado 0)");

    }
}
