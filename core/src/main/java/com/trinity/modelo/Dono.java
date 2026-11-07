package com.trinity.modelo;

public enum Dono {
    JOGADOR, ADVERSARIO;

    public Dono oposto() {
        return this == JOGADOR ? ADVERSARIO : JOGADOR;
    }
}
