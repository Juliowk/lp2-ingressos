package ingressos.testes;

import java.time.LocalDate;
import java.time.LocalDateTime;

import ingressos.exception.AcessoNegadoException;
import ingressos.exception.DadoInvalidoException;
import ingressos.exception.LimiteIngressosException;
import ingressos.exception.NaoEncontradoException;
import ingressos.exception.NegocioException;
import ingressos.model.ClassificacaoIndicativa;
import ingressos.model.Cliente;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
import ingressos.model.Ingresso;
import ingressos.model.Organizador;
import ingressos.model.TipoComprovante;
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
        EventoPresencial show = testarEventos(eventoService, usuarios);
        testarIngressos(ingressoService, auth, usuarios, show);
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

    private static EventoPresencial testarEventos(EventoService eventoService, UsuarioRepository usuarioRepository) {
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

        return show;
    }

    private static void testarIngressos(IngressoService ingressoService, AuthService auth, UsuarioRepository usuarios,
            EventoPresencial show) {
        System.out.println("===== J-04: reservar ingresso =====");

        Cliente ana = (Cliente) usuarios.buscarPorLogin("ana");
        Cliente bia = auth.cadastrarCliente("Bia", "bia", "1234", "333.333.333-33", LocalDate.of(2000, 1, 1));
        Organizador admin = (Organizador) usuarios.buscarPorLogin("admin");
        Organizador org2 = (Organizador) usuarios.buscarPorLogin("org2");

        Ingresso primeiro = ingressoService.reservarInteira(ana, show.getId());
        Ingresso segundo = ingressoService.reservarInteira(ana, show.getId());

        if (primeiro.getNumeroLote() == 1 && segundo.getNumeroLote() == 1)
            System.out.println(
                    "OK 1 - as duas primeiras reservas ficaram no lote 1 (R$ " + primeiro.getPrecoLote() + ")");
        else
            System.out.println(
                    "FALHOU 1 - ficaram nos lotes " + primeiro.getNumeroLote() + " e " + segundo.getNumeroLote()
                            + " (esperado 1 e 1)");

        Ingresso terceiro = ingressoService.reservarInteira(ana, show.getId());

        if (terceiro.getNumeroLote() == 2 && terceiro.getPrecoLote() == 60)
            System.out.println("OK 2 - virada de lote: a terceira reserva foi para o lote 2, R$ 60 (RN04)");
        else
            System.out.println("FALHOU 2 - a terceira ficou no lote " + terceiro.getNumeroLote() + " por R$ "
                    + terceiro.getPrecoLote() + " (esperado lote 2, R$ 60)");

        ingressoService.reservarInteira(ana, show.getId());
        System.out.println("OK 3 - a quarta reserva da ana foi aceita");

        try {
            ingressoService.reservarInteira(ana, show.getId());
            System.out.println("FALHOU 4 - aceitou o quinto ingresso da ana (RN03)");
        } catch (LimiteIngressosException e) {
            System.out.println("OK 4 - RN03 barrada: " + e.getMessage());
        }

        int vendidosAntes = show.totalVendidos();
        try {
            ingressoService.reservarMeia(bia, show.getId(), TipoComprovante.ESTUDANTE, "");
            System.out.println("FALHOU 5 - aceitou meia sem comprovante (RN07)");
        } catch (DadoInvalidoException e) {
            if (show.totalVendidos() == vendidosAntes)
                System.out.println("OK 5 - meia sem comprovante barrada e a vaga nao foi gasta: " + e.getMessage());
            else
                System.out.println("FALHOU 5 - barrou a meia, mas gastou a vaga (vendidos: " + vendidosAntes + " -> "
                        + show.totalVendidos() + ")");
        }

        Ingresso meia = ingressoService.reservarMeia(bia, show.getId(), TipoComprovante.ESTUDANTE, "2024001");

        if (meia.calcularValor() == 30)
            System.out.println("OK 6 - a meia do lote 2 custa R$ 30 (RN07)");
        else
            System.out.println("FALHOU 6 - a meia custa R$ " + meia.calcularValor() + " (esperado R$ 30)");

        try {
            ingressoService.reservarInteira(admin, show.getId());
            System.out.println("FALHOU 7 - o admin comprou ingresso do proprio evento (RN20)");
        } catch (NegocioException e) {
            System.out.println("OK 7 - RN20 barrada: " + e.getMessage());
        }

        Ingresso doOrg2 = ingressoService.reservarInteira(org2, show.getId());
        System.out.println("OK 8 - org2 comprou no show do admin (ingresso " + doOrg2.getId() + ")");

        try {
            ingressoService.reservarInteira(ana, 999);
            System.out.println("FALHOU 9 - reservou num evento que nao existe");
        } catch (NaoEncontradoException e) {
            System.out.println("OK 9 - evento inexistente barrado: " + e.getMessage());
        }
    }
}
