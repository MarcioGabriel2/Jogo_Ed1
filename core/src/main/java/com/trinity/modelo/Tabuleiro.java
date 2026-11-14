package com.trinity.modelo;

import com.trinity.estruturas.ListaEncadeada;

/**
 * Tabuleiro triangular de 9 espaços:
 * <pre>
 *            0
 *         1  2  3
 *      4  5  6  7  8
 * </pre>
 * Espaços 0,1,3,4,6,8 apontam para cima; 2,5,7 apontam para baixo.
 * Os lados de cada espaço são numerados 0,1,2 em sentido horário:
 * para cima: direita, base, esquerda; para baixo: topo, direita, esquerda.
 *
 * <p>ESTRUTURAS: as casas ficam num VETOR de 9 posições e a vizinhança nas MATRIZES
 * {@link #VIZINHO} e {@link #LADO_VIZINHO} (linha = espaço, coluna = lado). Assim, descobrir
 * quem encosta em quem é só uma consulta à tabela, sem contas geométricas.
 */
public class Tabuleiro {

    public static final int ESPACOS = 9;

    /** VIZINHO[espaco][lado] = espaço vizinho, ou -1 se for a borda. */
    public static final int[][] VIZINHO = {
            {-1, 2, -1},
            {2, 5, -1},
            {0, 3, 1},
            {-1, 7, 2},
            {5, -1, -1},
            {1, 6, 4},
            {7, -1, 5},
            {3, 8, 6},
            {-1, -1, 7}
    };

    /** LADO_VIZINHO[espaco][lado] = lado do vizinho que encosta neste. */
    public static final int[][] LADO_VIZINHO = {
            {-1, 0, -1},
            {2, 0, -1},
            {1, 2, 0},
            {-1, 0, 1},
            {2, -1, -1},
            {1, 2, 0},
            {2, -1, 1},
            {1, 2, 0},
            {-1, -1, 1}
    };

    private static final boolean[] PARA_CIMA = {true, true, false, true, true, false, true, false, true};

    public static boolean apontaParaCima(int espaco) {
        return PARA_CIMA[espaco];
    }

    /** Carta colocada em um espaço. De quem ela é fica guardado na própria carta (estado). */
    public static class Casa {
        public final Carta carta;
        public final int rotacao;

        Casa(Carta carta, int rotacao) {
            this.carta = carta;
            this.rotacao = rotacao;
        }

        /** Dono atual da carta que está nesta casa. */
        public Dono dono() {
            return carta.getDono();
        }

        /** Valor visível no lado do espaço, já considerando a rotação. */
        public int valorNoLado(int lado) {
            return carta.getLado(lado, rotacao);
        }
    }

    private final Casa[] casas = new Casa[ESPACOS];

    public Casa casa(int espaco) {
        return casas[espaco];
    }

    public boolean estaVazio(int espaco) {
        return casas[espaco] == null;
    }

    public boolean estaCheio() {
        for (Casa c : casas) if (c == null) return false;
        return true;
    }

    public int contar(Dono dono) {
        int n = 0;
        for (Casa c : casas) if (c != null && c.dono() == dono) n++;
        return n;
    }

    /**
     * Espaços que seriam capturados se a carta fosse jogada, sem alterar o tabuleiro.
     * Regra: só a carta recém-colocada duela; cada lado encostado em carta inimiga compara os
     * números e o MAIOR captura (empate não faz nada). Não há reação em cadeia.
     */
    public ListaEncadeada<Integer> simular(int espaco, Carta carta, int rotacao, Dono dono) {
        ListaEncadeada<Integer> capturados = new ListaEncadeada<>();
        for (int lado = 0; lado < Carta.LADOS; lado++) {
            int viz = VIZINHO[espaco][lado];
            if (viz < 0 || casas[viz] == null || casas[viz].dono() == dono) continue;
            int meu = carta.getLado(lado, rotacao);
            int dele = casas[viz].valorNoLado(LADO_VIZINHO[espaco][lado]);
            if (meu > dele) capturados.adicionarFim(viz);
        }
        return capturados;
    }

    /** Coloca a carta e resolve os duelos. Retorna os espaços capturados. */
    public ListaEncadeada<Integer> jogar(int espaco, Carta carta, int rotacao, Dono dono) {
        if (casas[espaco] != null) throw new IllegalStateException("espaço ocupado: " + espaco);
        ListaEncadeada<Integer> capturados = simular(espaco, carta, rotacao, dono);
        casas[espaco] = new Casa(carta, rotacao);
        carta.setDono(dono);
        for (int viz : capturados) casas[viz].carta.setDono(dono);
        return capturados;
    }

    /** Desfaz uma jogada: tira a carta e devolve os capturados ao dono anterior. */
    public void desfazer(int espaco, ListaEncadeada<Integer> capturados, Dono donoOriginalDosCapturados) {
        casas[espaco].carta.setDono(null); // a carta volta a ser neutra
        casas[espaco] = null;
        for (int viz : capturados) casas[viz].carta.setDono(donoOriginalDosCapturados);
    }
}
