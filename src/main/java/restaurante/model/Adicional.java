/*
 * ARQUIVO: Adicional.java                    PACOTE: restaurante.model
 * RESPONSÁVEL: Larissa Castro
 *
 * RESPONSABILIDADE:
 * Lista FIXA dos adicionais que uma sobremesa pode ter, cada um com nome e preço.
 * Funciona igual ao TamanhoPrato.
 *
 * IMPLEMENTAÇÃO (já pronta, porque Sobremesa, Persistencia e os testes dependem dela):
 * - Constantes: CALDA_CHOCOLATE (3,00), CHANTILLY (2,00), MORANGO (2,50), GRANULADO (1,50).
 * - getPreco(): o valor somado ao preço da sobremesa.
 * - toString(): o nome bonito, com acento, para aparecer na tela.
 *
 * OBSERVAÇÕES:
 * - A Persistencia grava name() ("CALDA_CHOCOLATE") e lê com Adicional.valueOf(...).
 *   Os NOMES das constantes não podem mudar, senão o dados.txt antigo não carrega.
 * - A ordem das constantes é a ordem em que os adicionais aparecem na tela e no texto.
 * - Para mudar um preço, muda só aqui (e o README, que mostra a tabela de preços).
 *
 * DEPENDE DE: nada.
 */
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
