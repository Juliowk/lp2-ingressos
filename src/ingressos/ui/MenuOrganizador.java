package ingressos.ui;

import ingressos.model.Organizador;
import ingressos.service.EventoService;
import ingressos.service.IngressoService;
import ingressos.service.RelatorioService;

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
        System.out.println("\n=== Área do Organizador: " + organizador.getNome() + " ===");
        System.out.println("Em construção.");
    }
}
