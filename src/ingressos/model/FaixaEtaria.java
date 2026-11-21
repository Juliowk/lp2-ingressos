package ingressos.model;

public enum FaixaEtaria {
    CRIANCA(0, 11),
    ADOLESCENTE(12, 17),
    JOVEM(18, 29),
    ADULTO(30, 59),
    IDOSO(60, 150);

    private final int idadeMinima;
    private final int idadeMaxima;

    FaixaEtaria(int idadeMinima, int idadeMaxima) {
        this.idadeMinima = idadeMinima;
        this.idadeMaxima = idadeMaxima;
    }

    public static FaixaEtaria daIdade(int idade) {
        for (FaixaEtaria f : values()) {
            if (idade >= f.idadeMinima && idade <= f.idadeMaxima) {
                return f;
            }
        }
        return IDOSO;
    }
}