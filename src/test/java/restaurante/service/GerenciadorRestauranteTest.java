/*
 * ARQUIVO: GerenciadorRestauranteTest.java   PACOTE: restaurante.service (em src/test)
 * RESPONSÁVEL: Lívia
 *
 * O QUE TESTA (usando new GerenciadorRestaurante() — SEM arquivo):
 * - Cadastro: códigos em sequência e código repetido recusado.
 * - buscarItem existente; inexistente -> ItemNaoEncontradoException.
 * - listarPorCategoria("Bebida") retorna só bebidas.
 * - abrirMesa e abrir de novo -> MesaOcupadaException.
 * - adicionarItem / fecharConta em mesa não aberta -> MesaVaziaException.
 * - adicionarItem ou removerItem com código inválido -> ItemNaoEncontradoException.
 * - Fluxo completo: abrir, adicionar, fecharConta -> total correto, mesa livre,
 *   pedido presente em listarPedidosFechados().
 * - Após fechar, abrir a mesma mesa para outro cliente funciona.
 * - listarMesas() em ordem de número.
 * - Item repetido recusado; mesmo nome com outra opção aceito.
 * - desativarItem: some da listagem, não pode ser pedido, continua nos pedidos
 *   antigos e pode ser cadastrado de novo.
 * - removerItem com quantidade (parte ou tudo).
 * - Conta vazia -> PedidoVazioException; cancelarMesa libera a mesa e o pedido
 *   não vai para o relatório.
 *
 * CARDÁPIO USADO (criado pelo método criarGerenciadorComCardapio()):
 *   código 1 - Coca-Cola com gelo  = R$ 8,00
 *   código 2 - Hambúrguer médio    = R$ 30,00
 *   código 3 - Pudim com calda     = R$ 11,00
 *
 * DEPENDE DE: GerenciadorRestaurante e todo o model/exception.
 */
package restaurante.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;

import org.junit.jupiter.api.Test;

import restaurante.exception.ItemNaoEncontradoException;
import restaurante.exception.MesaOcupadaException;
import restaurante.exception.MesaVaziaException;
import restaurante.exception.PedidoVazioException;
import restaurante.model.Adicional;
import restaurante.model.Bebida;
import restaurante.model.ItemCardapio;
import restaurante.model.Mesa;
import restaurante.model.Pedido;
import restaurante.model.Prato;
import restaurante.model.Sobremesa;
import restaurante.model.TamanhoPrato;

class GerenciadorRestauranteTest {

    private static final double DELTA = 0.001;

    // Método auxiliar: cada teste chama este método e recebe um gerenciador
    // NOVO, com o mesmo cardápio. Assim um teste não interfere no outro.
    // O construtor SEM Persistencia não lê nem grava nenhum arquivo.
    private GerenciadorRestaurante criarGerenciadorComCardapio() {
        GerenciadorRestaurante g = new GerenciadorRestaurante();
        g.cadastrarItem(new Bebida(g.proximoCodigoItem(), "Coca-Cola", 6.0, true));
        g.cadastrarItem(new Prato(g.proximoCodigoItem(), "Hambúrguer", 25.0, TamanhoPrato.MEDIO));
        g.cadastrarItem(new Sobremesa(g.proximoCodigoItem(), "Pudim", 8.0,
                List.of(Adicional.CALDA_CHOCOLATE)));
        return g;
    }

    // ---------------- CARDÁPIO ----------------

    @Test
    void cadastrarGeraCodigosEmSequencia() {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        assertEquals(3, g.listarCardapio().size());
        assertEquals(4, g.proximoCodigoItem()); // depois dos códigos 1, 2 e 3
    }

    @Test
    void naoPodeCadastrarDoisItensComOMesmoCodigo() {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        try {
            g.cadastrarItem(new Bebida(1, "Guaraná", 5.0, false)); // código 1 já existe
            fail("Deveria ter lançado IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // era o esperado
        }
    }

    // "throws Exception": buscarItem pode lançar uma exceção VERIFICADA
    // (ItemNaoEncontradoException). O Java obriga a tratar ou repassar;
    // num teste, a gente só repassa. Se ela acontecer, o teste falha.
    @Test
    void buscarItemQueExiste() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        ItemCardapio item = g.buscarItem(2);

        assertEquals("Hambúrguer", item.getNome());
    }

    @Test
    void buscarItemQueNaoExisteLancaExcecao() {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        try {
            g.buscarItem(99);
            fail("Deveria ter lançado ItemNaoEncontradoException");
        } catch (ItemNaoEncontradoException e) {
            // era o esperado
        }
    }

    @Test
    void listarPorCategoriaTrazSoAquelaCategoria() {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        List<ItemCardapio> bebidas = g.listarPorCategoria("Bebida");

        assertEquals(1, bebidas.size());
        assertEquals("Coca-Cola", bebidas.get(0).getNome());
    }

    // ---------------- EXCEÇÕES DE MESA E ITEM ----------------

    @Test
    void abrirMesaJaOcupadaLancaExcecao() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.abrirMesa(5, "Maria");

        try {
            g.abrirMesa(5, "João");
            fail("Deveria ter lançado MesaOcupadaException");
        } catch (MesaOcupadaException e) {
            // era o esperado
        }
    }

    @Test
    void adicionarItemEmMesaNaoAbertaLancaExcecao() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        try {
            g.adicionarItem(5, 1, 1); // ninguém abriu a mesa 5
            fail("Deveria ter lançado MesaVaziaException");
        } catch (MesaVaziaException e) {
            // era o esperado
        }
    }

    @Test
    void adicionarItemQueNaoExisteLancaExcecao() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.abrirMesa(5, "Maria");

        try {
            g.adicionarItem(5, 99, 1); // não existe item 99 no cardápio
            fail("Deveria ter lançado ItemNaoEncontradoException");
        } catch (ItemNaoEncontradoException e) {
            // era o esperado
        }
    }

    @Test
    void removerItemQueNaoEstaNoPedidoLancaExcecao() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.abrirMesa(5, "Maria");
        g.adicionarItem(5, 1, 1);

        try {
            g.removerItem(5, 3, 1); // o pudim existe no cardápio, mas não foi pedido
            fail("Deveria ter lançado ItemNaoEncontradoException");
        } catch (ItemNaoEncontradoException e) {
            // era o esperado
        }
    }

    // "throws Exception": fecharConta também declara PedidoVazioException
    @Test
    void fecharContaDeMesaNaoAbertaLancaExcecao() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        try {
            g.fecharConta(5);
            fail("Deveria ter lançado MesaVaziaException");
        } catch (MesaVaziaException e) {
            // era o esperado
        }
    }

    // ---------------- FLUXO COMPLETO ----------------

    // Simula um atendimento do começo ao fim
    @Test
    void fluxoCompletoDeAtendimento() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        g.abrirMesa(5, "Maria");
        g.adicionarItem(5, 1, 2); // 2 Coca-Cola  = 16
        g.adicionarItem(5, 2, 1); // 1 Hambúrguer = 30

        Pedido aberto = g.consultarPedidoAberto(5);
        assertEquals(46.0, aberto.calcularSubtotal(), DELTA);
        assertEquals(50.6, aberto.calcularTotal(), DELTA);   // 46 + 10%

        Pedido fechado = g.fecharConta(5);

        assertFalse(fechado.isAberto());
        assertEquals(50.6, fechado.calcularTotal(), DELTA);
        assertFalse(g.listarMesas().get(0).isOcupada());     // mesa 5 ficou livre
        assertEquals(1, g.listarPedidosFechados().size());   // e o pedido foi para o histórico
    }

    @Test
    void depoisDeFecharAMesaPodeSerAbertaParaOutroCliente() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.abrirMesa(5, "Maria");
        g.adicionarItem(5, 1, 1);
        g.fecharConta(5);

        Pedido novo = g.abrirMesa(5, "João");

        assertEquals("João", novo.getNomeCliente());
        assertEquals(2, novo.getNumero());                              // segundo pedido do dia
        assertEquals(2, g.listarMesas().get(0).getPedidos().size());    // Maria + João
    }

    @Test
    void listarMesasEmOrdemDeNumero() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.abrirMesa(7, "Ana");
        g.abrirMesa(2, "Bruno");
        g.abrirMesa(5, "Carla");

        List<Mesa> mesas = g.listarMesas();

        assertEquals(2, mesas.get(0).getNumero());
        assertEquals(5, mesas.get(1).getNumero());
        assertEquals(7, mesas.get(2).getNumero());
    }

    // ---------------- ITEM REPETIDO ----------------

    @Test
    void naoPodeCadastrarItemRepetido() {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        try {
            // a Coca-Cola com gelo já está no cardápio (código 1); nome e preço diferentes não importam
            g.cadastrarItem(new Bebida(g.proximoCodigoItem(), "  coca-cola ", 7.0, true));
            fail("Deveria ter lançado IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // era o esperado
        }
        assertEquals(3, g.listarCardapio().size());
    }

    @Test
    void mesmoNomeComOutraOpcaoPodeSerCadastrado() {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        g.cadastrarItem(new Bebida(g.proximoCodigoItem(), "Coca-Cola", 6.0, false));               // sem gelo
        g.cadastrarItem(new Prato(g.proximoCodigoItem(), "Hambúrguer", 25.0, TamanhoPrato.GRANDE)); // outro tamanho
        g.cadastrarItem(new Sobremesa(g.proximoCodigoItem(), "Pudim", 8.0, List.of()));            // sem adicionais

        assertEquals(6, g.listarCardapio().size());
    }

    // ---------------- REMOVER DO CARDÁPIO (DESATIVAR) ----------------

    @Test
    void itemDesativadoSomeDaListagemENaoPodeSerPedido() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.abrirMesa(5, "Maria");

        g.desativarItem(1); // tira a Coca-Cola do cardápio

        assertEquals(2, g.listarCardapio().size());
        assertEquals(0, g.listarPorCategoria("Bebida").size());
        try {
            g.adicionarItem(5, 1, 1);
            fail("Deveria ter lançado ItemNaoEncontradoException");
        } catch (ItemNaoEncontradoException e) {
            // era o esperado
        }
    }

    @Test
    void itemDesativadoContinuaNosPedidosAntigos() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.abrirMesa(5, "Maria");
        g.adicionarItem(5, 1, 2);      // 2 Cocas = 16
        g.fecharConta(5);

        g.desativarItem(1);

        Pedido antigo = g.listarPedidosFechados().get(0);
        assertEquals("Coca-Cola", antigo.getItens().get(0).getItem().getNome());
        assertEquals(17.6, antigo.calcularTotal(), DELTA); // 16 + 10%: a conta antiga não mudou
    }

    @Test
    void itemDesativadoPodeSerCadastradoDeNovo() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.desativarItem(1);

        g.cadastrarItem(new Bebida(g.proximoCodigoItem(), "Coca-Cola", 6.0, true)); // não é mais repetido

        assertEquals(3, g.listarCardapio().size());
        assertEquals(4, g.listarCardapio().get(2).getCodigo()); // ganha um código novo
    }

    @Test
    void desativarItemQueNaoExisteLancaExcecao() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.desativarItem(1);

        try {
            g.desativarItem(1); // já foi desativado
            fail("Deveria ter lançado ItemNaoEncontradoException");
        } catch (ItemNaoEncontradoException e) {
            // era o esperado
        }
    }

    // ---------------- REMOVER PARTE DA QUANTIDADE ----------------

    @Test
    void removerParteDaQuantidadeDoPedido() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.abrirMesa(5, "Maria");
        g.adicionarItem(5, 1, 3);   // 3 Cocas

        g.removerItem(5, 1, 1);     // cancela 1

        Pedido pedido = g.consultarPedidoAberto(5);
        assertEquals(2, pedido.getItens().get(0).getQuantidade());
        assertEquals(16.0, pedido.calcularSubtotal(), DELTA);
    }

    // ---------------- CONTA VAZIA E CANCELAR MESA ----------------

    @Test
    void naoPodeFecharContaSemItens() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.abrirMesa(5, "Maria");

        try {
            g.fecharConta(5);
            fail("Deveria ter lançado PedidoVazioException");
        } catch (PedidoVazioException e) {
            // era o esperado
        }
        assertTrue(g.listarMesas().get(0).isOcupada()); // a mesa continua aberta
        assertEquals(0, g.listarPedidosFechados().size());
    }

    @Test
    void cancelarMesaLiberaAMesaSemIrParaORelatorio() throws Exception {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();
        g.abrirMesa(5, "Maria");
        g.adicionarItem(5, 1, 1);

        g.cancelarMesa(5);

        assertFalse(g.listarMesas().get(0).isOcupada());
        assertEquals(0, g.listarPedidosFechados().size());
        assertEquals("João", g.abrirMesa(5, "João").getNomeCliente()); // pode ser aberta de novo
    }

    @Test
    void cancelarMesaNaoAbertaLancaExcecao() {
        GerenciadorRestaurante g = criarGerenciadorComCardapio();

        try {
            g.cancelarMesa(5);
            fail("Deveria ter lançado MesaVaziaException");
        } catch (MesaVaziaException e) {
            // era o esperado
        }
    }
}