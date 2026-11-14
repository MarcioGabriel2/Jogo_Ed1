package com.trinity.tela;

import com.badlogic.gdx.graphics.Color;
import com.trinity.modelo.Dono;

/** Paleta de cores do jogo, num só lugar (para trocar pela ENDESGA 32 no futuro). */
final class Cores {
    static final Color FUNDO = new Color(0.82f, 0.72f, 0.52f, 1f);
    static final Color VAZIO = new Color(0.74f, 0.64f, 0.45f, 1f);
    static final Color JOGADOR = new Color(0.25f, 0.45f, 0.85f, 1f);
    static final Color ADVERSARIO = new Color(0.85f, 0.28f, 0.28f, 1f);
    static final Color FANTASMA = new Color(0.25f, 0.45f, 0.85f, 0.5f);
    static final Color NEUTRA = new Color(0.55f, 0.5f, 0.4f, 1f);
    static final Color BORDA = new Color(0.25f, 0.15f, 0.05f, 1f);
    static final Color DESTAQUE = new Color(1f, 0.85f, 0.1f, 1f);
    static final Color BOTAO = new Color(0.45f, 0.3f, 0.15f, 1f);
    static final Color BOTAO_OFF = new Color(0.6f, 0.52f, 0.4f, 1f);

    private Cores() {
    }

    static Color doDono(Dono dono) {
        return dono == Dono.JOGADOR ? JOGADOR : ADVERSARIO;
    }
}
