package ingressos.service;

import java.util.List;
import java.util.Locale;

import ingressos.exception.NaoEncontradoException;
import ingressos.model.Evento;
import ingressos.model.EventoPresencial;
import ingressos.model.FormaPagamento;
import ingressos.model.Ingresso;
import ingressos.model.IngressoCortesia;
import ingressos.model.IngressoInteira;
import ingressos.model.IngressoMeia;
import ingressos.model.Lote;
import ingressos.model.Organizador;
import ingressos.model.StatusIngresso;
import ingressos.repository.EventoRepository;
import ingressos.repository.IngressoRepository;

public class RelatorioService {

    private static final Locale BR = Locale.of("pt", "BR");

    private final EventoRepository eventos;
    private final IngressoRepository ingressos;

    public RelatorioService(EventoRepository eventos, IngressoRepository ingressos) {
        this.eventos = eventos;
        this.ingressos = ingressos;
    }

    public String relatorioDeVendas(Organizador organizador, int eventoId) {
        Evento evento = eventos.buscarPorId(eventoId);

        if (evento == null)
            throw new NaoEncontradoException("Evento " + eventoId + " nao encontrado");

        evento.verificarDono(organizador);

        List<Ingresso> lista = ingressos.listarPorEvento(eventoId);
        StringBuilder sb = new StringBuilder();

        String tipoEvento = (evento instanceof EventoPresencial) ? "Presencial" : "Online";

        sb.append("=== Relatório: ")
                .append(evento.getNome())
                .append(" (")
                .append(tipoEvento)
                .append(") ===\n");

        for (Lote lote : evento.getLotes())
            sb.append(String.format(BR, "Lote %d: %2d/%-2d vendidos a R$ %.2f\n", lote.getNumero(), lote.getVendidos(),
                    lote.getQuantidade(), lote.getPreco()));

        int inteiras = 0, meias = 0, cortesias = 0, ativos = 0;
        double bruta = 0, reembolsado = 0;

        for (Ingresso ingresso : lista) {
            if (ingresso.estaAtivo()) {
                ativos++;
                if (ingresso instanceof IngressoInteira)
                    inteiras++;
                else if (ingresso instanceof IngressoMeia)
                    meias++;
                else if (ingresso instanceof IngressoCortesia)
                    cortesias++;
            }

            if (ingresso.getPagamento() != null) {
                bruta += ingresso.getPagamento().getValor();
                reembolsado += ingresso.getPagamento().getValorReembolsado();
            }
        }

        sb.append("Por tipo (ativos): Inteira ").append(inteiras).append(" | Meia ").append(meias)
                .append(" | Cortesia ")
                .append(cortesias).append("\n");

        sb.append("Por status:");
        String separador = " ";
        for (StatusIngresso status : StatusIngresso.values()) {
            int quantidade = 0;
            for (Ingresso ingresso : lista)
                if (ingresso.getStatus() == status)
                    quantidade++;

            sb.append(separador).append(status).append(" ").append(quantidade);
            separador = " | ";
        }
        sb.append("\n");

        sb.append("Por forma de pagamento:");
        separador = " ";

        for (FormaPagamento forma : FormaPagamento.values()) {
            int quantidade = 0;

            for (Ingresso ingresso : lista) {
                if (ingresso.getPagamento() != null && ingresso.getPagamento().getForma() == forma)
                    quantidade++;
            }

            sb.append(separador).append(forma).append(" ").append(quantidade);
            separador = " | ";
        }

        sb.append("\n");

        sb.append(String.format(BR, "Receita bruta: R$ %.2f | Reembolsado: R$ %.2f | Receita líquida: R$ %.2f\n", bruta,
                reembolsado, bruta - reembolsado));

        int capacidade = evento.getCapacidade();
        sb.append(String.format(BR, "Ocupação: %d/%d (%d%%)", ativos, capacidade, ativos * 100 / capacidade));

        return sb.toString();
    }
}