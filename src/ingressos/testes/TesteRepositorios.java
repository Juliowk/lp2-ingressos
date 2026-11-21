package ingressos.testes;

import ingressos.model.*;
import ingressos.repository.*;
import java.time.LocalDate;

public class TesteRepositorios {
    
    private static void conferir(boolean deuCerto, String descricao) {
        System.out.println(deuCerto ? "OK: " : "FALHOU: " + descricao);
    }

    public static void main(String[] args) {
        UsuarioRepository usuarios = new UsuarioRepository();
        Cliente ana = new Cliente(usuarios.proximoId(), "Ana", "ana", "1234", 
                "123.456.789-00", LocalDate.of(2000, 1, 1));
        usuarios.salvarCliente(ana); 

        UsuarioRepository usuariosReaberto = new UsuarioRepository();
        Usuario lido = usuariosReaberto.buscarPorLogin("ana");
        conferir(lido instanceof Cliente, "cliente voltou ao arquivo");
        conferir(((Cliente) lido).getDataNascimento().equals(LocalDate.of(2000, 1, 1)), 
                "data de nascimento voltou igual");
        conferir(ana.getId() == 3, "primeiro cliente recebe id 3 (depois dos 2 organizadores)");

        Usuario admin = usuariosReaberto.buscarPorLogin("admin");
        conferir(admin instanceof Organizador, "admin é Organizador");
        conferir(admin instanceof Cliente, "admin também é Cliente (v3)");
        conferir(((Cliente) admin).getDataNascimento().equals(LocalDate.of(1990, 1, 1)), 
                "data de nascimento de admin voltou");
    }
}
