// src/ingressos/testes/TesteModelo.java
package ingressos.testes;

import ingressos.exception.DadoInvalidoException;
import ingressos.exception.NegocioException;
import ingressos.exception.ReservaExpiradaException;
import ingressos.exception.TransicaoInvalidaException;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
import ingressos.model.FormaPagamento;
import ingressos.model.IngressoInteira;
import ingressos.model.IngressoMeia;
import ingressos.model.StatusIngresso;
import ingressos.model.TipoComprovante;
import java.time.LocalDateTime;

public class TesteModelo {
    public static void main(String[] args) {
        LocalDateTime agora = LocalDateTime.now();

        EventoPresencial ep = new EventoPresencial(1, "Show da Turma", agora.plusDays(10), 20, 1, "Auditório IMD");
        System.out.println("1a. OK: EventoPresencial criado -> " + ep.getNome());

        try {
            new EventoPresencial(2, "Inválido", agora.plusDays(10), 0, 1, "Local");
            System.out.println("1b. FALHOU: deveria ter lançado DadoInvalidoException");
        } catch (DadoInvalidoException e) {
            System.out.println("1b. OK: " + e.getMessage());
        }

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

        for (int i = 0; i < 10; i++) {
            ep.getLoteAtual().ocuparVaga();
        }
        int numLoteAtual = ep.getLoteAtual().getNumero();
        System.out.println("3. " + (numLoteAtual == 2 ? "OK (RN04): virou para lote 2" : "FALHOU: lote " + numLoteAtual));

        double rPres10 = ep.percentualReembolso(agora);
        double rPres5 = ep.percentualReembolso(agora.plusDays(5));
        double rPres1 = ep.percentualReembolso(agora.plusDays(9));
        EventoOnline eo = new EventoOnline(3, "Live de Java", agora.plusDays(2), 10, 1, "https://meet.jit.si/lp2");
        double rOnl2d = eo.percentualReembolso(agora);
        double rOnl12h = eo.percentualReembolso(agora.plusHours(36));
        boolean okReembolso = (rPres10 == 1.0 && rPres5 == 0.5 && rPres1 == 0.0 && rOnl2d == 1.0 && rOnl12h == 0.0);
        System.out.println("4. " + (okReembolso ? "OK (RN09): percentuais de reembolso corretos" : "FALHOU nos percentuais"));

        IngressoMeia meia = new IngressoMeia(1, 1, 10, 1, 40.0, agora, TipoComprovante.ESTUDANTE, "2026001");
        System.out.println("5a. " + (meia.calcularValor() == 20.0 ? "OK (RN07): meia = R$ 20,00" : "FALHOU valor meia"));

        try {
            new IngressoMeia(2, 1, 10, 1, 40.0, agora, TipoComprovante.ESTUDANTE, "   ");
            System.out.println("5b. FALHOU: deveria exigir número de comprovante");
        } catch (DadoInvalidoException e) {
            System.out.println("5b. OK: " + e.getMessage());
        }

        meia.pagar(FormaPagamento.PIX, agora);
        System.out.println("6a. " + (meia.getStatus() == StatusIngresso.PAGO ? "OK: status PAGO" : "FALHOU status"));

        try {
            meia.pagar(FormaPagamento.CARTAO, agora);
            System.out.println("6b. FALHOU: deveria impedir pagar duas vezes");
        } catch (TransicaoInvalidaException e) {
            System.out.println("6b. OK (RN02): " + e.getMessage());
        }

        IngressoInteira vencido = new IngressoInteira(3, 1, 10, 1, 40.0, agora.minusMinutes(11));
        try {
            vencido.pagar(FormaPagamento.PIX, agora);
            System.out.println("7. FALHOU: deveria lançar ReservaExpiradaException");
        } catch (ReservaExpiradaException e) {
            System.out.println("7. OK (RN01): " + e.getMessage());
        }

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

        IngressoInteira inteira = new IngressoInteira(4, 1, 10, 1, 40.0, agora);
        inteira.pagar(FormaPagamento.PIX, agora);
        inteira.transferirPara(20);
        System.out.println("9a. " + (inteira.getClienteId() == 20 ? "OK (RN11): transferido para cliente 20" : "FALHOU transferência"));

        try {
            inteira.transferirPara(30);
            System.out.println("9b. FALHOU: deveria impedir 2ª transferência");
        } catch (NegocioException e) {
            System.out.println("9b. OK (RN11): " + e.getMessage());
        }

        IngressoMeia outraMeia = new IngressoMeia(5, 1, 10, 1, 40.0, agora, TipoComprovante.IDOSO, "999");
        outraMeia.pagar(FormaPagamento.PIX, agora);
        try {
            outraMeia.transferirPara(20);
            System.out.println("9c. FALHOU: meia não pode ser transferida");
        } catch (NegocioException e) {
            System.out.println("9c. OK (RN11): " + e.getMessage());
        }

        double devolvido = inteira.cancelar(0.5);
        boolean okCancel = (devolvido == 20.0 && inteira.getPagamento().getValorReembolsado() == 20.0);
        System.out.println("10. " + (okCancel ? "OK (RN09): reembolsado R$ 20,00" : "FALHOU reembolso"));
    }
}