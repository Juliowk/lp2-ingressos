package ingressos.model;

public class Organizador extends Usuario {
    private String empresa;

    public Organizador(int id, String nome, String login, String senha, String empresa) {
        super(id, nome, login, senha);
        exigirTexto(empresa, "Empresa");
        this.empresa = empresa;
    }

    public String getEmpresa() {
        return empresa;
    }
}