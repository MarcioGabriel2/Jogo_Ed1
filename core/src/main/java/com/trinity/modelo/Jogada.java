package com.trinity.modelo;

import com.trinity.estruturas.ListaEncadeada;

/** Registro de uma jogada, usado no histórico (pilha) para desfazer. */
public final class Jogada {
    public final Dono dono;
    public final Carta carta;
    public final int espaco;
    public final int rotacao;
    public final ListaEncadeada<Integer> capturados;

    public Jogada(Dono dono, Carta carta, int espaco, int rotacao, ListaEncadeada<Integer> capturados) {
        this.dono = dono;
        this.carta = carta;
        this.espaco = espaco;
        this.rotacao = rotacao;
        this.capturados = capturados;
    }
}
