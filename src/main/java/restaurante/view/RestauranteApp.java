/*
 * ARQUIVO: RestauranteApp.java               PACOTE: restaurante.view
 * RESPONSÁVEL: Lívia Rodrigues
 *
 * RESPONSABILIDADE:
 * A janela principal do programa. Cria o gerenciador (que carrega o dados.txt)
 * e monta as três abas: Cardápio, Mesas e Relatório.
 *
 * IMPLEMENTAÇÃO:
 * - "extends Application": é assim que o JavaFX sabe que esta classe abre uma janela.
 *   O JavaFX chama o método start(Stage stage) sozinho; o Stage é a janela.
 * - No start:
 *   1) Criar Persistencia persistencia = new Persistencia("dados/dados.txt");
 *   2) Criar GerenciadorRestaurante g = new GerenciadorRestaurante(persistencia);
 *      Esse construtor lança IOException: try/catch -> Alertas.erro("Erro ao carregar
 *      os dados: " + e.getMessage()); Platform.exit(); return;
 *   3) Criar as três telas: new CardapioView(g), new MesasView(g), new RelatorioView(g).
 *   4) TabPane com três Tab: "Cardápio", "Mesas", "Relatório"
 *      (tab.setContent(tela); tab.setClosable(false), senão aparece um X para fechar a aba).
 *   5) Ao trocar de aba, chamar atualizar() da tela escolhida, para um item recém-cadastrado
 *      aparecer na aba Mesas, por exemplo:
 *        abas.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> { ... });
 *   6) Scene cena = new Scene(abas, 1000, 650); stage.setScene(cena);
 *      stage.setTitle("Sistema de Restaurante 2.0"); stage.show();
 *
 * OBSERVAÇÕES:
 * - Nenhuma regra de negócio aqui: só liga as peças.
 * - O que já está escrito abaixo só abre uma janela vazia, para o programa rodar
 *   enquanto as telas são feitas. Substitua pelo passo a passo acima.
 *
 * DEPENDE DE: Persistencia, GerenciadorRestaurante, CardapioView, MesasView,
 *             RelatorioView, Alertas.
 */
package restaurante.view;

import javafx.application.Application;
import javafx.stage.Stage;

public class RestauranteApp extends Application {

    @Override
    public void start(Stage stage) {
        // TODO: seguir o passo a passo do comentário acima
        stage.setTitle("Sistema de Restaurante 2.0");
        stage.show();
    }
}
