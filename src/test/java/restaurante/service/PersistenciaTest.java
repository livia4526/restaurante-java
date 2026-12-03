/*
 * ARQUIVO: PersistenciaTest.java             PACOTE: restaurante.service (em src/test)
 * RESPONSÁVEL: Alice Santos
 *
 * RESPONSABILIDADE:
 * Testar se a Persistencia salva e carrega o arquivo sem perder nada.
 *
 * COMO FUNCIONA:
 * - @TempDir: o JUnit cria uma pasta temporária para cada teste e apaga sozinho no final.
 *   Assim os testes NÃO mexem no dados/dados.txt de verdade.
 * - Cada teste salva alguma coisa, carrega de volta e confere se voltou igual.
 *
 * O QUE TESTA:
 * - Arquivo que não existe -> listas vazias.
 * - Cardápio com os 3 tipos (bebida, prato, sobremesa com e sem adicionais).
 * - Item desativado continua desativado depois de carregar.
 * - Pedido FECHADO volta fechado (mesma data, itens e total); pedido ABERTO volta aberto.
 * - Acentos ("Hambúrguer", "João") voltam iguais (arquivo em UTF-8).
 * - Linhas estragadas são ignoradas sem derrubar a leitura.
 *
 * DEPENDE DE: Persistencia, model/*.
 */
package restaurante.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import restaurante.model.Adicional;
import restaurante.model.Bebida;
import restaurante.model.ItemCardapio;
import restaurante.model.Mesa;
import restaurante.model.Pedido;
import restaurante.model.Prato;
import restaurante.model.Sobremesa;
import restaurante.model.TamanhoPrato;

class PersistenciaTest {

    private static final double DELTA = 0.001;

    // O JUnit preenche este atributo com uma pasta temporária nova a cada teste
    @TempDir
    Path pasta;

    // ---------------- MÉTODOS AUXILIARES ----------------

    // Cria a Persistencia apontando para um dados.txt dentro da pasta temporária
    private Persistencia criarPersistencia() {
        String arquivo = pasta.resolve("dados.txt").toString();
        return new Persistencia(arquivo);
    }

    // Monta o mapa código -> item, que o carregarPedidos precisa
    private Map<Integer, ItemCardapio> montarMapa(List<ItemCardapio> itens) {
        Map<Integer, ItemCardapio> mapa = new HashMap<>();
        for (ItemCardapio item : itens) {
            mapa.put(item.getCodigo(), item);
        }
        return mapa;
    }

    // ---------------- ARQUIVO QUE NÃO EXISTE ----------------

    @Test
    void arquivoQueNaoExisteDevolveListasVazias() throws Exception {
        Persistencia p = criarPersistencia(); // nenhum salvar foi feito: o arquivo não existe

        assertEquals(0, p.carregarCardapio().size());
        assertEquals(0, p.carregarPedidos(new HashMap<>()).size());
    }

    // ---------------- CARDÁPIO ----------------

    @Test
    void salvaECarregaOCardapioComOsTresTipos() throws Exception {
        Persistencia p = criarPersistencia();

        List<ItemCardapio> cardapio = new ArrayList<>();
        cardapio.add(new Bebida(1, "Coca-Cola", 6.0, true));                               // 8.00
        cardapio.add(new Prato(2, "Lasanha", 25.0, TamanhoPrato.MEDIO));                   // 30.00
        cardapio.add(new Sobremesa(3, "Sorvete", 7.0,
                List.of(Adicional.CALDA_CHOCOLATE, Adicional.GRANULADO)));                 // 11.50
        cardapio.add(new Sobremesa(4, "Pudim", 8.0, List.of()));                           // 8.00

        p.salvar(cardapio, new ArrayList<>()); // sem mesas
        List<ItemCardapio> lido = p.carregarCardapio();

        assertEquals(4, lido.size());

        // Bebida com gelo
        assertEquals(1, lido.get(0).getCodigo());
        assertEquals("Coca-Cola", lido.get(0).getNome());
        assertEquals("Bebida", lido.get(0).getCategoria());
        assertEquals(8.0, lido.get(0).calcularPreco(), DELTA);
        assertTrue(((Bebida) lido.get(0)).isComGelo()); // cast: trata o item como Bebida

        // Prato médio
        assertEquals(2, lido.get(1).getCodigo());
        assertEquals("Lasanha", lido.get(1).getNome());
        assertEquals(30.0, lido.get(1).calcularPreco(), DELTA);
        assertEquals(TamanhoPrato.MEDIO, ((Prato) lido.get(1)).getTamanho());

        // Sobremesa com dois adicionais
        assertEquals(3, lido.get(2).getCodigo());
        assertEquals("Sorvete", lido.get(2).getNome());
        assertEquals(11.5, lido.get(2).calcularPreco(), DELTA);
        assertEquals(List.of(Adicional.CALDA_CHOCOLATE, Adicional.GRANULADO),
                ((Sobremesa) lido.get(2)).getAdicionais());

        // Sobremesa sem adicionais
        assertEquals(4, lido.get(3).getCodigo());
        assertEquals(8.0, lido.get(3).calcularPreco(), DELTA);
        assertEquals(0, ((Sobremesa) lido.get(3)).getAdicionais().size());
    }

    @Test
    void itemDesativadoContinuaDesativadoDepoisDeCarregar() throws Exception {
        Persistencia p = criarPersistencia();

        Bebida coca = new Bebida(1, "Coca-Cola", 6.0, true);
        Bebida suco = new Bebida(2, "Suco", 5.0, false);
        coca.desativar(); // "removida" do cardápio

        List<ItemCardapio> cardapio = new ArrayList<>();
        cardapio.add(coca);
        cardapio.add(suco);
        p.salvar(cardapio, new ArrayList<>());

        List<ItemCardapio> lido = p.carregarCardapio();

        assertFalse(lido.get(0).isAtivo()); // a Coca continua desativada
        assertTrue(lido.get(1).isAtivo());  // o Suco continua ativo
    }

    // ---------------- PEDIDOS ----------------

    @Test
    void pedidoFechadoVoltaFechadoComMesmaDataEItens() throws Exception {
        Persistencia p = criarPersistencia();

        Bebida coca = new Bebida(1, "Coca-Cola", 6.0, true);                    // 8.00
        Prato lasanha = new Prato(2, "Lasanha", 25.0, TamanhoPrato.MEDIO);       // 30.00
        List<ItemCardapio> cardapio = List.of(coca, lasanha);

        // Data com milésimos, como o LocalDateTime.now() gera de verdade
        LocalDateTime momento = LocalDateTime.of(2026, 10, 5, 20, 30, 15, 123_000_000);

        Pedido pedido = new Pedido(1, 5, "Maria");
        pedido.adicionarItem(coca, 2);
        pedido.adicionarItem(lasanha, 1);
        pedido.fechar(momento);

        Mesa mesa = new Mesa(5);
        mesa.adicionarPedido(pedido);

        p.salvar(cardapio, List.of(mesa));

        // Para carregar os pedidos, primeiro carrega o cardápio e monta o mapa
        List<ItemCardapio> itensLidos = p.carregarCardapio();
        List<Pedido> lidos = p.carregarPedidos(montarMapa(itensLidos));

        assertEquals(1, lidos.size());
        Pedido lido = lidos.get(0);
        assertFalse(lido.isAberto());
        assertEquals(momento, lido.getDataHoraFechamento());
        assertEquals(1, lido.getNumero());
        assertEquals(5, lido.getNumeroMesa());
        assertEquals("Maria", lido.getNomeCliente());

        assertEquals(2, lido.getItens().size());
        assertEquals("Coca-Cola", lido.getItens().get(0).getItem().getNome());
        assertEquals(2, lido.getItens().get(0).getQuantidade());
        assertEquals("Lasanha", lido.getItens().get(1).getItem().getNome());
        assertEquals(1, lido.getItens().get(1).getQuantidade());

        assertEquals(50.6, lido.calcularTotal(), DELTA); // (16 + 30) + 10%
    }

    @Test
    void pedidoAbertoVoltaAberto() throws Exception {
        Persistencia p = criarPersistencia();

        Bebida coca = new Bebida(1, "Coca-Cola", 6.0, true);
        Pedido pedido = new Pedido(2, 7, "Pedro");
        pedido.adicionarItem(coca, 3);

        Mesa mesa = new Mesa(7);
        mesa.adicionarPedido(pedido);

        p.salvar(List.of(coca), List.of(mesa));

        List<ItemCardapio> itensLidos = p.carregarCardapio();
        List<Pedido> lidos = p.carregarPedidos(montarMapa(itensLidos));

        assertEquals(1, lidos.size());
        assertTrue(lidos.get(0).isAberto());
        assertNull(lidos.get(0).getDataHoraFechamento());
        assertEquals(7, lidos.get(0).getNumeroMesa());
        assertEquals(3, lidos.get(0).getItens().get(0).getQuantidade());
    }

    // ---------------- ACENTOS (UTF-8) ----------------

    @Test
    void nomesComAcentoVoltamIguais() throws Exception {
        Persistencia p = criarPersistencia();

        Prato hamburguer = new Prato(1, "Hambúrguer", 25.0, TamanhoPrato.GRANDE);
        Pedido pedido = new Pedido(1, 3, "João");
        pedido.adicionarItem(hamburguer, 1);

        Mesa mesa = new Mesa(3);
        mesa.adicionarPedido(pedido);

        p.salvar(List.of(hamburguer), List.of(mesa));

        List<ItemCardapio> itensLidos = p.carregarCardapio();
        List<Pedido> lidos = p.carregarPedidos(montarMapa(itensLidos));

        assertEquals("Hambúrguer", itensLidos.get(0).getNome());
        assertEquals("João", lidos.get(0).getNomeCliente());
    }

    // ---------------- LINHAS ESTRAGADAS ----------------

    // Escrevemos o arquivo "à mão" com linhas boas e ruins misturadas.
    // A leitura tem que pular as ruins e carregar as boas.
    @Test
    void linhaEstragadaEIgnoradaSemDerrubarALeitura() throws Exception {
        String conteudo = String.join("\n",
                "ITEM|BEBIDA|1|Coca-Cola|6.0|true|true",          // boa
                "ITEM|BEBIDA|2|Suco|abc|false|true",               // ruim: preço não é número
                "isto nem é uma linha do sistema",                  // ruim: lixo
                "ITEM|PRATO|3|Lasanha|25.0|GIGANTE|true",          // ruim: tamanho não existe
                "ITEM|SOBREMESA|4|Pudim|8.0|NUTELLA|true",         // ruim: adicional não existe
                "ITEM|BEBIDA|5|Agua|3.0",                           // ruim: faltam campos
                "ITEM|SOBREMESA|6|Sorvete|7.0|MORANGO|true",       // boa
                "PEDIDO|1|5|Maria|FECHADO|2026-10-05T20:30:00",    // boa
                "ITEMPEDIDO|1|1|2",                                 // boa
                "ITEMPEDIDO|99|1|2",                                // ruim: pedido 99 não existe
                "ITEMPEDIDO|1|99|2",                                // ruim: item 99 não existe
                "PEDIDO|2|5|Joao|FECHADO|data-invalida",           // ruim: data inválida
                "") ;

        Files.writeString(pasta.resolve("dados.txt"), conteudo); // grava em UTF-8

        Persistencia p = criarPersistencia();
        List<ItemCardapio> itens = p.carregarCardapio();
        List<Pedido> pedidos = p.carregarPedidos(montarMapa(itens));

        // Só as linhas boas foram carregadas: Coca-Cola e Sorvete
        assertEquals(2, itens.size());
        assertEquals("Coca-Cola", itens.get(0).getNome());
        assertEquals("Sorvete", itens.get(1).getNome());

        // Só o pedido 1, com o único item bom
        assertEquals(1, pedidos.size());
        assertEquals("Maria", pedidos.get(0).getNomeCliente());
        assertEquals(1, pedidos.get(0).getItens().size());
        assertEquals(2, pedidos.get(0).getItens().get(0).getQuantidade());
    }
}