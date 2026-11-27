package ingressos.ui;

import ingressos.exception.NegocioException;
import ingressos.model.CartaoCredito;
import ingressos.model.Cliente;
import ingressos.model.Evento;
import ingressos.model.Ingresso;
import ingressos.model.MeioPagamento;
import ingressos.model.Pagamento;
import ingressos.model.Pix;
import ingressos.model.TipoComprovante;
import ingressos.service.EventoService;
import ingressos.service.IngressoService;
import java.time.LocalDate;
import java.util.List;

public class MenuCliente {
    
    private final Cliente cliente;
    private final EventoService eventoService;
    private final IngressoService ingressoService;

    public MenuCliente(Cliente cliente, EventoService eventoService, IngressoService ingressoService) {
        this.cliente = cliente;
        this.eventoService = eventoService;
        this.ingressoService = ingressoService;
    }

    public void exibir() {
        int opcao = -1;
        while (opcao!= 0) {
            ingressoService.expirarReservasVencidas();
            System.out.println("\n=== Área do Cliente: " + cliente.getNome() + " ===");
            System.out.println("1 - Listar eventos disponíveis");
            System.out.println("2 - Reservar inteira");
            System.out.println("3 - Reservar meia");
            System.out.println("4 - Pagar reserva");
            System.out.println("5 - Meus ingressos");
            System.out.println("6 - Cancelar ingresso");
            System.out.println("7 - Transferir ingresso");
            System.out.println("8 - Recomendados para você");
            System.out.println("0 - Sair");
            opcao = Teclado.lerInt("Opção: ");
            try {
                switch (opcao) {
                    case 1 -> listarEventos();
                    case 2 -> reservarInteira();
                    case 3 -> reservarMeia();
                    case 4 -> pagar();
                    case 5 -> listarMeusIngressos();
                    case 6 -> cancelarIngresso();
                    case 7 -> transferirIngresso();
                    case 8 -> listarRecomendados();
                    case 0 -> System.out.println("Até logo!");
                    default -> System.out.println("Opção inválida.");
                } 
            } catch (NegocioException e) {
                System.out.println("ERRO: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Erro inesperado: " + e.getMessage());
            }
        }
    }

    private void listarEventos() {
        List<Evento> eventos = eventoService.listarDisponiveis();
        if (eventos.isEmpty()) {
            System.out.println("Nenhum evento disponível");
        } else {
            for (Evento e : eventos) {
                Impressora.evento(e);
            }
        }
    }
   
    private void reservarInteira() {
        int eventoId = Teclado.lerInt("Id do evento: ");
        Ingresso ingresso = ingressoService.reservarInteira(cliente, eventoId);
        mostrarReserva(ingresso);
    }
    
    private void reservarMeia() {
        int eventoId = Teclado.lerInt("Id do evento: ");
        TipoComprovante tipo = TipoComprovante.values()[
                Teclado.lerIntEntre("Tipo (1 Estudante, 2 Idoso, 3 PCD): ", 1, 3) - 1];
        String numero = Teclado.lerTexto("Número do comprovante: ");
        Ingresso ingresso = ingressoService.reservarMeia(cliente, eventoId, tipo, numero);
        mostrarReserva(ingresso);
    }
    
    private void mostrarReserva(Ingresso ingresso) {
        System.out.println("Reserva #" + ingresso.getId() + " criada: "
                + String.format("R$ %.2f", ingresso.calcularValor())
                + ". Pague em até 10 minutos (opção 4)");
    }
    
    private void pagar() {
        int ingressoId = Teclado.lerInt("Id do Ingresso: ");
        int forma = Teclado.lerIntEntre("Forma (1 Pix, 2 Cartão): ", 1, 2);
        MeioPagamento meio;
        if (forma == 1) {
            meio = new Pix();
        } else {
            String numero = Teclado.lerTexto("Número do cartão: ");
            String titular = Teclado.lerTexto("Nome do titular: ");
            int parcelas = Teclado.lerIntEntre("Parcelas: ", 1, 6);
            meio = new CartaoCredito(numero, titular, parcelas);
        }
        Pagamento p = ingressoService.pagar(cliente, ingressoId, meio);
        System.out.println("Pagamento confirmado: " + String.format("R$ %.2f", p.getValor())
                + " no " + p.getForma() + " (" + p.getParcelas() + "x).");
    }
    
    private void listarMeusIngressos() {
        List<Ingresso> meus = ingressoService.listarDoCliente(cliente);
        if (meus.isEmpty()) {
            System.out.println("Nenhum ingresso.");
        } else {
            for (Ingresso i : meus) {
                Impressora.ingresso(i);
            }
        }
    }

    private void cancelarIngresso() {
        int ingressoId = Teclado.lerInt("Id do ingresso: ");
        String resposta = Teclado.lerTexto("Digite S para confirmar: ");
        if (!resposta.equalsIgnoreCase("S")) {
            System.out.println("Operação cancelada.");
            return;
        }
        double reembolso = ingressoService.cancelar(cliente, ingressoId);
        System.out.println("Ingresso cancelado. Reembolso: " + String.format("R$ %.2f", reembolso));
    }
    
    private void transferirIngresso() {
        int ingressoId = Teclado.lerInt("Id do ingresso: ");
        String loginDestino = Teclado.lerTexto("Login do destinatário: ");
        ingressoService.transferir(cliente, ingressoId, loginDestino);
        System.out.println("Ingresso transferido para " + loginDestino + ".");
    }

    private void listarRecomendados() {
        List<Evento> recomendados = eventoService.recomendarEventos(cliente);
        if (recomendados.isEmpty()) {
            System.out.println("Nenhuma recomendação agora.");
        } else {
            System.out.println("Recomendados para a sua faixa etária (" + cliente.faixaEtaria(LocalDate.now()) + "):");
            for (Evento e : recomendados) {
                Impressora.evento(e);
            }
        }
    }
}
