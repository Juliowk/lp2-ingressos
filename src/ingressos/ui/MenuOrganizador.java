package ingressos.ui;

import ingressos.exception.NegocioException;
import ingressos.model.ClassificacaoIndicativa;
import ingressos.model.Evento;
import ingressos.model.EventoOnline;
import ingressos.model.EventoPresencial;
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
            System.out.println("\n=== Área do Organizador: " + organizador.getNome() + "===");
            System.out.println("1 - Criar evento presencial");
            System.out.println("2 - Criar evento online");
            System.out.println("3 - Meus eventos");
            System.out.println("4 - Adicionar");
            System.out.println("0 - Sair");
            opcao = Teclado.lerInt("Opção: ");
            try { 
                switch (opcao) {
                    case 1 -> criarEventoPresencial();
                    case 2 -> criarEventoOnline();
                    case 3 -> listarMeusEventos();
                    case 4 -> adicionarLote();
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

    private ClassificacaoIndicativa lerClassificacao() {
        return ClassificacaoIndicativa.values() [Teclado.lerIntEntre(
                "Classificaçao (1 Livre, 2 10 anos, 3 12 anos, 4 14 anos, 5 16 anos, 6 18 anos): ", 1, 6) - 1];
    }
}
