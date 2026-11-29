/*
 * ARQUIVO: Main.java                         PACOTE: restaurante
 * RESPONSÁVEL: Lívia Rodrigues
 *
 * RESPONSABILIDADE:
 * Ponto de entrada do programa. Só "lança" a janela do JavaFX.
 * Quem cria o gerenciador e monta as telas é o RestauranteApp.
 *
 * OBSERVAÇÕES:
 * - Por que um Main separado? Rodar direto uma classe que estende Application
 *   costuma dar o erro "JavaFX runtime components are missing" no IntelliJ.
 *   Com este lançador, o programa abre normalmente.
 *
 * DEPENDE DE: RestauranteApp.
 */
package restaurante;

import javafx.application.Application;

import restaurante.view.RestauranteApp;

public class Main {
    public static void main(String[] args) {
        Application.launch(RestauranteApp.class, args);
    }
}
