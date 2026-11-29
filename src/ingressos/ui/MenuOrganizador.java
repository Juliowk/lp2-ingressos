package ingressos.ui;

import ingressos.exception.NegocioException;
import ingressos.model.ClassificacaoIndicativa;
import ingressos.model.Evento;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
import ingressos.model.Ingresso;
import ingressos.model.Organizador;
import ingressos.service.EventoService;
import ingressos.service.IngressoService;
import ingressos.service.RelatorioService;
import java.time.LocalDateTime;
import java.util.List;

public class MenuOrganizador {
    
    private final Organizador organizador;
    private final EventoService eventoService; 
    private final IngressoService ingressoService;
    private final RelatorioService relatorioService;

    public MenuOrganizador(Organizador organizador, EventoService eventoService, IngressoService ingressoService, 
            RelatorioService relatorioService) {
        this.organizador = organizador;
        this.eventoService = eventoService;
        this.ingressoService = ingressoService;
        this.relatorioService = relatorioService;
    }

    public void exibir() {
        int opcao = -1;
        while (opcao != 0) {
            ingressoService.expirarReservasVencidas();
            System.out.println("\n=== Área do Organizador: " + organizador.getNome() + " ===");
            System.out.println("1 - Criar evento presencial");
            System.out.println("2 - Criar evento online");
            System.out.println("3 - Meus eventos");
            System.out.println("4 - Adicionar lote");
            System.out.println("5 - Editar evento");
            System.out.println("6 - Remover evento");
            System.out.println("7 - Cancelar evento");
            System.out.println("8 - Emitir cortesia");
            System.out.println("9 - Check-in");
            System.out.println("10 - Relatório de vendas");
            System.out.println("11 - Comprar ingressos");
            System.out.println("0 - Sair");
            opcao = Teclado.lerInt("Opção: ");
            try { 
                switch (opcao) {
                    case 1 -> criarEventoPresencial();
                    case 2 -> criarEventoOnline();
                    case 3 -> listarMeusEventos();
                    case 4 -> adicionarLote();
                    case 5 -> editarEvento();
                    case 6 -> removerEvento();
                    case 7 -> cancelarEvento();
                    case 8 -> emitirCortesia();
                    case 9 -> fazerCheckIn();
                    case 10 -> relatorio();
                    case 11 -> comprarIngressos();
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

    private void criarEventoPresencial() {
        String nome = Teclado.lerTexto("Nome: ");
        LocalDateTime dataHora = Teclado.lerDataHora("Data e hora (dd/MM/aaaa HH:mm): ");
        int capacidade = Teclado.lerInt("Capacidade: ");
        ClassificacaoIndicativa classificacao = lerClassificacao();
        String endereco = Teclado.lerTexto("Endereço: ");
        EventoPresencial evento = eventoService.criarEventoPresencial(organizador, nome, dataHora, capacidade, 
                classificacao, endereco);
        System.out.println("Evento criado com id " + evento.getId() + ". Agora adicione lotes (opção 4).");
    }
    
    private void criarEventoOnline() {
        String nome = Teclado.lerTexto("Nome: ");
        LocalDateTime dataHora = Teclado.lerDataHora("Data e hora (dd/MM/aaaa HH:mm): ");
        int capacidade = Teclado.lerInt("Capacidade: ");
        ClassificacaoIndicativa classificacao = lerClassificacao();
        String link = Teclado.lerTexto("Link da transmissão: ");
        EventoOnline evento = eventoService.criarEventoOnline(organizador, nome, dataHora, capacidade, 
                classificacao, link);
        System.out.println("Evento criado com id " + evento.getId() + ". Agora adicione lotes (opção 4).");
    }
    
    private void listarMeusEventos() {
        List<Evento> meus = eventoService.listarDoOrganizador(organizador);
        if (meus.isEmpty()) {
            System.out.println("Nenhum evento.");
        } else {
            for (Evento e : meus) {
                Impressora.evento(e);
            }
        }
    }
    
    private void adicionarLote() {
        int eventoId = Teclado.lerInt("Id do evento: ");
        double preco = Teclado.lerDouble("Preco: ");
        int quantidade = Teclado.lerInt("Quantidade: ");
        eventoService.adicionarLote(organizador, eventoId, preco, quantidade);
        System.out.println("Lote adicionado.");
    }

    private void editarEvento() {
        int eventoId = Teclado.lerInt("Id do evento: ");
        String novoNome = Teclado.lerTexto("Novo nome: ");
        LocalDateTime novaDataHora = Teclado.lerDataHora("Nova data e hora (dd/MM/aaaa HH:mm): ");
        eventoService.editarEvento(organizador, eventoId, novoNome, novaDataHora);
        System.out.println("Evento atualizado.");
    }
    
    private void removerEvento() {
        int eventoId = Teclado.lerInt("Id do evento: ");
        if (!confirmar()) {
            return;
        }
        eventoService.removerEvento(organizador, eventoId);
        System.out.println("Evento removido.");
    }
   
    private void cancelarEvento() {
        int eventoId = Teclado.lerInt("Id do evento: ");
        if (!confirmar()) {
            return;
        }
        int cancelados = eventoService.cancelarEvento(organizador, eventoId);
        System.out.println("Evento cancelado. " + cancelados 
                + (cancelados == 1 ? " ingresso reembolsado" : " ingressos reembolsados")
                + " integralmente.");
    }
    
    private void emitirCortesia() {
        int eventoId = Teclado.lerInt("Id do evento: ");
        String login = Teclado.lerTexto("Login do cliente: ");
        String motivo = Teclado.lerTexto("Motivo: ");
        Ingresso cortesia = ingressoService.emitirCortesia(organizador, eventoId, login, motivo);
        System.out.println("Cortesia #" + cortesia.getId() + " emitida para " + login + ".");
    }
    
    private void fazerCheckIn() {
        int ingressoId = Teclado.lerInt("Id do ingresso: ");
        ingressoService.fazerCheckIn(organizador, ingressoId);
        System.out.println("ENTRADA LIBERADA");
    }
    
    private void relatorio() {
        int eventoId = Teclado.lerInt("Id do evento: ");
        String texto = relatorioService.relatorioDeVendas(organizador, eventoId);
        System.out.println(texto);
    }
   
    private void comprarIngressos() {
        new MenuCliente(organizador, eventoService, ingressoService).exibir();
    }
    
    private boolean confirmar() {
        String resposta = Teclado.lerTexto("Digite S para confirmar: ");
        if (resposta.equalsIgnoreCase("S")) {
            return true;
        }
        System.out.println("Operação cancelada");
        return false;
    }

    private ClassificacaoIndicativa lerClassificacao() {
        return ClassificacaoIndicativa.values() [Teclado.lerIntEntre(
                "Classificaçao (1 Livre, 2 10 anos, 3 12 anos, 4 14 anos, 5 16 anos, 6 18 anos): ", 1, 6) - 1];
    }
}
