package com.trinity.modelo;

/** De quem é uma carta no tabuleiro / de quem é a vez. Jogador = azul, adversário (IA) = vermelho. */
public enum Dono {
    JOGADOR, ADVERSARIO;

    public Dono oposto() {
        return this == JOGADOR ? ADVERSARIO : JOGADOR;
    }
}
