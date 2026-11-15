package com.trinity.modelo;

import com.trinity.estruturas.ListaEncadeada;

/**
 * Registro de uma jogada já feita. A tela usa o registro para animar a jogada:
 * quem jogou e quais espaços foram capturados (na ordem em que viram).
 */
public final class Jogada {
    public final Dono dono;
    public final Carta carta;
    public final int espaco;
    public final int rotacao;
    /** Espaços cujas cartas foram capturadas por esta jogada. */
    public final ListaEncadeada<Integer> capturados;
    /** Espaços cujas cartas perderam pontos (veneno) ao fim desta jogada. */
    public final ListaEncadeada<Integer> enfraquecidos;

    public Jogada(Dono dono, Carta carta, int espaco, int rotacao, ListaEncadeada<Integer> capturados,
                  ListaEncadeada<Integer> enfraquecidos) {
        this.dono = dono;
        this.carta = carta;
        this.espaco = espaco;
        this.rotacao = rotacao;
        this.capturados = capturados;
        this.enfraquecidos = enfraquecidos;
    }
}
