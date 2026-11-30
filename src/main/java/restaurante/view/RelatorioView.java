/*
 * ARQUIVO: RelatorioView.java                PACOTE: restaurante.view
 * RESPONSÁVEL: Alice Santos
 *
 * RESPONSABILIDADE:
 * A aba "Relatório": escolher um dia no calendário e mostrar o relatório daquele dia.
 *
 * COMO FUNCIONA:
 * - A classe "extends BorderPane" (painel com áreas: topo, centro...).
 * - No TOPO (HBox): Label "Dia:", DatePicker (calendário) e botão "Gerar".
 * - No CENTRO: TextArea só de leitura, com fonte monoespaçada (as colunas ficam alinhadas).
 * - O texto do relatório NÃO é montado aqui: quem calcula tudo é a classe Relatorio.
 *   Esta tela só pega a data escolhida, pede o texto e mostra.
 *
 * DEPENDE DE: GerenciadorRestaurante, Relatorio, Alertas.
 */
package restaurante.view;

import java.time.LocalDate;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;

import restaurante.service.GerenciadorRestaurante;
import restaurante.service.Relatorio;

public class RelatorioView extends BorderPane {

    private final GerenciadorRestaurante g;

    // Atributos (e não variáveis locais) porque o método gerar() também precisa deles
    private final DatePicker data = new DatePicker(LocalDate.now()); // começa no dia de hoje
    private final TextArea texto = new TextArea();

    public RelatorioView(GerenciadorRestaurante g) {
        this.g = g;

        // ----- Topo: "Dia: [calendário] [Gerar]" -----
        Label rotulo = new Label("Dia:");
        Button botaoGerar = new Button("Gerar");

        HBox topo = new HBox(10, rotulo, data, botaoGerar); // 10 = espaço entre os componentes
        topo.setPadding(new Insets(10));
        topo.setAlignment(Pos.CENTER_LEFT);

        // ----- Centro: área de texto só para leitura -----
        texto.setEditable(false);
        texto.setFont(Font.font("Monospaced", 14)); // monoespaçada: cada letra ocupa o mesmo espaço

        setTop(topo);
        setCenter(texto);

        // Gera o relatório ao clicar no botão e também ao escolher outra data
        botaoGerar.setOnAction(e -> gerar());
        data.setOnAction(e -> gerar());

        // Já mostra o relatório de hoje assim que a tela abre
        gerar();
    }

    // O RestauranteApp chama este método ao voltar para a aba, para o relatório
    // já aparecer atualizado depois de fechar uma conta
    public void atualizar() {
        gerar();
    }

    // Pega a data escolhida, pede o relatório pronto e mostra no TextArea
    private void gerar() {
        LocalDate dia = data.getValue();

        // Se o usuário apagou a data, getValue() devolve null
        if (dia == null) {
            Alertas.info("Escolha um dia.");
            return;
        }

        try {
            Relatorio relatorio = new Relatorio(g.listarPedidosFechados());
            texto.setText(relatorio.gerarTexto(dia));
        } catch (RuntimeException e) {
            // O programa nunca pode fechar por causa de um erro
            Alertas.erro(e.getMessage());
        }
    }
}