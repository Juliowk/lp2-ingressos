package ingressos.testes;

import ingressos.model.*;
import ingressos.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TesteRepositorios {
    
    private static void conferir(boolean deuCerto, String descricao) {
        System.out.println((deuCerto ? "OK: " : "FALHOU: ") + descricao);
    }

    public static void main(String[] args) {
       
        // 1) Evento com lote e classificação
        EventoRepository eventos = new EventoRepository();
        EventoPresencial show = new EventoPresencial(eventos.proximoId(), "Show de Teste", 
                LocalDateTime.now().plusDays(30), 100, 1,
                ClassificacaoIndicativa.LIVRE, "Rua A, 123");
        show.adicionarLote(40.0, 50);
        eventos.salvar(show);

        EventoRepository eventosReaberto = new EventoRepository();
        Evento eventoLido = eventosReaberto.buscarPorId(show.getId());
        conferir(eventoLido instanceof EventoPresencial, "evento voltou do arquivo");
        conferir(eventoLido.getLotes().size() == 1, "lote voltou junto com o evento");
        conferir(eventoLido.getClassificacao() == ClassificacaoIndicativa.LIVRE, "classificação voltou");

        // 2) Meia-entrada
        IngressoRepository ingressos = new IngressoRepository();
        IngressoMeia meia = new IngressoMeia(ingressos.proximoId(), show.getId(), 3,
                1, 40.0, LocalDateTime.now(), TipoComprovante.ESTUDANTE, "MAT-2026");
        ingressos.salvar(meia);

        IngressoRepository ingressosReaberto = new IngressoRepository();
        Ingresso meiaLida = ingressosReaberto.buscarPorId(meia.getId());
        conferir(meiaLida instanceof IngressoMeia, "meia voltou como IngressoMeia");
        conferir(((IngressoMeia) meiaLida).getTipoComprovante() == TipoComprovante.ESTUDANTE, 
                "tipo de comprovante voltou");
        conferir(meiaLida.calcularValor() == 20.0, "meia vale metade do lote (R$20)");

        //3) Inteira paga com Pix 
        IngressoInteira inteira = new IngressoInteira(ingressosReaberto.proximoId(), show.getId(), 3,
                1, 40.0, LocalDateTime.now());
        conferir(inteira.getId() == 2, "proximoId olha todas as listas (id 2)");
        inteira.pagar(new Pix(), LocalDateTime.now());
        ingressosReaberto.salvar(inteira);

        IngressoRepository ingressosReaberto2 = new IngressoRepository();
        Ingresso inteiraLida = ingressosReaberto2.buscarPorId(inteira.getId());
        conferir(inteiraLida.getStatus() == StatusIngresso.PAGO, "status PAGO voltou");
        conferir(inteiraLida.getPagamento() != null, "pagamento voltou junto");
        conferir(Math.abs(inteiraLida.getPagamento().getValor() - 38.0) < 0.001,
                "Pix deu 5% de desconto (R$38)");
        conferir(inteiraLida.getPagamento().getForma() == FormaPagamento.PIX, "forma PIX voltou");
        conferir(ingressosReaberto2.listarPorEvento(show.getId()).size() == 2, "listarPorEvento acha os 2");
        conferir(ingressosReaberto2.listarPorCliente(3).size() == 2, "listarPorCliente acha os 2");
        conferir(ingressosReaberto2.listarPorCliente(99).isEmpty(), "cliente sem ingresso → lista vazia");
        
        // Usuários e data de nascimento
        UsuarioRepository usuarios = new UsuarioRepository();
        Cliente ana = new Cliente(usuarios.proximoId(), "Ana", "ana", "1234", 
                "123.456.789-00", LocalDate.of(2000, 1, 1));
        usuarios.salvarCliente(ana); 

        UsuarioRepository usuariosReaberto = new UsuarioRepository();
        Usuario lido = usuariosReaberto.buscarPorLogin("ana");
        conferir(lido instanceof Cliente, "cliente voltou ao arquivo");
        conferir(((Cliente) lido).getDataNascimento().equals(LocalDate.of(2000, 1, 1)), 
                "data de nascimento voltou igual");
        conferir(ana.getId() == 3, "primeiro cliente recebe id 3 (depois dos 2 organizadores)");

        Usuario admin = usuariosReaberto.buscarPorLogin("admin");
        conferir(admin instanceof Organizador, "admin é Organizador");
        conferir(admin instanceof Cliente, "admin também é Cliente (v3)");
        conferir(usuariosReaberto.buscarClientePorId(1) == admin, "buscarClientePorId acha o organizador");
        conferir(((Cliente) admin).getDataNascimento().equals(LocalDate.of(1990, 1, 1)), 
                "data de nascimento de admin voltou");
    }
}
