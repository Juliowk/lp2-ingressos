package ingressos.ui;

import ingressos.exception.NegocioException;
import ingressos.model.Cliente;
import ingressos.model.Organizador;
import ingressos.model.Usuario;
import ingressos.service.AuthService;
import ingressos.service.EventoService;
import ingressos.service.IngressoService;
import ingressos.service.RelatorioService;
import java.time.LocalDate;

public class MenuPrincipal {
    
    private final AuthService auth;
    private final EventoService eventoService;
    private final IngressoService ingressoService;
    private final RelatorioService relatorioService;

    public MenuPrincipal(AuthService auth, EventoService eventoService, IngressoService ingressoService, 
            RelatorioService relatorioService) {
        this.auth = auth;
        this.eventoService = eventoService;
        this.ingressoService = ingressoService;
        this.relatorioService = relatorioService;
    }

    public void exibir() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n=== Sistema de Ingressos ===");
            System.out.println("1 - Entrar");
            System.out.println("2 - Cadastrar cliente");
            System.out.println("0 - Sair");
            opcao = Teclado.lerInt("Opção: ");
            try {
                switch (opcao) {
                    case 1 -> entrar();
                    case 2 -> cadastrar();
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

    private void entrar() {
        String login = Teclado.lerTexto("Login: ");
        String senha = Teclado.lerTexto("Senha: ");
        Usuario u = auth.login(login, senha);
        if (u instanceof Organizador o) {
            new MenuOrganizador(o, eventoService, ingressoService, relatorioService).exibir();
        } else if (u instanceof Cliente c) {
            new MenuCliente(c, eventoService, ingressoService).exibir();
        }
    }

    private void cadastrar() {
        String nome = Teclado.lerTexto("Nome: ");
        String login = Teclado.lerTexto("Login: ");
        String senha = Teclado.lerTexto("Senha: ");
        String cpf = Teclado.lerTexto("CPF: ");
        LocalDate nascimento = Teclado.lerData("Data de nascimento (dd/mm/aaaa): ");
        auth.cadastrarCliente(nome, login, senha, cpf, nascimento);
        System.out.println("Cadastro feito! Agora entre com o seu login.");
    }
}
