package restaurante.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Sobremesa extends ItemCardapio {

    // Adicionais escolhidos (lista fixa do enum Adicional). Pode ficar vazia.
    private List<Adicional> adicionais;

    public Sobremesa(int codigo, String nome, double precoBase, List<Adicional> adicionais) {
        super(codigo, nome, precoBase);
        if (adicionais == null) {
            throw new IllegalArgumentException("A lista de adicionais não pode ser nula (use uma lista vazia).");
        }
        // Guarda uma CÓPIA, em ordem (a mesma ordem do enum). Assim, duas sobremesas
        // com os mesmos adicionais têm listas iguais, não importa a ordem em que foram escolhidos.
        this.adicionais = new ArrayList<>(adicionais);
        Collections.sort(this.adicionais);
    }

    // Somente leitura: os adicionais não mudam depois que a sobremesa é criada
    public List<Adicional> getAdicionais() {
        return Collections.unmodifiableList(adicionais);
    }

    @Override
    public double calcularPreco() {
        double preco = getPrecoBase();
        for (Adicional adicional : adicionais) {
            preco += adicional.getPreco();
        }
        return preco;
    }

    @Override
    public String getCategoria() {
        return "Sobremesa";
    }

    // Ex.: [3] Sorvete (Sobremesa) - R$ 11,50 + Calda de chocolate, Granulado
    @Override
    public String toString() {
        if (adicionais.isEmpty()) {
            return super.toString();
        }
        String texto = super.toString() + " + ";
        for (int i = 0; i < adicionais.size(); i++) {
            if (i > 0) {
                texto += ", ";
            }
            texto += adicionais.get(i);
        }
        return texto;
    }
}
