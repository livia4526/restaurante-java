package restaurante.view;

import java.io.IOException;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

import restaurante.service.GerenciadorRestaurante;
import restaurante.service.Persistencia;

public class RestauranteApp extends Application {

    @Override
    public void start(Stage stage) {
        GerenciadorRestaurante g;
        try {
            g = new GerenciadorRestaurante(new Persistencia("dados/dados.txt"));
        } catch (IOException e) {
            Alertas.erro("Erro ao carregar os dados: " + e.getMessage());
            Platform.exit();
            return;
        }

        CardapioView cardapio = new CardapioView(g);
        MesasView mesas = new MesasView(g);
        RelatorioView relatorio = new RelatorioView(g);

        Tab abaCardapio = new Tab("Cardápio", cardapio);
        Tab abaMesas = new Tab("Mesas", mesas);
        Tab abaRelatorio = new Tab("Relatório", relatorio);

        TabPane abas = new TabPane(abaCardapio, abaMesas, abaRelatorio);
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        abas.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> {
            if (nova == abaCardapio) {
                cardapio.atualizar();
            } else if (nova == abaMesas) {
                mesas.atualizar();
            } else if (nova == abaRelatorio) {
                relatorio.atualizar();
            }
        });

        stage.setScene(new Scene(abas, 1000, 650));
        stage.setTitle("Sistema de Restaurante 2.0");
        stage.show();
    }
}
