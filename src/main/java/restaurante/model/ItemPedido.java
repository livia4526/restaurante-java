package restaurante.model;

public class ItemPedido {
    private ItemCardapio item;
    private int quantidade;

    public ItemPedido(ItemCardapio item, int quantidade) {
        if (item == null) {
            throw new IllegalArgumentException("O item não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        this.item = item;
        this.quantidade = quantidade;
    }

    public void aumentarQuantidade(int qtd) {
        if (qtd <= 0) {
            throw new IllegalArgumentException("A quantidade a aumentar deve ser maior que zero.");
        }
        quantidade += qtd;
    }

    // Tira parte da quantidade (ex.: de 3 sucos, cancelar 1).
    // Não pode tirar mais do que existe; se tirar tudo, quem remove a linha é o Pedido.
    public void diminuirQuantidade(int qtd) {
        if (qtd <= 0) {
            throw new IllegalArgumentException("A quantidade a remover deve ser maior que zero.");
        }
        if (qtd > quantidade) {
            throw new IllegalArgumentException("Não é possível remover " + qtd
                    + " unidade(s): o pedido tem só " + quantidade + ".");
        }
        quantidade -= qtd;
    }

    public double calcularSubtotal() {
        return item.calcularPreco() * quantidade;
    }

    public ItemCardapio getItem() {
        return item;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
