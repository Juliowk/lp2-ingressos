package ingressos.ui;

import ingressos.exception.IngressoEsgotadoException;
import ingressos.model.*;

public class Impressora {
    
    private static String dinheiro(double valor) {
        return String.format("R$ %.2f", valor);
    }

    public static void evento(Evento evento) {
       
        String tipo;
        if (evento instanceof EventoPresencial p) {
            tipo = "Presencial: " + p.getEndereco();
        } else {
            EventoOnline o = (EventoOnline) evento;
            tipo = "Online: " + o.getLinkTransmissao();
        }

        String classificacao;
        if (evento.getClassificacao() == ClassificacaoIndicativa.LIVRE) {
            classificacao = "Livre";
        } else {
            classificacao = evento.getClassificacao().getIdadeMinima() + " anos";
        }

        String situacao;
        if (evento.isCancelado()) {
            situacao = "CANCELADO";
        } else {
            try {
                Lote l = evento.getLoteAtual();
                int restantes = l.getQuantidade() - l.getVendidos();
                situacao = "Lote " + l.getNumero() + ": " + dinheiro(l.getPreco())
                        + " (" + restantes + " restantes)";
            } catch (IngressoEsgotadoException ex) {
                situacao = "ESGOTADO";
            }
        }
        System.out.println("[" + evento.getId() + "] " + evento.getNome()
                + " | " + Teclado.formatar(evento.getDataHora())
                + " | " + classificacao
                + " | " + tipo
                + " | " + situacao);
    }

    public static void ingresso(Ingresso ingresso) {
        String tipo;
        if (ingresso instanceof IngressoMeia) {
            tipo = "Meia";
        } else if (ingresso instanceof IngressoCortesia){
            tipo = "Cortesia";
        } else {
            tipo = "Inteira";
        }

        String linha = "[" + ingresso.getId() + "] " + tipo 
                + " | Evento #" + ingresso.getEventoId()
                + " | Lote " + ingresso.getNumeroLote()
                + " | " + dinheiro(ingresso.calcularValor())
                + " | " + ingresso.getStatus();

        Pagamento pg = ingresso.getPagamento();
        if (pg !=null) {
            linha += " | PAGO: " + dinheiro(pg.getValor()) + " no " + pg.getForma()
                    + " (" + pg.getParcelas() + "x)";
        }
        System.out.println(linha);
    }
}
