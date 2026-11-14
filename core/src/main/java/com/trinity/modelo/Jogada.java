package com.trinity.modelo;

import com.trinity.estruturas.ListaEncadeada;

/**
 * Registro de uma jogada já feita. Os registros são empilhados numa {@code Pilha} (em {@link Partida})
 * e servem para DESFAZER: com eles dá para tirar a carta do tabuleiro e devolver as capturas.
 */
public final class Jogada {
    public final Dono dono;
    public final Carta carta;
    public final int espaco;
    public final int rotacao;
    /** Espaços cujas cartas foram capturadas por esta jogada. */
    public final ListaEncadeada<Integer> capturados;

    public Jogada(Dono dono, Carta carta, int espaco, int rotacao, ListaEncadeada<Integer> capturados) {
        this.dono = dono;
        this.carta = carta;
        this.espaco = espaco;
        this.rotacao = rotacao;
        this.capturados = capturados;
    }
}
