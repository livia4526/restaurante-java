/*
 * ARQUIVO: MesasView.java                    PACOTE: restaurante.view
 * RESPONSÁVEL: Lívia Rodrigues
 *
 * RESPONSABILIDADE:
 * A aba "Mesas": o atendimento. Mapa das mesas 1 a 10, abrir mesa, montar o pedido,
 * ver a conta, fechar a conta ou cancelar a mesa.
 *
 * IMPLEMENTAÇÃO:
 * - A classe "extends BorderPane". Guardar o número da mesa selecionada num atributo
 *   (ex.: private int mesaSelecionada = 0; 0 = nenhuma).
 * - MAPA DAS MESAS (sugestão: à esquerda, num GridPane ou FlowPane):
 *     constante NUMERO_DE_MESAS = 10; um Button para cada mesa (for de 1 a 10).
 *     Cor: verde se livre, vermelha se ocupada
 *       (botao.setStyle("-fx-background-color: #4caf50;") / "#e53935").
 *     Para saber se a mesa n está ocupada: procurar em g.listarMesas() uma Mesa com
 *     getNumero() == n e isOcupada() (mesa que nunca foi aberta não está na lista).
 *     Clique numa mesa LIVRE: TextInputDialog pedindo o nome do cliente ->
 *       g.abrirMesa(n, nome). Clique numa mesa OCUPADA: vira a mesa selecionada.
 *     Nos dois casos: atualizar().
 * - PEDIDO DA MESA SELECIONADA (no centro):
 *     Label com "Mesa 5 - Cliente: Maria";
 *     ListView<String> com uma linha por item, montada num for sobre
 *       g.consultarPedidoAberto(mesa).getItens()
 *       (ex.: "Coca-Cola x3 - R$ 24,00", usando String.format(new Locale("pt","BR"), ...));
 *     Labels de Subtotal, Taxa (10%) e Total: pedido.calcularSubtotal() etc.
 * - ADICIONAR: ComboBox<ItemCardapio> com g.listarCardapio() + Spinner<Integer>
 *     de quantidade (new Spinner<>(1, 99, 1)) + botão "Adicionar"
 *     -> g.adicionarItem(mesa, item.getCodigo(), spinner.getValue()).
 * - REMOVER: selecionar a linha na ListView + Spinner de quantidade + botão "Remover"
 *     -> g.removerItem(mesa, codigo, quantidade). Dica: guardar numa List<ItemPedido>
 *     os itens na mesma ordem da ListView, para achar o código pela posição
 *     (getSelectionModel().getSelectedIndex()).
 * - FECHAR CONTA: Alertas.confirmar(...) -> Pedido p = g.fecharConta(mesa);
 *     Alertas.info com cliente e total; mesaSelecionada = 0; atualizar().
 * - CANCELAR MESA: Alertas.confirmar(...) -> g.cancelarMesa(mesa); mesaSelecionada = 0;
 *     atualizar().
 * - public void atualizar(): repinta as cores do mapa, recarrega o ComboBox do cardápio
 *     e o pedido da mesa selecionada (sem mesa selecionada: esconder ou limpar o centro).
 *
 * TRATAMENTO DE ERROS (o programa NUNCA pode fechar por erro):
 * - try/catch em cada botão, mostrando Alertas.erro(e.getMessage()):
 *     MesaOcupadaException, MesaVaziaException, ItemNaoEncontradoException,
 *     PedidoVazioException, IllegalArgumentException (nome vazio, quantidade inválida),
 *     IllegalStateException e RuntimeException (erro ao salvar o arquivo).
 *
 * OBSERVAÇÕES:
 * - Nenhum cálculo de valores aqui: tudo vem do Pedido.
 * - O construtor e o atualizar() já existem abaixo porque o RestauranteApp chama os dois.
 *
 * DEPENDE DE: GerenciadorRestaurante, Mesa, Pedido, ItemPedido, ItemCardapio,
 *             exception/*, Alertas.
 */
package restaurante.view;

import javafx.scene.layout.BorderPane;

import restaurante.service.GerenciadorRestaurante;

public class MesasView extends BorderPane {

    private final GerenciadorRestaurante g;

    public MesasView(GerenciadorRestaurante g) {
        this.g = g;
        // TODO: montar o mapa das mesas e a área do pedido
    }

    public void atualizar() {
        // TODO: repintar o mapa e recarregar o pedido da mesa selecionada
    }
}
