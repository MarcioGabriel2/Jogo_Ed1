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
    void mesmaCartaNasDuasMaosNaoContaminaOutraCasa() {
        // o adversário pode sortear a mesma carta do catálogo que o jogador escolheu
        Carta repetida = new Carta(1, "R", 5, 5, 5);
        Partida p = new Partida(mao(repetida), mao(repetida), new Random(0));
        Carta doJogador = p.mao(Dono.JOGADOR).primeiro();
        Carta doAdversario = p.mao(Dono.ADVERSARIO).primeiro();
        assertNotSame(doJogador, doAdversario);

        Tabuleiro t = p.tabuleiro();
        t.jogar(8, doJogador, 0, Dono.JOGADOR);
        t.jogar(0, doAdversario, 0, Dono.ADVERSARIO); // não encosta no 8
        assertEquals(Dono.JOGADOR, t.casa(8).dono());  // continua do jogador
        assertEquals(Dono.ADVERSARIO, t.casa(0).dono());
    }

    // ---------------------------------------------------------------- veneno e efeitos

    /** Vítima no espaço 0 (do adversário) e carta venenosa do jogador no espaço 2: o lado 0 dela encosta no 0. */
    private static Carta envenenarVitima(Tabuleiro t, Carta vitima, Carta venenosa) {
        t.jogar(0, vitima, 0, Dono.ADVERSARIO);
        t.jogar(2, venenosa, 0, Dono.JOGADOR);
        return vitima;
    }

    @Test
    void venenoAtacaMesmoSemCapturar() {
        Tabuleiro t = new Tabuleiro();
        Carta vitima = new Carta(1, "V", 5, 5, 5);
        Carta venenosa = new Carta(2, "E", 1, 1, 1, 0); // lado 0 tem veneno, mas 1 < 5: não captura
        envenenarVitima(t, vitima, venenosa);
        assertEquals(Dono.ADVERSARIO, t.casa(0).dono());
        assertTrue(vitima.estaEnvenenada());
    }

    @Test
    void venenoNaoAtingeAliadoNemLadoSemVeneno() {
        Tabuleiro t = new Tabuleiro();
        Carta aliada = new Carta(1, "A", 5, 5, 5);
        t.jogar(0, aliada, 0, Dono.JOGADOR);
        t.jogar(2, new Carta(2, "E", 1, 1, 1, 0), 0, Dono.JOGADOR); // aliado: sem duelo, sem veneno
        assertFalse(aliada.estaEnvenenada());

        Tabuleiro t2 = new Tabuleiro();
        Carta inimiga = new Carta(3, "I", 5, 5, 5);
        t2.jogar(0, inimiga, 0, Dono.ADVERSARIO);
        t2.jogar(2, new Carta(4, "E", 1, 1, 1, 1), 0, Dono.JOGADOR); // veneno no lado 1, mas o lado 0 é que encosta
        assertFalse(inimiga.estaEnvenenada());
    }

    @Test
    void rotacaoMudaQualLadoEnvenena() {
        Tabuleiro t = new Tabuleiro();
        Carta vitima = new Carta(1, "V", 5, 5, 5);
        t.jogar(0, vitima, 0, Dono.ADVERSARIO);
        // o veneno está no lado 1 da carta; com rotação 1, o lado 1 é o que encosta no vizinho (lado do espaço 0)
        t.jogar(2, new Carta(2, "E", 1, 1, 1, 1), 1, Dono.JOGADOR);
        assertTrue(vitima.estaEnvenenada());
    }

    @Test
    void venenoComecaNaJogadaSeguinteEPerdeUmPontoPorTurnoEmTodosOsLados() {
        Tabuleiro t = new Tabuleiro();
        Carta vitima = envenenarVitima(t, new Carta(1, "V", 5, 6, 7), new Carta(2, "E", 1, 1, 1, 0));
        t.aplicarEfeitos(); // fim da jogada que envenenou: ainda nada
        assertEquals(5, vitima.getLado(0));
        t.aplicarEfeitos(); // 1 turno depois
        assertEquals(4, vitima.getLado(0));
        assertEquals(5, vitima.getLado(1));
        assertEquals(6, vitima.getLado(2));
        t.aplicarEfeitos();
        t.aplicarEfeitos(); // 3º turno: total -3 em cada lado
        assertEquals(2, vitima.getLado(0));
        assertEquals(3, vitima.getLado(1));
        assertEquals(4, vitima.getLado(2));
        assertFalse(vitima.estaEnvenenada());
        t.aplicarEfeitos(); // acabou: não perde mais
        assertEquals(2, vitima.getLado(0));
    }

    @Test
    void ladoComEstrelaResisteEPerdeSoUmPontoNoFim() {
        Tabuleiro t = new Tabuleiro();
        Carta vitima = envenenarVitima(t, new Carta(1, "V", Carta.ESTRELA, 5, 5), new Carta(2, "E", 1, 1, 1, 0));
        t.aplicarEfeitos();
        t.aplicarEfeitos(); // 1º turno
        t.aplicarEfeitos(); // 2º turno
        assertEquals(Carta.ESTRELA, vitima.getLado(0));
        assertEquals(3, vitima.getLado(1));
        t.aplicarEfeitos(); // 3º turno
        assertEquals(Carta.ESTRELA - 1, vitima.getLado(0));
        assertEquals(2, vitima.getLado(1));
    }

    @Test
    void ladoNuncaFicaAbaixoDeUm() {
        Tabuleiro t = new Tabuleiro();
        Carta vitima = envenenarVitima(t, new Carta(1, "V", 2, 1, 5), new Carta(2, "E", 1, 1, 1, 0));
        for (int i = 0; i < 6; i++) t.aplicarEfeitos();
        assertEquals(Carta.LADO_MINIMO, vitima.getLado(0));
        assertEquals(Carta.LADO_MINIMO, vitima.getLado(1));
        assertEquals(2, vitima.getLado(2));
    }

    @Test
    void valorEnfraquecidoValeNoDuelo() {
        Tabuleiro t = new Tabuleiro();
        Carta vitima = new Carta(1, "V", 1, 5, 1); // lado 1 (base) = 5 encosta no topo do espaço 2
        t.jogar(0, vitima, 0, Dono.ADVERSARIO);
        Carta atacante = new Carta(2, "A", 5, 3, 3);
        assertEquals(0, t.simular(2, atacante, 0, Dono.JOGADOR).tamanho()); // 3 contra 5 não captura
        vitima.alterarLado(1, -3); // enfraquecida: 5 -> 2
        assertEquals(1, t.simular(2, atacante, 0, Dono.JOGADOR).tamanho()); // 3 contra 2 captura
    }

    @Test
    void modificadorDoLadoSegueGanhosEPerdas() {
        Carta c = new Carta(1, "C", 5, 5, 2);
        c.alterarLado(0, -2);
        assertEquals(3, c.getLado(0));
        assertEquals(-2, c.getModificador(0, 0));
        c.alterarLado(0, +2); // fortalecer volta ao original: modificador zera
        assertEquals(0, c.getModificador(0, 0));
        c.alterarLado(2, -5); // 2 só pode cair até 1: o modificador registra apenas -1
        assertEquals(1, c.getLado(2));
        assertEquals(-1, c.getModificador(2, 0));
        c.alterarLado(1, +9); // 5 só pode subir até a estrela
        assertEquals(Carta.ESTRELA, c.getLado(1));
        assertEquals(5, c.getModificador(1, 0));
    }

    @Test
    void copiaMantemHabilidadeMasNaoOsEfeitos() {
        Carta c = new Carta(1, "C", 5, 5, 5, 2);
        c.alterarLado(0, -3);
        c.envenenar();
        Carta copia = c.copia();
        assertTrue(copia.venenoNoLado(2));
        assertEquals(5, copia.getLado(0));
        assertFalse(copia.estaEnvenenada());
    }

    @Test
    void escorpiaoDoCatalogoTemVenenoNoPrimeiroLado() {
        Carta escorpiao = catalogo().buscarPorNome("Escorpião");
        assertTrue(escorpiao.venenoNoLado(0));
        assertFalse(catalogo().buscarPorNome("Aranha").temVeneno());
    }

    // ------------------------------------------------------------- habilidade espectral

    private static Carta fantasma() {
        return new Carta(1, "F", 1, 1, 1, Carta.SEM_VENENO, Habilidade.ESPECTRAL);
    }

    @Test
    void fantasmaFicaIntangivelDepoisDeJogadaPorUmTurno() {
        Tabuleiro t = new Tabuleiro();
        Carta f = fantasma();
        t.jogar(2, f, 0, Dono.JOGADOR);
        assertTrue(f.estaIntangivel());      // intangível logo após jogar
        t.aplicarEfeitos();                   // fim da jogada dele: continua
        assertTrue(f.estaIntangivel());
        // jogada do adversário (turno seguinte): ele não pode ser capturado
        assertEquals(0, t.simular(0, new Carta(2, "A", 9, 9, 9), 0, Dono.ADVERSARIO).tamanho());
        t.aplicarEfeitos();                   // fim da jogada do adversário: acabou
        assertFalse(f.estaIntangivel());
        assertEquals(1, t.simular(3, new Carta(3, "B", 9, 9, 9), 0, Dono.ADVERSARIO).tamanho()); // agora captura
    }

    @Test
    void intangivelNaoSofreVenenoNemCaptura() {
        Tabuleiro t = new Tabuleiro();
        Carta f = fantasma();
        t.jogar(2, f, 0, Dono.JOGADOR);
        t.aplicarEfeitos();
        t.jogar(0, new Carta(2, "E", 9, 9, 9, 1), 0, Dono.ADVERSARIO); // forte e venenosa (lado 1 encosta no 2)
        assertEquals(Dono.JOGADOR, t.casa(2).dono());   // não foi capturado
        assertFalse(f.estaEnvenenada());                  // nem envenenado
    }

    @Test
    void fantasmaAtacaNormalmenteAoSerJogado() {
        Tabuleiro t = new Tabuleiro();
        t.jogar(0, new Carta(1, "V", 1, 1, 1), 0, Dono.ADVERSARIO);
        Carta f = new Carta(2, "F", 9, 9, 9, Carta.SEM_VENENO, Habilidade.ESPECTRAL);
        assertEquals(1, t.jogar(2, f, 0, Dono.JOGADOR).tamanho()); // captura, e só depois fica intangível
        assertTrue(f.estaIntangivel());
    }

    @Test
    void aplicarEfeitosDevolveOsEspacosQuePerderamPontos() {
        Tabuleiro t = new Tabuleiro();
        envenenarVitima(t, new Carta(1, "V", 5, 5, 5), new Carta(2, "E", 1, 1, 1, 0));
        assertEquals(0, t.aplicarEfeitos().tamanho());   // na jogada do ataque ainda não perde
        ListaEncadeada<Integer> perdeu = t.aplicarEfeitos();
        assertEquals(1, perdeu.tamanho());
        assertEquals(0, perdeu.primeiro());              // a vítima está no espaço 0
    }

    @Test
    void copiaMantemAHabilidade() {
        Carta copia = fantasma().copia();
        assertEquals(Habilidade.ESPECTRAL, copia.getHabilidade());
        assertFalse(copia.estaIntangivel());
    }

    @Test
    void fantasmaDoCatalogoTemEspectral() {
        assertEquals(Habilidade.ESPECTRAL, catalogo().buscarPorNome("Fantasma").getHabilidade());
        assertNull(catalogo().buscarPorNome("Aranha").getHabilidade());
    }

    // ------------------------------------------------------------- habilidade tóxico

    @Test
    void atacarCartaToxicaEnvenenaOAtacante() {
        Tabuleiro t = new Tabuleiro();
        t.jogar(0, new Carta(1, "T", 1, 1, 1, Carta.SEM_VENENO, Habilidade.TOXICO), 0, Dono.ADVERSARIO);
        Carta atacante = new Carta(2, "A", 9, 9, 9);
        t.jogar(2, atacante, 0, Dono.JOGADOR);          // captura a tóxica, mas ataca e fica envenenada
        assertTrue(atacante.estaEnvenenada());
    }

    @Test
    void cartaQueNaoEncostaNaToxicaNaoEhEnvenenada() {
        Tabuleiro t = new Tabuleiro();
        t.jogar(0, new Carta(1, "T", 1, 1, 1, Carta.SEM_VENENO, Habilidade.TOXICO), 0, Dono.ADVERSARIO);
        Carta longe = new Carta(2, "A", 9, 9, 9);
        t.jogar(8, longe, 0, Dono.JOGADOR);
        assertFalse(longe.estaEnvenenada());
    }

    @Test
    void cartaToxicaDoMesmoDonoNaoEnvenena() {
        Tabuleiro t = new Tabuleiro();
        t.jogar(0, new Carta(1, "T", 1, 1, 1, Carta.SEM_VENENO, Habilidade.TOXICO), 0, Dono.JOGADOR);
        Carta aliada = new Carta(2, "A", 9, 9, 9);
        t.jogar(2, aliada, 0, Dono.JOGADOR);
        assertFalse(aliada.estaEnvenenada());
    }

    @Test
    void hoverzulDoCatalogoEhToxico() {
        assertTrue(catalogo().buscarPorNome("Hoverzul").ehToxica());
        assertFalse(catalogo().buscarPorNome("Fantasma").ehToxica());
    }

    @Test
    void serpenteDoCatalogoTemVenenoNoTerceiroLado() {
        Carta serpente = catalogo().buscarPorNome("Serpente");
        assertTrue(serpente.venenoNoLado(2));
        assertFalse(catalogo().buscarPorNome("Serpente Roxa").temVeneno());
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

    @Test
    void sortearDevolveCartasDistintas() {
        CatalogoCartas cat = catalogo();
        ListaEncadeada<Carta> sorteadas = cat.sortear(Partida.CARTAS_POR_MAO, new Random(3));
        assertEquals(Partida.CARTAS_POR_MAO, sorteadas.tamanho());
        for (int i = 0; i < sorteadas.tamanho(); i++) {
            for (int j = i + 1; j < sorteadas.tamanho(); j++) {
                assertNotEquals(sorteadas.obter(i).getId(), sorteadas.obter(j).getId());
            }
        }
        assertEquals(20, cat.tamanho()); // o catálogo não perde cartas
    }

    private static CatalogoCartas catalogo() {
        try {
            return CatalogoCartas.carregar(new FileReader(Path.of("..", "assets", "dados", "cartas.csv").toFile()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
