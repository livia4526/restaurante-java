package restaurante.model;

public enum Adicional {

    CALDA_CHOCOLATE(3.0, "Calda de chocolate"),
    CHANTILLY(2.0, "Chantilly"),
    MORANGO(2.5, "Morango"),
    GRANULADO(1.5, "Granulado");

    private final double preco;
    private final String descricao;

    Adicional(double preco, String descricao) {
        this.preco = preco;
        this.descricao = descricao;
    }

    public double getPreco() {
        return preco;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
