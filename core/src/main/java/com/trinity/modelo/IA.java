package com.trinity.modelo;

import java.util.Random;

/**
 * Adversário controlado pelo computador (algoritmo GULOSO).
 *
 * <p>Testa todas as combinações (carta da mão × espaço vazio × 3 rotações), simula cada uma
 * sem alterar o tabuleiro e dá uma nota: cada captura vale 100 pontos e a soma da carta
 * é descontada (assim, entre jogadas iguais, ele gasta a carta mais fraca primeiro).
 * Um valor aleatório minúsculo desempata para a IA não ser sempre previsível.
 */
public class IA {

    /** Jogada escolhida pela IA. */
    public static final class Escolha {
        public final Carta carta;
        public final int espaco;
        public final int rotacao;
        public final int capturas;

        Escolha(Carta carta, int espaco, int rotacao, int capturas) {
            this.carta = carta;
            this.espaco = espaco;
            this.rotacao = rotacao;
            this.capturas = capturas;
        }
    }

    private static final int PESO_CAPTURA = 100;

    private final Random aleatorio;

    public IA(Random aleatorio) {
        this.aleatorio = aleatorio;
    }

    /** Escolhe a melhor jogada para quem está na vez na partida. */
    public Escolha escolher(Partida partida) {
        Dono eu = partida.turno();
        Tabuleiro tab = partida.tabuleiro();
        Escolha melhor = null;
        double melhorNota = Double.NEGATIVE_INFINITY;

        for (Carta carta : partida.mao(eu)) {
            for (int espaco = 0; espaco < Tabuleiro.ESPACOS; espaco++) {
                if (!tab.estaVazio(espaco)) continue;
                for (int rot = 0; rot < 3; rot++) {
                    int capturas = tab.simular(espaco, carta, rot, eu).tamanho();
                    double nota = capturas * PESO_CAPTURA - carta.soma() + aleatorio.nextDouble();
                    if (nota > melhorNota) {
                        melhorNota = nota;
                        melhor = new Escolha(carta, espaco, rot, capturas);
                    }
                }
            }
        }
        return melhor;
    }
}
