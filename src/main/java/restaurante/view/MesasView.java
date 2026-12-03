package restaurante.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import restaurante.exception.MesaVaziaException;
import restaurante.model.ItemCardapio;
import restaurante.model.ItemPedido;
import restaurante.model.Mesa;
import restaurante.model.Pedido;
import restaurante.service.GerenciadorRestaurante;

/** Tela de atendimento: abertura de mesas e gerenciamento dos pedidos. */
public class MesasView extends BorderPane {

    private static final int NUMERO_DE_MESAS = 10;
    private static final Locale LOCALE_BR = new Locale("pt", "BR");

    private final GerenciadorRestaurante g;
    private final Map<Integer, Button> botoesMesas = new HashMap<>();
    private final List<ItemPedido> itensExibidos = new ArrayList<>();

    private int mesaSelecionada;

    private final Label tituloPedido = new Label("Selecione uma mesa");
    private final ListView<String> listaPedido = new ListView<>();
    private final ComboBox<ItemCardapio> seletorItem = new ComboBox<>();
    private final Spinner<Integer> quantidadeAdicionar = new Spinner<>(1, 99, 1);
    private final Spinner<Integer> quantidadeRemover = new Spinner<>(1, 99, 1);
    private final Label subtotal = new Label("Subtotal: R$ 0,00");
    private final Label taxa = new Label("Taxa de serviço (10%): R$ 0,00");
    private final Label total = new Label("Total: R$ 0,00");
    private final Button botaoAdicionar = new Button("Adicionar");
    private final Button botaoRemover = new Button("Remover");
    private final Button botaoFecharConta = new Button("Fechar conta");
    private final Button botaoCancelarMesa = new Button("Cancelar mesa");

    public MesasView(GerenciadorRestaurante g) {
        if (g == null) {
            throw new IllegalArgumentException("O gerenciador do restaurante não pode ser nulo.");
        }
        this.g = g;

        setPadding(new Insets(16));
        setLeft(criarMapaMesas());
        setCenter(criarPainelPedido());
        BorderPane.setMargin(getCenter(), new Insets(0, 0, 0, 20));

        botaoAdicionar.setOnAction(event -> adicionarItem());
        botaoRemover.setOnAction(event -> removerItem());
        botaoFecharConta.setOnAction(event -> fecharConta());
        botaoCancelarMesa.setOnAction(event -> cancelarMesa());

        atualizar();
    }

    private VBox criarMapaMesas() {
        Label titulo = new Label("Mesas");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane grade = new GridPane();
        grade.setHgap(8);
        grade.setVgap(8);

        for (int numero = 1; numero <= NUMERO_DE_MESAS; numero++) {
            final int numeroMesa = numero;
            Button botao = new Button("Mesa " + numero);
            botao.setMaxWidth(Double.MAX_VALUE);
            botao.setMinSize(82, 54);
            botao.setOnAction(event -> selecionarMesa(numeroMesa));
            botoesMesas.put(numero, botao);
            grade.add(botao, (numero - 1) % 2, (numero - 1) / 2);
        }

        VBox painel = new VBox(12, titulo, grade,
                new Label("Verde: livre   Vermelho: ocupada"));
        painel.setAlignment(Pos.TOP_LEFT);
        return painel;
    }

    private VBox criarPainelPedido() {
        tituloPedido.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        listaPedido.setPlaceholder(new Label("Abra ou selecione uma mesa para ver o pedido."));
        VBox.setVgrow(listaPedido, Priority.ALWAYS);

        seletorItem.setPromptText("Selecione um item do cardápio");
        seletorItem.setMaxWidth(Double.MAX_VALUE);
        quantidadeAdicionar.setEditable(false);
        quantidadeRemover.setEditable(false);

        HBox controlesAdicionar = new HBox(8, seletorItem, quantidadeAdicionar, botaoAdicionar);
        controlesAdicionar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(seletorItem, Priority.ALWAYS);

        HBox controlesRemover = new HBox(8,
                new Label("Quantidade:"), quantidadeRemover, botaoRemover);
        controlesRemover.setAlignment(Pos.CENTER_LEFT);

        total.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        HBox acoesMesa = new HBox(8, botaoFecharConta, botaoCancelarMesa);
        acoesMesa.setAlignment(Pos.CENTER_RIGHT);

        VBox painel = new VBox(10, tituloPedido, listaPedido, controlesAdicionar,
                controlesRemover, subtotal, taxa, total, acoesMesa);
        painel.setAlignment(Pos.TOP_LEFT);
        return painel;
    }

    private void selecionarMesa(int numeroMesa) {
        Mesa mesa = buscarMesa(numeroMesa);
        if (mesa != null && mesa.isOcupada()) {
            mesaSelecionada = numeroMesa;
            atualizar();
            return;
        }

        TextInputDialog dialogo = new TextInputDialog();
        dialogo.setTitle("Abrir mesa");
        dialogo.setHeaderText("Abrir mesa " + numeroMesa);
        dialogo.setContentText("Nome do cliente:");
        dialogo.showAndWait().ifPresent(nome -> {
            try {
                g.abrirMesa(numeroMesa, nome);
                mesaSelecionada = numeroMesa;
                atualizar();
            } catch (Exception e) {
                mostrarErro(e);
            }
        });
    }

    private void adicionarItem() {
        if (mesaSelecionada == 0) {
            Alertas.info("Selecione uma mesa primeiro.");
            return;
        }
        ItemCardapio item = seletorItem.getValue();
        if (item == null) {
            Alertas.info("Selecione um item do cardápio.");
            return;
        }

        try {
            g.adicionarItem(mesaSelecionada, item.getCodigo(), quantidadeAdicionar.getValue());
            atualizar();
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void removerItem() {
        if (mesaSelecionada == 0) {
            Alertas.info("Selecione uma mesa primeiro.");
            return;
        }
        int indice = listaPedido.getSelectionModel().getSelectedIndex();
        if (indice < 0 || indice >= itensExibidos.size()) {
            Alertas.info("Selecione um item do pedido para remover.");
            return;
        }

        try {
            int codigo = itensExibidos.get(indice).getItem().getCodigo();
            g.removerItem(mesaSelecionada, codigo, quantidadeRemover.getValue());
            atualizar();
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void fecharConta() {
        if (mesaSelecionada == 0) {
            Alertas.info("Selecione uma mesa primeiro.");
            return;
        }
        int numeroMesa = mesaSelecionada;
        if (!Alertas.confirmar("Deseja fechar a conta da mesa " + numeroMesa + "?")) {
            return;
        }

        try {
            Pedido pedido = g.fecharConta(numeroMesa);
            Alertas.info(String.format(LOCALE_BR,
                    "Conta fechada para %s.\nTotal: R$ %.2f",
                    pedido.getNomeCliente(), pedido.calcularTotal()));
            mesaSelecionada = 0;
            atualizar();
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void cancelarMesa() {
        if (mesaSelecionada == 0) {
            Alertas.info("Selecione uma mesa primeiro.");
            return;
        }
        int numeroMesa = mesaSelecionada;
        if (!Alertas.confirmar("Deseja cancelar o pedido aberto da mesa " + numeroMesa + "?")) {
            return;
        }

        try {
            g.cancelarMesa(numeroMesa);
            mesaSelecionada = 0;
            atualizar();
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private Mesa buscarMesa(int numeroMesa) {
        for (Mesa mesa : g.listarMesas()) {
            if (mesa.getNumero() == numeroMesa) {
                return mesa;
            }
        }
        return null;
    }

    private void mostrarErro(Exception erro) {
        String mensagem = erro.getMessage();
        Alertas.erro(mensagem == null || mensagem.trim().isEmpty()
                ? "Ocorreu um erro ao processar a operação." : mensagem);
    }

    /** Atualiza as cores das mesas, o cardápio e os dados do pedido selecionado. */
    public void atualizar() {
        for (int numero = 1; numero <= NUMERO_DE_MESAS; numero++) {
            Mesa mesa = buscarMesa(numero);
            boolean ocupada = mesa != null && mesa.isOcupada();
            Button botao = botoesMesas.get(numero);
            botao.setStyle(ocupada
                    ? "-fx-background-color: #e53935; -fx-text-fill: white;"
                    : "-fx-background-color: #4caf50; -fx-text-fill: white;");
            botao.setAccessibleText("Mesa " + numero + (ocupada ? ", ocupada" : ", livre"));
        }

        seletorItem.getItems().setAll(g.listarCardapio());
        seletorItem.setValue(null);

        if (mesaSelecionada == 0) {
            limparPedido("Selecione uma mesa");
            return;
        }

        try {
            Pedido pedido = g.consultarPedidoAberto(mesaSelecionada);
            tituloPedido.setText("Mesa " + mesaSelecionada + " - Cliente: " + pedido.getNomeCliente());
            itensExibidos.clear();
            listaPedido.getItems().clear();
            for (ItemPedido itemPedido : pedido.getItens()) {
                itensExibidos.add(itemPedido);
                listaPedido.getItems().add(String.format(LOCALE_BR, "%s x%d - R$ %.2f",
                        itemPedido.getItem().getNome(), itemPedido.getQuantidade(),
                        itemPedido.calcularSubtotal()));
            }
            subtotal.setText(String.format(LOCALE_BR, "Subtotal: R$ %.2f",
                    pedido.calcularSubtotal()));
            taxa.setText(String.format(LOCALE_BR, "Taxa de serviço (10%%): R$ %.2f",
                    pedido.calcularTaxaServico()));
            total.setText(String.format(LOCALE_BR, "Total: R$ %.2f", pedido.calcularTotal()));
            habilitarControles(true);
        } catch (MesaVaziaException e) {
            mesaSelecionada = 0;
            limparPedido("Selecione uma mesa");
        }
    }

    private void limparPedido(String mensagem) {
        tituloPedido.setText(mensagem);
        listaPedido.getItems().clear();
        itensExibidos.clear();
        subtotal.setText("Subtotal: R$ 0,00");
        taxa.setText("Taxa de serviço (10%): R$ 0,00");
        total.setText("Total: R$ 0,00");
        habilitarControles(false);
    }

    private void habilitarControles(boolean habilitado) {
        botaoAdicionar.setDisable(!habilitado);
        botaoRemover.setDisable(!habilitado);
        botaoFecharConta.setDisable(!habilitado);
        botaoCancelarMesa.setDisable(!habilitado);
        seletorItem.setDisable(!habilitado);
        quantidadeAdicionar.setDisable(!habilitado);
        quantidadeRemover.setDisable(!habilitado);
    }
}
