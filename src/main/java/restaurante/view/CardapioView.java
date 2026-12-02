package restaurante.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import restaurante.exception.ItemNaoEncontradoException;
import restaurante.model.Adicional;
import restaurante.model.Bebida;
import restaurante.model.ItemCardapio;
import restaurante.model.Prato;
import restaurante.model.Sobremesa;
import restaurante.model.TamanhoPrato;
import restaurante.service.GerenciadorRestaurante;

public class CardapioView extends BorderPane {

    private final GerenciadorRestaurante g;
    private final ComboBox<String> tipo = new ComboBox<>();
    private final TextField nome = new TextField();
    private final TextField preco = new TextField();
    private final CheckBox comGelo = new CheckBox("Com gelo");
    private final ComboBox<TamanhoPrato> tamanho = new ComboBox<>();
    private final VBox boxAdicionais = new VBox(5);
    private final Map<Adicional, CheckBox> checks = new HashMap<>();
    private final VBox campoExtra = new VBox(5);
    private final ComboBox<String> filtro = new ComboBox<>();
    private final ListView<ItemCardapio> lista = new ListView<>();

    public CardapioView(GerenciadorRestaurante g) {
        this.g = g;
        setPadding(new Insets(10));

        tipo.getItems().addAll("Bebida", "Prato", "Sobremesa");
        tipo.setValue("Bebida");
        nome.setPromptText("Nome do item");
        preco.setPromptText("Preço (ex.: 8,50)");
        tamanho.getItems().addAll(TamanhoPrato.values());
        tamanho.setValue(TamanhoPrato.PEQUENO);
        for (Adicional a : Adicional.values()) {
            CheckBox check = new CheckBox(a.toString());
            checks.put(a, check);
            boxAdicionais.getChildren().add(check);
        }

        Button botaoCadastrar = new Button("Cadastrar");
        VBox formulario = new VBox(8, new Label("Tipo:"), tipo, new Label("Nome:"), nome,
                new Label("Preço base:"), preco, campoExtra, botaoCadastrar);
        formulario.setPadding(new Insets(0, 15, 0, 0));

        filtro.getItems().addAll("Todos", "Bebida", "Prato", "Sobremesa");
        filtro.setValue("Todos");
        Button botaoRemover = new Button("Remover do cardápio");
        VBox.setVgrow(lista, Priority.ALWAYS);

        setLeft(formulario);
        setCenter(new VBox(8, new HBox(10, new Label("Filtrar por:"), filtro), lista, botaoRemover));

        tipo.setOnAction(e -> mostrarCampoExtra());
        filtro.setOnAction(e -> atualizar());
        botaoCadastrar.setOnAction(e -> cadastrar());
        botaoRemover.setOnAction(e -> remover());

        mostrarCampoExtra();
        atualizar();
    }

    public void atualizar() {
        String f = filtro.getValue();
        lista.getItems().setAll("Todos".equals(f) ? g.listarCardapio() : g.listarPorCategoria(f));
    }

    private void mostrarCampoExtra() {
        if ("Bebida".equals(tipo.getValue())) {
            campoExtra.getChildren().setAll(comGelo);
        } else if ("Prato".equals(tipo.getValue())) {
            campoExtra.getChildren().setAll(new Label("Tamanho:"), tamanho);
        } else {
            campoExtra.getChildren().setAll(new Label("Adicionais:"), boxAdicionais);
        }
    }

    private void cadastrar() {
        try {
            double p = Double.parseDouble(preco.getText().trim().replace(',', '.'));
            if (!Double.isFinite(p)) {
                throw new NumberFormatException();
            }
            int codigo = g.proximoCodigoItem();
            String n = nome.getText().trim();
            ItemCardapio item;

            if ("Bebida".equals(tipo.getValue())) {
                item = new Bebida(codigo, n, p, comGelo.isSelected());
            } else if ("Prato".equals(tipo.getValue())) {
                item = new Prato(codigo, n, p, tamanho.getValue());
            } else {
                List<Adicional> marcados = new ArrayList<>();
                for (Adicional a : Adicional.values()) {
                    if (checks.get(a).isSelected()) {
                        marcados.add(a);
                    }
                }
                item = new Sobremesa(codigo, n, p, marcados);
            }

            g.cadastrarItem(item);
            nome.clear();
            preco.clear();
            comGelo.setSelected(false);
            tamanho.setValue(TamanhoPrato.PEQUENO);
            checks.values().forEach(c -> c.setSelected(false));
            atualizar();
        } catch (NumberFormatException e) {
            Alertas.erro("Preço inválido. Digite só números, por exemplo 8,50.");
        } catch (RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }

    private void remover() {
        ItemCardapio item = lista.getSelectionModel().getSelectedItem();
        if (item == null) {
            Alertas.info("Selecione um item.");
            return;
        }
        if (!Alertas.confirmar("Remover \"" + item.getNome() + "\" do cardápio?")) {
            return;
        }
        try {
            g.desativarItem(item.getCodigo());
            atualizar();
        } catch (ItemNaoEncontradoException | RuntimeException e) {
            Alertas.erro(e.getMessage());
        }
    }
}
