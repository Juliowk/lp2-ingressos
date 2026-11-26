package ingressos.ui;

import ingressos.model.Cliente;
import ingressos.service.EventoService;
import ingressos.service.IngressoService;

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
        System.out.println("\n=== Área do Cliente: " + cliente.getNome() + " ===");
        System.out.println("Em construção.");
    }
}
