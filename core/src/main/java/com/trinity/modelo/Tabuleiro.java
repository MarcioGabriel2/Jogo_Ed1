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
 * <p>As 9 casas ficam num vetor. Quem encosta em quem está nas matrizes {@link #VIZINHO} e
 * {@link #LADO_VIZINHO} (linha = espaço, coluna = lado). Assim, para saber o vizinho basta
 * consultar a tabela, sem fazer conta de geometria.
 */
public class Tabuleiro {

    public static final int ESPACOS = 9;

    /** VIZINHO[espaco][lado] = espaço que encosta nesse lado, ou -1 se não tem ninguém (borda). */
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

    /** LADO_VIZINHO[espaco][lado] = qual lado do vizinho é o que encosta neste. */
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
     * Diz quais espaços seriam capturados se a carta fosse jogada ali, sem mexer no tabuleiro.
     * Só a carta que acabou de ser colocada duela: cada lado encostado numa carta inimiga compara
     * os números e o maior captura (empate não faz nada). Não tem reação em cadeia.
     */
    public ListaEncadeada<Integer> simular(int espaco, Carta carta, int rotacao, Dono dono) {
        ListaEncadeada<Integer> capturados = new ListaEncadeada<>();
        for (int lado = 0; lado < Carta.LADOS; lado++) {
            int viz = VIZINHO[espaco][lado];
            if (!ehInimigo(viz, dono)) continue;
            int meu = carta.getLado(lado, rotacao);
            int dele = casas[viz].valorNoLado(LADO_VIZINHO[espaco][lado]);
            if (meu > dele) capturados.adicionarFim(viz);
        }
        return capturados;
    }

    /**
     * O espaço existe, tem carta, ela NÃO é de {@code dono} e não está intangível?
     * (só contra inimigos atacáveis há duelo e ataque)
     */
    private boolean ehInimigo(int espaco, Dono dono) {
        return espaco >= 0 && casas[espaco] != null && casas[espaco].dono() != dono
                && !casas[espaco].carta.estaIntangivel();
    }

    /**
     * Veneno: se o lado da carta que carrega veneno está encostado em uma carta inimiga, ela é
     * envenenada. Acontece em todo ataque, mesmo que a carta atacada não seja capturada (empate ou perda).
     */
    private void envenenarVizinhos(int espaco, Carta carta, int rotacao, Dono dono) {
        for (int lado = 0; lado < Carta.LADOS; lado++) {
            int viz = VIZINHO[espaco][lado];
            int ladoDaCarta = (lado + rotacao) % Carta.LADOS;
            if (ehInimigo(viz, dono) && carta.venenoNoLado(ladoDaCarta)) {
                casas[viz].carta.envenenar();
            }
        }
    }

    /**
     * Habilidade TÓXICO: se a carta que está sendo jogada encosta em uma carta tóxica inimiga, ela ataca
     * essa carta e por isso fica envenenada (mesmo que não a capture).
     */
    private void envenenarSeAtacarToxica(int espaco, Carta atacante, Dono dono) {
        for (int lado = 0; lado < Carta.LADOS; lado++) {
            int viz = VIZINHO[espaco][lado];
            if (ehInimigo(viz, dono) && casas[viz].carta.ehToxica()) {
                atacante.envenenar();
            }
        }
    }

    /**
     * Fim de uma jogada: faz os efeitos (veneno) agirem e atualiza as habilidades (intangibilidade) em todas as
     * cartas do tabuleiro. Devolve os espaços cujas cartas PERDERAM pontos (para a tela mostrar o "-1").
     */
    public ListaEncadeada<Integer> aplicarEfeitos() {
        ListaEncadeada<Integer> enfraquecidos = new ListaEncadeada<>();
        for (int espaco = 0; espaco < ESPACOS; espaco++) {
            if (casas[espaco] != null && casas[espaco].carta.aoFimDaJogada()) {
                enfraquecidos.adicionarFim(espaco);
            }
        }
        return enfraquecidos;
    }

    /** Coloca a carta e resolve os duelos e o veneno. Retorna os espaços capturados. */
    public ListaEncadeada<Integer> jogar(int espaco, Carta carta, int rotacao, Dono dono) {
        if (casas[espaco] != null) throw new IllegalStateException("espaço ocupado: " + espaco);
        ListaEncadeada<Integer> capturados = simular(espaco, carta, rotacao, dono);
        envenenarVizinhos(espaco, carta, rotacao, dono); // antes de colocar: só vizinhos inimigos
        envenenarSeAtacarToxica(espaco, carta, dono);    // antes da captura: a carta tóxica ainda é inimiga
        casas[espaco] = new Casa(carta, rotacao);
        carta.setDono(dono);
        for (int viz : capturados) casas[viz].carta.setDono(dono);
        carta.aoSerJogada(); // habilidades (ex.: espectral) valem DEPOIS do ataque
        return capturados;
    }
}
