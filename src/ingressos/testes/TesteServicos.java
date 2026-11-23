package ingressos.testes;

import java.time.LocalDate;

import ingressos.exception.AcessoNegadoException;
import ingressos.exception.DadoInvalidoException;
import ingressos.model.Cliente;
import ingressos.model.Usuario;
import ingressos.repository.EventoRepository;
import ingressos.repository.IngressoRepository;
import ingressos.repository.UsuarioRepository;
import ingressos.service.AuthService;
import ingressos.service.EventoService;
import ingressos.service.IngressoService;
import ingressos.service.RelatorioService;

public class TesteServicos {
    public static void main(String[] args) {
        UsuarioRepository usuarios = new UsuarioRepository();
        EventoRepository eventos = new EventoRepository();
        IngressoRepository ingressos = new IngressoRepository();

        AuthService auth = new AuthService(usuarios);
        EventoService eventoService = new EventoService(eventos, ingressos, usuarios);
        IngressoService ingressoService = new IngressoService(eventos, ingressos, usuarios);
        RelatorioService relatorioService = new RelatorioService(eventos, ingressos);

        testarAuth(auth);
    }

    private static void testarAuth(AuthService auth) {
        System.out.println("===== J-02: AuthService =====");

        Cliente ana = auth.cadastrarCliente("Ana", "ana", "1234", "111.111.111-11", LocalDate.of(2000, 1, 1));
        System.out.println("OK 1 - cadastrou '" + ana.getLogin() + "' com id " + ana.getId());

        try {
            auth.cadastrarCliente("Outra Ana", "ana", "9999", "222.222.222-22", LocalDate.of(2000, 1, 1));
            System.out.println("FALHOU 2 - aceitou um login repetido");
        } catch (DadoInvalidoException e) {
            System.out.println("OK 2 - login repetido barrado: " + e.getMessage());
        }

        Usuario usuario = auth.login("ana", "1234");
        System.out.println("OK 3 - entrou como " + usuario.getNome());

        try {
            auth.login("ana", "senhaErrada");
            System.out.println("FALHOU 4 - entrou com a senha errada");
        } catch (AcessoNegadoException e) {
            System.out.println("OK 4 - senha errada barrada: " + e.getMessage());
        }
    }
}
