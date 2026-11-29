/*
 * ARQUIVO: Alertas.java                      PACOTE: restaurante.view
 * RESPONSÁVEL: Alice Santos
 *
 * RESPONSABILIDADE:
 * Caixinhas de mensagem usadas por TODAS as telas: erro, informação e confirmação.
 * Existe para ninguém repetir o mesmo código de Alert em cada tela.
 *
 * IMPLEMENTAÇÃO (usar a classe javafx.scene.control.Alert):
 * - public static void erro(String mensagem):
 *     Alert do tipo Alert.AlertType.ERROR, título "Erro", setHeaderText(null),
 *     setContentText(mensagem) e showAndWait().
 * - public static void info(String mensagem):
 *     igual, com Alert.AlertType.INFORMATION e título "Aviso".
 * - public static boolean confirmar(String pergunta):
 *     Alert.AlertType.CONFIRMATION, título "Confirmar"; devolve true só se o usuário
 *     clicou em OK:
 *       Optional<ButtonType> resposta = alerta.showAndWait();
 *       return resposta.isPresent() && resposta.get() == ButtonType.OK;
 *
 * OBSERVAÇÕES:
 * - Os métodos são "static": as telas chamam direto, sem criar objeto
 *   (ex.: Alertas.erro(e.getMessage());).
 * - As ASSINATURAS abaixo já estão prontas para as telas poderem chamar desde já.
 *   Não mude nome nem parâmetros sem avisar o grupo; só preencha o corpo.
 * - Enquanto não estiver implementado, as telas compilam mas as mensagens não aparecem
 *   e confirmar(...) devolve sempre false.
 *
 * DEPENDE DE: nada (só JavaFX).
 */
package restaurante.view;

public class Alertas {

    public static void erro(String mensagem) {
        // TODO
    }

    public static void info(String mensagem) {
        // TODO
    }

    public static boolean confirmar(String pergunta) {
        // TODO
        return false;
    }
}
