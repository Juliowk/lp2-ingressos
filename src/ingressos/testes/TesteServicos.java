package ingressos.testes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import ingressos.exception.AcessoNegadoException;
import ingressos.exception.DadoInvalidoException;
import ingressos.exception.IdadeMinimaException;
import ingressos.exception.IngressoEsgotadoException;
import ingressos.exception.LimiteIngressosException;
import ingressos.exception.NaoEncontradoException;
import ingressos.exception.NegocioException;
import ingressos.exception.PagamentoRecusadoException;
import ingressos.exception.TransicaoInvalidaException;
import ingressos.model.CartaoCredito;
import ingressos.model.ClassificacaoIndicativa;
import ingressos.model.Cliente;
import ingressos.model.Evento;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
import ingressos.model.FormaPagamento;
import ingressos.model.Ingresso;
import ingressos.model.IngressoCortesia;
import ingressos.model.IngressoInteira;
import ingressos.model.IngressoMeia;
import ingressos.model.Lote;
import ingressos.model.Organizador;
import ingressos.model.Pagamento;
import ingressos.model.Pix;
import ingressos.model.StatusIngresso;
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
        testarPagamento(ingressoService, ingressos, usuarios, show);
        testarCancelarETransferir(ingressoService, eventoService, usuarios, show);
        testarCortesiaECheckin(ingressoService, eventoService, usuarios, show);
        testarEventoParte2(eventoService, ingressoService, usuarios, show);
        testarRelatorio(relatorioService, eventoService, ingressoService, usuarios);
        testarIdadeERecomendacao(auth, eventoService, ingressoService, usuarios);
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

    private static void testarPagamento(IngressoService ingressoService, IngressoRepository ingressos,
            UsuarioRepository usuarios, EventoPresencial show) {

        System.out.println("===== J-05: pagar, listar e expirar =====");

        Cliente ana = (Cliente) usuarios.buscarPorLogin("ana");
        Cliente bia = (Cliente) usuarios.buscarPorLogin("bia");

        List<Ingresso> daAna = ingressoService.listarDoCliente(ana);

        if (daAna.size() == 4)
            System.out.println("OK 1 - listarDoCliente trouxe os 4 ingressos da ana");
        else
            System.out.println("FALHOU 1 - listarDoCliente trouxe " + daAna.size() + " (esperado 4)");

        Ingresso primeiro = daAna.get(0);
        Pagamento recibo = ingressoService.pagar(ana, primeiro.getId(), new Pix());

        if (Math.abs(recibo.getValor() - 38.0) < 0.001 && primeiro.getStatus() == StatusIngresso.PAGO)
            System.out.println("OK 2 - inteira de R$ 40 paga no Pix por R$ " + recibo.getValor() + " e ficou PAGO");
        else
            System.out.println("FALHOU 2 - recibo de R$ " + recibo.getValor() + " e status " + primeiro.getStatus()
                    + " (esperado R$ 38.0 e PAGO)");

        try {
            ingressoService.pagar(ana, primeiro.getId(), new Pix());
            System.out.println("FALHOU 3 - pagou o mesmo ingresso duas vezes");
        } catch (TransicaoInvalidaException e) {
            System.out.println("OK 3 - pagar de novo barrado: " + e.getMessage());
        }

        try {
            ingressoService.pagar(bia, daAna.get(1).getId(), new Pix());
            System.out.println("FALHOU 4 - a bia pagou um ingresso da ana");
        } catch (AcessoNegadoException e) {
            System.out.println("OK 4 - ingresso de outra pessoa barrado: " + e.getMessage());
        }

        Ingresso meia = ingressoService.listarDoCliente(bia).get(0);

        try {
            ingressoService.pagar(bia, meia.getId(), new CartaoCredito("1234567812345678", "Bia", 6));
            System.out.println("FALHOU 5 - aceitou parcela menor que R$ 10");
        } catch (PagamentoRecusadoException e) {
            if (meia.getStatus() == StatusIngresso.RESERVADO)
                System.out.println("OK 5 - cartao recusado e a meia continua reservado: " + e.getMessage());
            else
                System.out.println("FALHOU 5 - recusou, mas o status virou " + meia.getStatus());
        }

        Lote lote2 = show.buscarLote(2);
        lote2.ocuparVaga();
        IngressoInteira antiga = new IngressoInteira(ingressos.proximoId(), show.getId(), bia.getId(), 2, 60,
                LocalDateTime.now().minusMinutes(11));

        ingressos.salvar(antiga);
        int vendidosAntes = lote2.getVendidos();
        int expiradas = ingressoService.expirarReservasVencidas();

        if (expiradas == 1 && antiga.getStatus() == StatusIngresso.EXPIRADO && lote2.getVendidos() == vendidosAntes - 1)
            System.out.println("OK 6 - a reserva de 11 minutos atras expirou e devolveu a vaga (vendidos: "
                    + vendidosAntes + " -> " + lote2.getVendidos() + ")");
        else
            System.out.println("FALHOU 6 - expiradas: " + expiradas + ", status: " + antiga.getStatus()
                    + ", vendidos: " + vendidosAntes + " -> " + lote2.getVendidos());
    }

    private static void testarCancelarETransferir(IngressoService ingressoService, EventoService eventoService,
            UsuarioRepository usuarios, EventoPresencial show) {
        System.out.println("===== J-06: cancelar e transferir =====");

        Cliente ana = (Cliente) usuarios.buscarPorLogin("ana");
        Cliente bia = (Cliente) usuarios.buscarPorLogin("bia");
        Organizador admin = (Organizador) usuarios.buscarPorLogin("admin");

        List<Ingresso> daAna = ingressoService.listarDoCliente(ana);
        Ingresso pago = daAna.get(0);
        Ingresso reservado = daAna.get(1);
        Lote lote1 = show.buscarLote(1);

        int vendidosAntes = lote1.getVendidos();
        double devolvido = ingressoService.cancelar(ana, pago.getId());

        if (Math.abs(devolvido - 38.0) < 0.001 && pago.getStatus() == StatusIngresso.CANCELADO
                && lote1.getVendidos() == vendidosAntes - 1)
            System.out.println(
                    "OK 1 - presencial daqui a 10 dias devolveu 100% (R$ " + devolvido + ") e a vaga voltou ao lote 1");
        else
            System.out.println("FALHOU 1 devolveu R$ " + devolvido + ", status " + pago.getStatus() + ", vendidos "
                    + vendidosAntes + " -> " + lote1.getVendidos() + " (esperado R$ 38.0 e CANCELADO)");

        devolvido = ingressoService.cancelar(ana, reservado.getId());

        if (devolvido == 0.0 && reservado.getStatus() == StatusIngresso.CANCELADO)
            System.out.println("OK 2 - cancelar uma reserva nao paga devolve R$ 0");
        else
            System.out.println("FALHOU 2 - devolveu R$ " + devolvido + " e status " + reservado.getStatus());

        try {
            ingressoService.cancelar(ana, reservado.getId());
            System.out.println("FALHOU 3 - cancelou o mesmo ingresso duas vezes");
        } catch (TransicaoInvalidaException e) {
            System.out.println("OK 3 - cancelar de novo barrado: " + e.getMessage());
        }

        EventoPresencial palestra = eventoService.criarEventoPresencial(admin, "Palestra",
                LocalDateTime.now().plusDays(3), 10, ClassificacaoIndicativa.LIVRE, "Sala A");

        eventoService.adicionarLote(admin, palestra.getId(), 40.0, 5);
        Ingresso daPalestra = ingressoService.reservarInteira(ana, palestra.getId());
        ingressoService.pagar(ana, daPalestra.getId(), new Pix());
        devolvido = ingressoService.cancelar(ana, daPalestra.getId());

        if (Math.abs(devolvido - 19.0) < 0.001)
            System.out.println("OK 4 - presencial daqui a 3 dias devolveu 50% (R$ " + devolvido + ")");
        else
            System.out.println("FALHOU 4 - devolveu R$ " + devolvido + " (esperado R$ 19.0)");

        Ingresso inteira = daAna.get(2);
        ingressoService.pagar(ana, inteira.getId(), new Pix());
        ingressoService.transferir(ana, inteira.getId(), "bia");

        if (inteira.getClienteId() == bia.getId())
            System.out.println("OK 5 - a inteira paga passou da ana para a bia");
        else
            System.out.println("FALHOU 5 - o ingresso continua com o cliente " + inteira.getClienteId());

        try {
            ingressoService.transferir(bia, inteira.getId(), "ana");
            System.out.println("FALHOU 6 - transferiu a mesma inteira duas vezes (RN11)");
        } catch (NegocioException e) {
            System.out.println("OK 6 - segunda transferencia barrada: " + e.getMessage());
        }

        Ingresso meia = null;
        for (Ingresso ingresso : ingressoService.listarDoCliente(bia)) {
            if (ingresso instanceof IngressoMeia)
                meia = ingresso;
        }

        try {
            ingressoService.transferir(bia, meia.getId(), "ana");
            System.out.println("FALHOU 7 - transferiu uma meia (RN11)");
        } catch (NegocioException e) {
            System.out.println("OK 7 - meia nao se transfere: " + e.getMessage());
        }

        try {
            ingressoService.transferir(ana, daAna.get(3).getId(), "fulano");
            System.out.println("FALHOU 8 - transferiu para um login que nao existe");
        } catch (NaoEncontradoException e) {
            System.out.println("OK 8 - destino inexistente barrado: " + e.getMessage());
        }
    }

    private static void testarCortesiaECheckin(IngressoService ingressoService, EventoService eventoService,
            UsuarioRepository usuarios, EventoPresencial show) {
        System.out.println("===== J-07: cortesia e check-in =====");

        Cliente ana = (Cliente) usuarios.buscarPorLogin("ana");
        Cliente bia = (Cliente) usuarios.buscarPorLogin("bia");
        Organizador admin = (Organizador) usuarios.buscarPorLogin("admin");
        Organizador org2 = (Organizador) usuarios.buscarPorLogin("org2");

        Ingresso cortesia = ingressoService.emitirCortesia(admin, show.getId(), "ana", "Convidada");

        if (cortesia instanceof IngressoCortesia && cortesia.getStatus() == StatusIngresso.PAGO
                && cortesia.getPagamento().getValor() == 0.0
                && cortesia.getPagamento().getForma() == FormaPagamento.CORTESIA)
            System.out.println("OK 1 - cortesia emitida para a ana: ja nasce PAGO, R$ 0, forma CORTESIA");
        else
            System.out.println("FALHOU 1 - status " + cortesia.getStatus() + ", pagamento " + cortesia.getPagamento());

        try {
            ingressoService.emitirCortesia(org2, show.getId(), "bia", "Amiga");
            System.out.println("FALHOU 2 - org2 emitiu cortesia no show do admin (RN08)");
        } catch (AcessoNegadoException e) {
            System.out.println("OK 2 - so o dono emite cortesia: " + e.getMessage());
        }

        try {
            ingressoService.emitirCortesia(admin, show.getId(), "fulano", "Imprensa");
            System.out.println("FALHOU 3 - emitiu cortesia para um login que nao existe");
        } catch (NaoEncontradoException e) {
            System.out.println("OK 3 - cliente inexistente barrado: " + e.getMessage());
        }

        ingressoService.emitirCortesia(admin, show.getId(), "bia", "Imprensa");
        System.out.println("OK 4 - segunda cortesia (bia) aceita");

        try {
            ingressoService.emitirCortesia(admin, show.getId(), "ana", "Mais uma");
            System.out.println("FALHOU 5 - aceitou a terceira cortesia num evento de capacidade 20 (RN08)");
        } catch (IngressoEsgotadoException e) {
            System.out.println("OK 5 - RN08 barrada: " + e.getMessage());
        }

        EventoPresencial aula = eventoService.criarEventoPresencial(admin, "Aula de hoje",
                LocalDate.now().atTime(23, 59), 10, ClassificacaoIndicativa.LIVRE, "Sala B");

        eventoService.adicionarLote(admin, aula.getId(), 40.0, 5);

        Ingresso daAula = ingressoService.reservarInteira(ana, aula.getId());
        ingressoService.pagar(ana, daAula.getId(), new Pix());

        try {
            ingressoService.fazerCheckIn(org2, daAula.getId());
            System.out.println("FALHOU 6 - org2 fez check-in no evento do admin (RN13)");
        } catch (AcessoNegadoException e) {
            System.out.println("OK 6 - so o dono faz check-in: " + e.getMessage());
        }

        ingressoService.fazerCheckIn(admin, daAula.getId());

        if (daAula.getStatus() == StatusIngresso.UTILIZADO)
            System.out.println("OK 7 - check-in de ingresso pago num evento de hoje: UTILIZADO");
        else
            System.out.println("FALHOU 7 - status: " + daAula.getStatus() + " (esperado UTILIZADO)");

        try {
            ingressoService.fazerCheckIn(admin, daAula.getId());
            System.out.println("FALHOU 8 - o mesmo ingresso entrou duas vezes (RN10)");
        } catch (TransicaoInvalidaException e) {
            System.out.println("OK 8 - check-in repetido barrado: " + e.getMessage());
        }

        Ingresso naoPago = ingressoService.reservarInteira(bia, aula.getId());

        try {
            ingressoService.fazerCheckIn(admin, naoPago.getId());
            System.out.println("FALHOU 9 - ingresso so reservado entrou (RN10)");
        } catch (TransicaoInvalidaException e) {
            System.out.println("OK 9 - ingresso nao pago barrado: " + e.getMessage());
        }

        try {
            ingressoService.fazerCheckIn(admin, cortesia.getId());
            System.out.println("FALHOU 10 - check-in aceito 10 dias antes do show (RN10)");
        } catch (NegocioException e) {
            System.out.println("OK 10 - check-in fora do dia barrado: " + e.getMessage());
        }

        try {
            ingressoService.fazerCheckIn(admin, 999);
            System.out.println("FALHOU 11 - fez check-in de um ingresso que nao existe");
        } catch (NaoEncontradoException e) {
            System.out.println("OK 11 - ingresso inexistente barrado: " + e.getMessage());
        }
    }

    private static void testarEventoParte2(EventoService eventoService, IngressoService ingressoService,
            UsuarioRepository usuarios, EventoPresencial show) {

        System.out.println("===== J-08: editar, remover e cancelar evento =====");

        Cliente ana = (Cliente) usuarios.buscarPorLogin("ana");
        Cliente bia = (Cliente) usuarios.buscarPorLogin("bia");
        Organizador admin = (Organizador) usuarios.buscarPorLogin("admin");
        Organizador org2 = (Organizador) usuarios.buscarPorLogin("org2");

        EventoPresencial oficina = eventoService.criarEventoPresencial(admin, "Oficina",
                LocalDateTime.now().plusDays(5), 10, ClassificacaoIndicativa.LIVRE, "Lab 1");
        LocalDateTime novaData = LocalDateTime.now().plusDays(7);
        eventoService.editarEvento(admin, oficina.getId(), "Oficina de Git", novaData);

        Evento editado = eventoService.buscarEvento(oficina.getId());
        if (editado.getNome().equals("Oficina de Git") && editado.getDataHora().equals(novaData))
            System.out.println("OK 1 - evento editado: nome e data novos");
        else
            System.out.println("FALHOU 1 - nome '" + editado.getNome() + "' data " + editado.getDataHora());

        try {
            eventoService.editarEvento(org2, oficina.getId(), "Hackeado", novaData);
            System.out.println("FALHOU 2 - org2 editou o evento do admin");
        } catch (AcessoNegadoException e) {
            System.out.println("OK 2 - so o dono edita: " + e.getMessage());
        }

        try {
            eventoService.editarEvento(admin, oficina.getId(), "Oficina", LocalDateTime.now().minusDays(1));
            System.out.println("FALHOU 3 - aceitou uma data no passado");
        } catch (DadoInvalidoException e) {
            System.out.println("OK 3 - data no passado barrada: " + e.getMessage());
        }

        eventoService.removerEvento(admin, oficina.getId());
        try {
            eventoService.buscarEvento(oficina.getId());
            System.out.println("FALHOU 4 - o evento sem vendas continua la depois de removido");
        } catch (NaoEncontradoException e) {
            System.out.println("OK 4 - evento sem vendas removido");
        }

        try {
            eventoService.removerEvento(admin, show.getId());
            System.out.println("FALHOU 5 - removeu um evento com ingressos (RN14)");
        } catch (NegocioException e) {
            System.out.println("OK 5 - RN14 barrada: " + e.getMessage());
        }

        EventoPresencial festa = eventoService.criarEventoPresencial(admin, "Festa", LocalDateTime.now().plusDays(4),
                10, ClassificacaoIndicativa.LIVRE, "Patio");
        eventoService.adicionarLote(admin, festa.getId(), 40.0, 5);

        Ingresso pago = ingressoService.reservarInteira(ana, festa.getId());
        ingressoService.pagar(ana, pago.getId(), new Pix());

        Ingresso reservado = ingressoService.reservarInteira(bia, festa.getId());

        try {
            eventoService.cancelarEvento(org2, festa.getId());
            System.out.println("FALHOU 6 - org2 cancelou o evento do admin");
        } catch (AcessoNegadoException e) {
            System.out.println("OK 6 - so o dono cancela: " + e.getMessage());
        }

        int cancelados = eventoService.cancelarEvento(admin, festa.getId());

        if (cancelados == 2 && pago.getStatus() == StatusIngresso.CANCELADO
                && reservado.getStatus() == StatusIngresso.CANCELADO
                && Math.abs(pago.getPagamento().getValorReembolsado() - 38.0) < 0.001)
            System.out.println("OK 7 - festa cancelada: 2 ingressos cancelados e o pago recebeu 100% (R$ "
                    + pago.getPagamento().getValorReembolsado() + ") (RN12)");
        else
            System.out.println("FALHOU 7 - cancelados " + cancelados + ", status " + pago.getStatus() + " e "
                    + reservado.getStatus() + ", reembolso R$ " + pago.getPagamento().getValorReembolsado());

        try {
            eventoService.cancelarEvento(admin, festa.getId());
            System.out.println("FALHOU 8 - cancelou o mesmo evento duas vezes");
        } catch (TransicaoInvalidaException e) {
            System.out.println("OK 8 - cancelar de novo barrado: " + e.getMessage());
        }

        try {
            ingressoService.reservarInteira(ana, festa.getId());
            System.out.println("FALHOU 9 - vendeu ingresso de um evento cancelado");
        } catch (NegocioException e) {
            System.out.println("OK 9 - evento cancelado nao vende mais: " + e.getMessage());
        }
    }

    private static void testarRelatorio(RelatorioService relatorioService, EventoService eventoService,
            IngressoService ingressoService,
            UsuarioRepository usuarios) {
        System.out.println("===== J-09: relatorio de vendas =====");

        Cliente ana = (Cliente) usuarios.buscarPorLogin("ana");
        Cliente bia = (Cliente) usuarios.buscarPorLogin("bia");
        Organizador admin = (Organizador) usuarios.buscarPorLogin("admin");
        Organizador org2 = (Organizador) usuarios.buscarPorLogin("org2");

        EventoPresencial feira = eventoService.criarEventoPresencial(admin, "Feira de Ciencias",
                LocalDateTime.now().plusDays(10), 10, ClassificacaoIndicativa.LIVRE, "Ginasio");

        eventoService.adicionarLote(admin, feira.getId(), 40.0, 2);
        eventoService.adicionarLote(admin, feira.getId(), 60, 3);

        Ingresso i1 = ingressoService.reservarInteira(ana, feira.getId());
        ingressoService.pagar(ana, i1.getId(), new Pix());

        Ingresso i2 = ingressoService.reservarMeia(bia, feira.getId(), TipoComprovante.ESTUDANTE, "2024001");
        ingressoService.pagar(bia, i2.getId(), new CartaoCredito("1234567812345678", "Bia", 1));

        Ingresso i3 = ingressoService.reservarInteira(ana, feira.getId());
        ingressoService.pagar(ana, i3.getId(), new CartaoCredito("1234567812345678", "Ana", 3));

        ingressoService.cancelar(ana, i3.getId());
        ingressoService.reservarInteira(bia, feira.getId());
        ingressoService.emitirCortesia(admin, feira.getId(), "ana", "Convidada");

        String texto = relatorioService.relatorioDeVendas(admin, feira.getId());
        System.out.println(texto);

        if (texto.contains("Lote 1:  2/2  vendidos a R$ 40,00") && texto.contains("Lote 2:  1/3  vendidos a R$ 60,00"))
            System.out.println("OK 1 - lotes: 2/2 no lote 1 e 1/3 no lote 2 (o cancelado devolveu a vaga)");
        else
            System.out.println("FALHOU 1 - linhas dos lotes erradas");

        if (texto.contains("Por tipo (ativos): Inteira 2 | Meia 1 | Cortesia 1"))
            System.out.println("OK 2 - por tipo: so conta os ativos");
        else
            System.out.println("FALHOU 2 - contagem por tipo errada");

        if (texto.contains("Por status: RESERVADO 1 | PAGO 3 | UTILIZADO 0 | CANCELADO 1 | EXPIRADO 0"))
            System.out.println("OK 3 - por status");
        else
            System.out.println("FALHOU 3 - contagem por status errada");

        if (texto.contains("Por forma de pagamento: PIX 1 | CARTAO 2 | CORTESIA 1"))
            System.out.println("OK 4 - por forma de pagamento (o cancelado continua contando como CARTAO)");
        else
            System.out.println("FALHOU 4 - contagem por forma de pagamento errada");

        if (texto.contains("Receita bruta: R$ 118,00 | Reembolsado: R$ 60,00 | Receita líquida: R$ 58,00"))
            System.out.println("OK 5 - receita: 38 + 20 + 60 + 0 = 118, menos 60 devolvidos = 58");
        else
            System.out.println("FALHOU 5 - valores de receita errados");

        if (texto.contains("Ocupação: 4/10 (40%)"))
            System.out.println("OK 6 - ocupacao: 4 ativos de 10");
        else
            System.out.println("FALHOU 6 - ocupacao errada");

        try {
            relatorioService.relatorioDeVendas(org2, feira.getId());
            System.out.println("FALHOU 7 - org2 viu o relatorio do evento do admin");
        } catch (AcessoNegadoException e) {
            System.out.println("OK 7 - so o dono ve o relatorio: " + e.getMessage());
        }

        try {
            relatorioService.relatorioDeVendas(admin, 999);
            System.out.println("FALHOU 8 - gerou relatorio de um evento que nao existe");
        } catch (NaoEncontradoException e) {
            System.out.println("OK 8 - evento inexistente barrado: " + e.getMessage());
        }
    }

    private static void testarIdadeERecomendacao(AuthService auth, EventoService eventoService,
            IngressoService ingressoService, UsuarioRepository usuarios) {
        System.out.println("===== J-13: idade e recomendacao =====");

        Organizador admin = (Organizador) usuarios.buscarPorLogin("admin");
        Cliente teen = auth.cadastrarCliente("Teen", "teen", "1234", "333.333.333-33", LocalDate.of(2012, 5, 10));

        EventoPresencial festa = eventoService.criarEventoPresencial(admin, "Festa 18+",
                LocalDateTime.now().plusDays(15), 50, ClassificacaoIndicativa.DEZOITO_ANOS, "Boate");
        eventoService.adicionarLote(admin, festa.getId(), 80.0, 40);

        if (!eventoService.recomendarEventos(teen).contains(festa))
            System.out.println("OK 1 - evento de 18 anos nao aparece para quem nasceu em 2012");
        else
            System.out.println("FALHOU 1 - recomendou evento 18+ para menor de idade");

        try {
            ingressoService.reservarInteira(teen, festa.getId());
            System.out.println("FALHOU 2 - menor de idade reservou evento 18+");
        } catch (IdadeMinimaException e) {
            System.out.println("OK 2 - reserva barrada: " + e.getMessage());
        }

        EventoPresencial a = eventoService.criarEventoPresencial(admin, "Evento A",
                LocalDateTime.now().plusDays(20), 50, ClassificacaoIndicativa.LIVRE, "Praca");
        eventoService.adicionarLote(admin, a.getId(), 30.0, 40);
        EventoPresencial b = eventoService.criarEventoPresencial(admin, "Evento B",
                LocalDateTime.now().plusDays(20), 50, ClassificacaoIndicativa.LIVRE, "Parque");
        eventoService.adicionarLote(admin, b.getId(), 30.0, 40);

        try {
            ingressoService.reservarMeia(teen, a.getId(), TipoComprovante.IDOSO, "000");
            System.out.println("FALHOU 3 - adolescente conseguiu meia de idoso");
        } catch (DadoInvalidoException e) {
            System.out.println("OK 3 - meia de idoso barrada: " + e.getMessage());
        }

        Cliente jovem1 = auth.cadastrarCliente("Jovem 1", "jovem1", "1234", "444.444.444-41", LocalDate.of(2004, 1, 1));
        Cliente jovem2 = auth.cadastrarCliente("Jovem 2", "jovem2", "1234", "444.444.444-42", LocalDate.of(2004, 1, 1));
        Cliente jovem3 = auth.cadastrarCliente("Jovem 3", "jovem3", "1234", "444.444.444-43", LocalDate.of(2004, 1, 1));
        ingressoService.reservarInteira(jovem1, b.getId());
        ingressoService.reservarInteira(jovem2, b.getId());
        ingressoService.reservarInteira(jovem3, b.getId());

        Cliente jovem4 = auth.cadastrarCliente("Jovem 4", "jovem4", "1234", "444.444.444-44", LocalDate.of(2004, 1, 1));
        List<Evento> recomendados = eventoService.recomendarEventos(jovem4);
        if (recomendados.indexOf(b) >= 0 && recomendados.indexOf(b) < recomendados.indexOf(a))
            System.out.println("OK 4 - B (3 compradores JOVEM) vem antes de A (nenhum)");
        else
            System.out.println("FALHOU 4 - ordem errada: B na posicao " + recomendados.indexOf(b)
                    + ", A na posicao " + recomendados.indexOf(a));
    }
}
