package com.trinity;

import com.trinity.dados.CatalogoCartas;
import com.trinity.estruturas.ListaEncadeada;
import com.trinity.modelo.*;
import org.junit.jupiter.api.Test;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class JogoTest {

    private static ListaEncadeada<Carta> mao(Carta... cartas) {
        ListaEncadeada<Carta> l = new ListaEncadeada<>();
        for (Carta c : cartas) l.adicionarFim(c);
        return l;
    }

    @Test
    void vizinhancaEhSimetrica() {
        int contatos = 0;
        for (int e = 0; e < Tabuleiro.ESPACOS; e++) {
            for (int lado = 0; lado < 3; lado++) {
                int viz = Tabuleiro.VIZINHO[e][lado];
                if (viz < 0) continue;
                contatos++;
                int ladoViz = Tabuleiro.LADO_VIZINHO[e][lado];
                assertEquals(e, Tabuleiro.VIZINHO[viz][ladoViz], "espaço " + e + " lado " + lado);
                assertEquals(lado, Tabuleiro.LADO_VIZINHO[viz][ladoViz]);
            }
        }
        assertEquals(18, contatos); // 9 arestas internas, contadas dos dois lados
    }

    @Test
    void maiorValorCapturaEIgualNaoCaptura() {
        Tabuleiro t = new Tabuleiro();
        // espaço 2 (para baixo): lado 0 = topo, toca o lado 1 (base) do espaço 0
        t.jogar(0, new Carta(1, "A", 1, 5, 1), 0, Dono.ADVERSARIO); // base = 5
        Carta empate = new Carta(2, "B", 5, 1, 1); // topo = 5
        assertEquals(0, t.simular(2, empate, 0, Dono.JOGADOR).tamanho());
        Carta forte = new Carta(3, "C", 6, 1, 1); // topo = 6
        assertEquals(1, t.simular(2, forte, 0, Dono.JOGADOR).tamanho());
        t.jogar(2, forte, 0, Dono.JOGADOR);
        assertEquals(Dono.JOGADOR, t.casa(0).dono());
    }

    @Test
    void rotacaoMudaOsLadosQueEncostam() {
        Tabuleiro t = new Tabuleiro();
        t.jogar(0, new Carta(1, "A", 1, 5, 1), 0, Dono.ADVERSARIO); // base = 5
        Carta c = new Carta(2, "B", 1, 1, 9);
        assertEquals(0, t.simular(2, c, 0, Dono.JOGADOR).tamanho()); // topo = valor 0 = 1
        assertEquals(1, t.simular(2, c, 2, Dono.JOGADOR).tamanho()); // rotação 2: topo = valor 2 = 9
    }

    @Test
    void cartaCapturadaNaoDuelaEmCadeia() {
        Tabuleiro t = new Tabuleiro();
        t.jogar(0, new Carta(1, "A", 1, 1, 1), 0, Dono.ADVERSARIO);
        t.jogar(3, new Carta(2, "B", 1, 1, 1), 0, Dono.ADVERSARIO);
        t.jogar(7, new Carta(3, "C", 5, 5, 5), 0, Dono.ADVERSARIO); // vizinho do 3, fraco o bastante? não: 5 > 1
        // espaço 2 toca 0, 3 e 1; jogada forte captura 0 e 3, mas não o 7 (que só toca o 3)
        t.jogar(2, new Carta(4, "D", 9, 9, 9), 0, Dono.JOGADOR);
        assertEquals(Dono.JOGADOR, t.casa(0).dono());
        assertEquals(Dono.JOGADOR, t.casa(3).dono());
        assertEquals(Dono.ADVERSARIO, t.casa(7).dono());
    }

    @Test
    void partidaCompletaTermina() {
        CatalogoCartas cat = catalogo();
        ListaEncadeada<Carta> a = new ListaEncadeada<>(), b = new ListaEncadeada<>();
        for (int i = 0; i < 5; i++) {
            a.adicionarFim(cat.obter(i));
            b.adicionarFim(cat.obter(i + 5));
        }
        Partida p = new Partida(a, b, new Random(1));
        IA ia = new IA(new Random(2));
        int jogadas = 0;
        while (!p.terminou()) {
            IA.Escolha e = ia.escolher(p);
            p.jogar(e.carta, e.espaco, e.rotacao);
            jogadas++;
        }
        assertEquals(9, jogadas);
        assertEquals(9, p.tabuleiro().contar(Dono.JOGADOR) + p.tabuleiro().contar(Dono.ADVERSARIO));
    }

    @Test
    void desfazerRestauraTudo() {
        Carta fraca = new Carta(1, "A", 1, 1, 1);
        Carta forte = new Carta(2, "B", 9, 9, 9);
        Partida p = new Partida(mao(fraca), mao(forte), new Random(0));
        Dono primeiro = p.turno();
        p.jogar(p.mao(primeiro).primeiro(), 0, 0);
        Dono segundo = p.turno();
        Carta cartaDoSegundo = p.mao(segundo).primeiro();
        p.jogar(cartaDoSegundo, 2, 0);

        int antes = p.tabuleiro().contar(segundo);
        p.desfazer();
        assertTrue(p.tabuleiro().estaVazio(2));
        assertEquals(primeiro, p.tabuleiro().casa(0).dono()); // voltou ao dono original
        assertEquals(1, p.mao(segundo).tamanho());
        assertEquals(segundo, p.turno());
        assertTrue(antes >= 1);

        p.desfazer();
        assertTrue(p.tabuleiro().estaVazio(0));
        assertEquals(primeiro, p.turno());
        assertFalse(p.podeDesfazer());
    }

    @Test
    void catalogoBuscaEOrdena() {
        CatalogoCartas cat = catalogo();
        assertEquals(20, cat.tamanho());
        assertEquals("Golem", cat.buscarPorId(10).getNome());
        assertNull(cat.buscarPorId(999));
        assertEquals(20, cat.buscarPorNome("estrela").getId());
        ListaEncadeada<Carta> porSoma = cat.ordenadas(Comparator.comparingInt(Carta::soma));
        for (int i = 1; i < porSoma.tamanho(); i++) {
            assertTrue(porSoma.obter(i - 1).soma() <= porSoma.obter(i).soma());
        }
    }

    private static CatalogoCartas catalogo() {
        try {
            return CatalogoCartas.carregar(new FileReader(Path.of("..", "assets", "dados", "cartas.csv").toFile()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
