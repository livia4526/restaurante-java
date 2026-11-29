/*
 * ARQUIVO: CardapioView.java                 PACOTE: restaurante.view
 * RESPONSÁVEL: Larissa Castro
 *
 * RESPONSABILIDADE:
 * A aba "Cardápio": cadastrar itens, listar (com filtro por categoria) e remover
 * itens do cardápio.
 *
 * IMPLEMENTAÇÃO:
 * - A classe "extends BorderPane" (um painel com áreas: topo, centro, esquerda...).
 *   O RestauranteApp coloca esta tela dentro da aba.
 * - FORMULÁRIO DE CADASTRO (sugestão: à esquerda, num VBox):
 *     ComboBox<String> tipo com "Bebida", "Prato", "Sobremesa";
 *     TextField nome; TextField preço (aceitar vírgula: texto.replace(',', '.'));
 *     o campo extra MUDA conforme o tipo escolhido (tipo.setOnAction(...)):
 *       Bebida    -> CheckBox "Com gelo"
 *       Prato     -> ComboBox<TamanhoPrato> (getItems().addAll(TamanhoPrato.values()))
 *       Sobremesa -> um CheckBox para cada Adicional.values()
 *                    (montar uma List<Adicional> com os marcados)
 *     Botão "Cadastrar": criar o objeto certo usando g.proximoCodigoItem()
 *       (ex.: new Bebida(g.proximoCodigoItem(), nome, preco, comGelo))
 *       e chamar g.cadastrarItem(item). Depois: limpar o formulário e atualizar().
 * - LISTAGEM (no centro):
 *     ComboBox<String> filtro com "Todos", "Bebida", "Prato", "Sobremesa";
 *     ListView<ItemCardapio> lista. A ListView mostra o toString() de cada item.
 *     "Todos" -> g.listarCardapio(); senão -> g.listarPorCategoria(filtro).
 * - Botão "Remover do cardápio": pegar lista.getSelectionModel().getSelectedItem();
 *     se for null -> Alertas.info("Selecione um item."); senão, se
 *     Alertas.confirmar("Remover ... do cardápio?") -> g.desativarItem(item.getCodigo())
 *     e atualizar().
 * - public void atualizar(): recarrega a ListView (lista.getItems().setAll(...)).
 *
 * TRATAMENTO DE ERROS (o programa NUNCA pode fechar por erro):
 * - try/catch em cada botão, mostrando Alertas.erro(e.getMessage()):
 *     NumberFormatException (preço digitado errado), IllegalArgumentException
 *     (nome vazio, preço negativo, item repetido), ItemNaoEncontradoException,
 *     RuntimeException (erro ao salvar o arquivo).
 *
 * OBSERVAÇÕES:
 * - Nenhum cálculo de preço aqui: quem calcula é o próprio item.
 * - O construtor e o atualizar() já existem abaixo porque o RestauranteApp chama os dois.
 *
 * DEPENDE DE: GerenciadorRestaurante, Bebida, Prato, Sobremesa, TamanhoPrato,
 *             Adicional, Alertas.
 */
package restaurante.view;

import javafx.scene.layout.BorderPane;

import restaurante.service.GerenciadorRestaurante;

public class CardapioView extends BorderPane {

    private final GerenciadorRestaurante g;

    public CardapioView(GerenciadorRestaurante g) {
        this.g = g;
        // TODO: montar o formulário e a listagem
    }

    public void atualizar() {
        // TODO: recarregar a lista do cardápio
    }
}
