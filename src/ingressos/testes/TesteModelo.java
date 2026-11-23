// src/ingressos/testes/TesteModelo.java
package ingressos.testes;

import ingressos.exception.DadoInvalidoException;
import ingressos.exception.IdadeMinimaException;
import ingressos.exception.NegocioException;
import ingressos.exception.PagamentoRecusadoException;
import ingressos.exception.ReservaExpiradaException;
import ingressos.exception.TransicaoInvalidaException;
import ingressos.model.CartaoCredito;
import ingressos.model.ClassificacaoIndicativa;
import ingressos.model.Cliente;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
import ingressos.model.FaixaEtaria;
import ingressos.model.FormaPagamento;
import ingressos.model.IngressoCortesia;
import ingressos.model.IngressoInteira;
import ingressos.model.IngressoMeia;
import ingressos.model.Organizador;
import ingressos.model.Pix;
import ingressos.model.StatusIngresso;
import ingressos.model.TipoComprovante;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TesteModelo {
    public static void main(String[] args) {
        LocalDateTime agora = LocalDateTime.now();

        // 1. EventoPresencial com ClassificacaoIndicativa.LIVRE e capacidade 0
        EventoPresencial ep = new EventoPresencial(1, "Show da Turma", agora.plusDays(10), 20, 1, ClassificacaoIndicativa.LIVRE, "Auditório IMD");
        System.out.println("1a. OK: EventoPresencial criado -> " + ep.getNome());

        try {
            new EventoPresencial(2, "Inválido", agora.plusDays(10), 0, 1, ClassificacaoIndicativa.LIVRE, "Local");
            System.out.println("1b. FALHOU: deveria ter lançado DadoInvalidoException");
        } catch (DadoInvalidoException e) {
            System.out.println("1b. OK: " + e.getMessage());
        }

        // 2. Lotes (RN05 e RN06)
        ep.adicionarLote(40.0, 10);
        System.out.println("2a. OK: Lote 1 adicionado (40x10)");

        try {
            ep.adicionarLote(30.0, 5);
            System.out.println("2b. FALHOU: deveria ter barrado preço menor (RN05)");
        } catch (NegocioException e) {
            System.out.println("2b. OK (RN05): " + e.getMessage());
        }

        try {
            ep.adicionarLote(60.0, 9);
            System.out.println("2c. FALHOU: deveria ter barrado capacidade excedida (RN06)");
        } catch (NegocioException e) {
            System.out.println("2c. OK (RN06): " + e.getMessage());
        }

        ep.adicionarLote(60.0, 8);
        System.out.println("2d. OK: Lote 2 adicionado (60x8)");

        // 3. Virada de lote automática (RN04)
        for (int i = 0; i < 10; i++) {
            ep.getLoteAtual().ocuparVaga();
        }
        int numLoteAtual = ep.getLoteAtual().getNumero();
        System.out.println("3. " + (numLoteAtual == 2 ? "OK (RN04): virou para lote 2" : "FALHOU: lote " + numLoteAtual));

        // 4. Polimorfismo 2 - Reembolso Presencial vs Online (RN09)
        double rPres10 = ep.percentualReembolso(agora);
        double rPres5 = ep.percentualReembolso(agora.plusDays(5));
        double rPres1 = ep.percentualReembolso(agora.plusDays(9));
        EventoOnline eo = new EventoOnline(3, "Live de Java", agora.plusDays(2), 10, 1, ClassificacaoIndicativa.LIVRE, "https://meet.jit.si/lp2");
        double rOnl2d = eo.percentualReembolso(agora);
        double rOnl12h = eo.percentualReembolso(agora.plusHours(36));
        boolean okReembolso = (rPres10 == 1.0 && rPres5 == 0.5 && rPres1 == 0.0 && rOnl2d == 1.0 && rOnl12h == 0.0);
        System.out.println("4. " + (okReembolso ? "OK (RN09): percentuais de reembolso corretos" : "FALHOU nos percentuais"));

        // 5. IngressoMeia e validação de comprovante (RN07)
        IngressoMeia meia = new IngressoMeia(1, 1, 10, 1, 40.0, agora, TipoComprovante.ESTUDANTE, "2026001");
        System.out.println("5a. " + (meia.calcularValor() == 20.0 ? "OK (RN07): meia = R$ 20,00" : "FALHOU valor meia"));

        try {
            new IngressoMeia(2, 1, 10, 1, 40.0, agora, TipoComprovante.ESTUDANTE, "   ");
            System.out.println("5b. FALHOU: deveria exigir número de comprovante");
        } catch (DadoInvalidoException e) {
            System.out.println("5b. OK: " + e.getMessage());
        }

        // 6. Pagamento com new Pix() e bloqueio de pagamento duplicado (RN02)
        meia.pagar(new Pix(), agora);
        System.out.println("6a. " + (meia.getStatus() == StatusIngresso.PAGO ? "OK: status PAGO com Pix" : "FALHOU status"));

        try {
            meia.pagar(new Pix(), agora);
            System.out.println("6b. FALHOU: deveria impedir pagar duas vezes");
        } catch (TransicaoInvalidaException e) {
            System.out.println("6b. OK (RN02): " + e.getMessage());
        }

        // 7. Reserva expirada (> 10 min) (RN01)
        IngressoInteira vencido = new IngressoInteira(3, 1, 10, 1, 40.0, agora.minusMinutes(11));
        try {
            vencido.pagar(new Pix(), agora);
            System.out.println("7. FALHOU: deveria lançar ReservaExpiradaException");
        } catch (ReservaExpiradaException e) {
            System.out.println("7. OK (RN01): " + e.getMessage());
        }

        // 8. Check-in (RN10)
        try {
            meia.utilizar(agora.plusDays(10), agora);
            System.out.println("8a. FALHOU: deveria barrar check-in fora do dia");
        } catch (NegocioException e) {
            System.out.println("8a. OK (RN10): " + e.getMessage());
        }

        meia.utilizar(agora, agora);
        System.out.println("8b. " + (meia.getStatus() == StatusIngresso.UTILIZADO ? "OK: check-in realizado" : "FALHOU check-in"));

        try {
            meia.utilizar(agora, agora);
            System.out.println("8c. FALHOU: deveria barrar segundo check-in");
        } catch (TransicaoInvalidaException e) {
            System.out.println("8c. OK (RN10): " + e.getMessage());
        }

        // 9. Transferência polimórfica (RN11)
        IngressoInteira inteira = new IngressoInteira(4, 1, 10, 1, 40.0, agora);
        inteira.pagar(new CartaoCredito("1234567812345678", "Ana", 1), agora);
        inteira.transferirPara(20);
        System.out.println("9a. " + (inteira.getClienteId() == 20 ? "OK (RN11): transferido para cliente 20" : "FALHOU transferência"));

        try {
            inteira.transferirPara(30);
            System.out.println("9b. FALHOU: deveria impedir 2ª transferência");
        } catch (NegocioException e) {
            System.out.println("9b. OK (RN11): " + e.getMessage());
        }

        IngressoMeia outraMeia = new IngressoMeia(5, 1, 10, 1, 40.0, agora, TipoComprovante.IDOSO, "999");
        outraMeia.pagar(new Pix(), agora);
        try {
            outraMeia.transferirPara(20);
            System.out.println("9c. FALHOU: meia não pode ser transferida");
        } catch (NegocioException e) {
            System.out.println("9c. OK (RN11): " + e.getMessage());
        }

        // 10. Cancelamento com reembolso parcial em ingresso pago com CartaoCredito (RN09)
        double devolvido = inteira.cancelar(0.5);
        boolean okCancel = (devolvido == 20.0 && inteira.getPagamento().getValorReembolsado() == 20.0);
        System.out.println("10. " + (okCancel ? "OK (RN09): reembolsado R$ 20,00" : "FALHOU reembolso"));

        // 11. [v3] Idade, FaixaEtaria e ClassificacaoIndicativa (RN15)
        Cliente caio = new Cliente(30, "Caio", "caio", "1234", "333.333.333-33", LocalDate.of(2012, 1, 1));
        LocalDate dataRef = LocalDate.of(2026, 12, 10);
        boolean okIdade = (caio.idade(dataRef) == 14 && caio.faixaEtaria(dataRef) == FaixaEtaria.ADOLESCENTE);
        System.out.println("11a. " + (okIdade ? "OK (RN15): idade 14 e faixa ADOLESCENTE" : "FALHOU idade/faixa"));

        EventoOnline evento18 = new EventoOnline(4, "Festa 18+", agora.plusDays(5), 50, 1, ClassificacaoIndicativa.DEZOITO_ANOS, "https://link.com");
        try {
            evento18.verificarIdade(caio, dataRef);
            System.out.println("11b. FALHOU: deveria lançar IdadeMinimaException");
        } catch (IdadeMinimaException e) {
            System.out.println("11b. OK (RN15): " + e.getMessage());
        }

        // 12. [v3] Polimorfismo 3 - Pix e CartaoCredito (RN17 e RN18)
        double totalPix = new Pix().calcularTotal(40.0);
        CartaoCredito cartao6x = new CartaoCredito("1234567812345678", "Ana", 6);
        double totalCartao = cartao6x.calcularTotal(60.0);
        boolean okCalculo = (Math.abs(totalPix - 38.0) < 0.001 && Math.abs(totalCartao - 67.2) < 0.001);
        System.out.println("12a. " + (okCalculo ? "OK (RN17): Pix R$ 38,00 e Cartão 6x R$ 67,20" : "FALHOU cálculo"));

        try {
            cartao6x.autorizar(22.4);
            System.out.println("12b. FALHOU: deveria recusar parcela menor que R$ 10");
        } catch (PagamentoRecusadoException e) {
            System.out.println("12b. OK (RN18): " + e.getMessage());
        }

        try {
            new CartaoCredito("1234567812340000", "Ana", 1).autorizar(40.0);
            System.out.println("12c. FALHOU: deveria recusar final 0000");
        } catch (PagamentoRecusadoException e) {
            System.out.println("12c. OK (RN18): " + e.getMessage());
        }

        // 13. [v3] Meia de R$ 40 paga em 6x falha e mantém status RESERVADO (RN18)
        IngressoMeia meiaRecusada = new IngressoMeia(6, 1, 10, 1, 40.0, agora, TipoComprovante.PCD, "PCD-01");
        try {
            meiaRecusada.pagar(cartao6x, agora);
            System.out.println("13. FALHOU: deveria recusar pagamento em 6x");
        } catch (PagamentoRecusadoException e) {
            boolean continuaReservado = (meiaRecusada.getStatus() == StatusIngresso.RESERVADO);
            System.out.println("13. " + (continuaReservado ? "OK (RN18): recusado e continua RESERVADO" : "FALHOU status"));
        }

        // 14. [v3] confirmarSemCobranca em Cortesia vs Inteira
        IngressoCortesia cortesia = new IngressoCortesia(7, 1, 10, agora, "Convidado VIP");
        cortesia.confirmarSemCobranca(FormaPagamento.CORTESIA, agora);
        System.out.println("14a. " + (cortesia.getStatus() == StatusIngresso.PAGO ? "OK: cortesia confirmada como PAGO" : "FALHOU cortesia"));

        IngressoInteira inteiraGratisTeste = new IngressoInteira(8, 1, 10, 1, 40.0, agora);
        try {
            inteiraGratisTeste.confirmarSemCobranca(FormaPagamento.CORTESIA, agora);
            System.out.println("14b. FALHOU: inteira paga não pode usar confirmarSemCobranca");
        } catch (NegocioException e) {
            System.out.println("14b. OK: " + e.getMessage());
        }

        // 15. [v3] Herança em cadeia: Organizador é um Cliente (RN20)
        Cliente orgComoCliente = new Organizador(99, "Admin", "admin", "admin", "111.111.111-11", LocalDate.of(1990, 1, 1), "IMD Eventos");
        System.out.println("15. OK (RN20): Organizador instanciado como Cliente -> " + orgComoCliente.getNome());
    }
}