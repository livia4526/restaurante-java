/*
 * ARQUIVO: PersistenciaTest.java             PACOTE: restaurante.service (em src/test)
 * RESPONSÁVEL: Alice Santos
 *
 * RESPONSABILIDADE:
 * Testar se a Persistencia salva e carrega o arquivo sem perder nada.
 *
 * COMO FUNCIONA:
 * - O JUnit cria uma pasta temporária para cada teste e apaga sozinho no final.
 *   Basta declarar um atributo assim:
 *       @TempDir
 *       Path pasta;      // import org.junit.jupiter.api.io.TempDir; import java.nio.file.Path;
 * - Caminho do arquivo no teste:
 *       String arquivo = pasta.resolve("dados.txt").toString();
 *       Persistencia p = new Persistencia(arquivo);
 * - Para salvar mesas é preciso uma Collection<Mesa>: monte uma List<Mesa> com as mesas
 *   e coloque os Pedidos nelas com mesa.adicionarPedido(pedido).
 * - Para carregar os pedidos, carregarPedidos precisa de um Map<Integer, ItemCardapio>
 *   (código -> item), montado com os itens que vieram do carregarCardapio().
 *
 * O QUE TESTAR (padrão de sempre: @Test, assertEquals, try + fail + catch):
 * - Arquivo que não existe -> carregarCardapio() e carregarPedidos(...) devolvem listas vazias.
 * - Salvar e carregar o cardápio com os 3 tipos:
 *     Bebida com gelo, Prato MEDIO, Sobremesa com CALDA_CHOCOLATE e GRANULADO,
 *     Sobremesa sem adicionais. Conferir códigos, nomes, calcularPreco() e
 *     getAdicionais() de cada um.
 * - Item desativado continua desativado depois de carregar (isAtivo() == false).
 * - Pedido FECHADO volta fechado, com a mesma data (getDataHoraFechamento()),
 *   os mesmos itens e o mesmo calcularTotal().
 * - Pedido ABERTO volta aberto.
 * - Nome com acento ("Hambúrguer", "João") volta igual (o arquivo é UTF-8).
 * - Uma linha estragada no arquivo é ignorada sem derrubar a leitura
 *   (dica: escrever o arquivo à mão com Files.writeString(...) e conferir que as
 *   linhas boas foram carregadas).
 *
 * DEPENDE DE: Persistencia, model/*.
 */
package restaurante.service;

class PersistenciaTest {
}
