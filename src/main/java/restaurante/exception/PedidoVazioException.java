/*
 * ARQUIVO: PedidoVazioException.java         PACOTE: restaurante.exception
 * RESPONSÁVEL: Alice Santos
 *
 * RESPONSABILIDADE:
 * Sinalizar a tentativa de fechar a conta de um pedido sem nenhum item.
 *
 * IMPLEMENTAÇÃO (já pronta, porque o GerenciadorRestaurante depende dela):
 * - extends Exception (exceção VERIFICADA: obriga o try/catch na tela).
 * - Construtor com String mensagem -> super(mensagem).
 *
 * OBSERVAÇÕES:
 * - Lançada só em GerenciadorRestaurante.fecharConta().
 * - Na tela (MesasView), mostrar a mensagem com Alertas.erro(...). A mensagem já
 *   sugere cancelar a mesa, caso ela tenha sido aberta por engano.
 *
 * DEPENDE DE: nada.
 */
package restaurante.exception;

public class PedidoVazioException extends Exception {
    public PedidoVazioException(String mensagem) {
        super(mensagem);
    }
}
