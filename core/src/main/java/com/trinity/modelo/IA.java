package com.trinity.modelo;

import java.util.Random;

/** Adversário guloso: escolhe a jogada que mais captura, gastando cartas fracas primeiro. */
public class IA {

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

    private final Random aleatorio;

    public IA(Random aleatorio) {
        this.aleatorio = aleatorio;
    }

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
                    double nota = capturas * 100 - carta.soma() + aleatorio.nextDouble();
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
