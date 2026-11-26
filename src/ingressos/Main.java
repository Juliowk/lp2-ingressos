package ingressos;

import ingressos.repository.EventoRepository;
import ingressos.repository.IngressoRepository;
import ingressos.repository.UsuarioRepository;
import ingressos.service.AuthService;
import ingressos.service.EventoService;
import ingressos.service.IngressoService;
import ingressos.service.RelatorioService;
import ingressos.ui.MenuPrincipal;

public class Main {
    public static void main(String[] args) {
        UsuarioRepository usuarios = new UsuarioRepository();
        EventoRepository eventos = new EventoRepository();
        IngressoRepository ingressos = new IngressoRepository();

        AuthService auth = new AuthService(usuarios);
        EventoService eventoService = new EventoService(eventos, ingressos, usuarios);
        IngressoService ingressoService = new IngressoService(eventos, ingressos, usuarios);
        RelatorioService relatorioService = new RelatorioService(eventos, ingressos);

        new MenuPrincipal(auth, eventoService, ingressoService, relatorioService).exibir();
    }
}