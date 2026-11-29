/*
 * ARQUIVO: RelatorioView.java                PACOTE: restaurante.view
 * RESPONSÁVEL: Alice Santos
 *
 * RESPONSABILIDADE:
 * A aba "Relatório": escolher um dia no calendário e mostrar o relatório daquele dia.
 *
 * IMPLEMENTAÇÃO:
 * - A classe "extends BorderPane".
 * - No topo (HBox): Label "Dia:", DatePicker data (começa em LocalDate.now()),
 *   e um botão "Gerar".
 * - No centro: TextArea texto, não editável (setEditable(false)), com fonte
 *   monoespaçada para as colunas ficarem alinhadas:
 *     texto.setFont(Font.font("Monospaced", 14));
 * - Botão "Gerar" (e também ao escolher outra data no DatePicker):
 *     new Relatorio(g.listarPedidosFechados()).gerarTexto(data.getValue())
 *     e colocar o resultado no TextArea (texto.setText(...)).
 * - public void atualizar(): gera de novo para a data que está no DatePicker
 *   (assim, ao voltar para esta aba depois de fechar uma conta, o relatório já aparece certo).
 *
 * TRATAMENTO DE ERROS:
 * - Se data.getValue() for null (usuário apagou a data): Alertas.info("Escolha um dia.").
 *
 * OBSERVAÇÕES:
 * - Nenhum cálculo aqui: tudo vem do Relatorio, que já está pronto.
 * - O construtor e o atualizar() já existem abaixo porque o RestauranteApp chama os dois.
 *
 * DEPENDE DE: GerenciadorRestaurante, Relatorio, Alertas.
 */
package restaurante.view;

import javafx.scene.layout.BorderPane;

import restaurante.service.GerenciadorRestaurante;

public class RelatorioView extends BorderPane {

    private final GerenciadorRestaurante g;

    public RelatorioView(GerenciadorRestaurante g) {
        this.g = g;
        // TODO: montar o DatePicker, o botão e a área de texto
    }

    public void atualizar() {
        // TODO: gerar o relatório da data escolhida
    }
}
