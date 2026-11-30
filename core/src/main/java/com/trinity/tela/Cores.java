package com.trinity.tela;

import com.badlogic.gdx.graphics.Color;
import com.trinity.modelo.Dono;

/** Paleta de cores do jogo, num só lugar (para trocar pela ENDESGA 32 no futuro). */
public final class Cores {
    static final Color FUNDO = new Color(0.45f, 0.25f, 0.22f, 1f);
    static final Color VAZIO = new Color(0.74f, 0.64f, 0.45f, 1f);
    static final Color JOGADOR = new Color(0.25f, 0.45f, 0.85f, 1f);
    static final Color ADVERSARIO = new Color(0.85f, 0.28f, 0.28f, 1f);
    /** Cor do adversário no modo daltônico: laranja avermelhado (vermillion da paleta Okabe-Ito, segura para daltonismo). */
    static final Color ADVERSARIO_DALTONICO = new Color(0.84f, 0.37f, 0f, 1f);
    static final Color FANTASMA = new Color(0.25f, 0.45f, 0.85f, 0.5f);
    static final Color NEUTRA = new Color(0.55f, 0.5f, 0.4f, 1f);
    static final Color BORDA = new Color(0.25f, 0.15f, 0.05f, 1f);
    static final Color DESTAQUE = new Color(1f, 0.85f, 0.1f, 1f);
    static final Color BOTAO = new Color(0.45f, 0.3f, 0.15f, 1f);
    static final Color BOTAO_OFF = new Color(0.6f, 0.52f, 0.4f, 1f);

    /** Cor dos nomes de efeitos (e do ícone/borda do veneno). */
    static final Color EFEITO = new Color(0.39f, 0.78f, 0.30f, 1f);
    static final Color VENENO = EFEITO;
    /** Cor dos nomes de habilidades. */
    static final Color HABILIDADE = new Color(0.72f, 0.45f, 0.95f, 1f);
    static final Color DICA_FUNDO = new Color(0.10f, 0.08f, 0.16f, 0.94f);
    static final Color PERDA = new Color(1f, 0.3f, 0.3f, 1f);
    static final Color PERDA_DALTONICA = new Color(0.9f, 0.62f, 0f, 1f);
    /** Véu escuro por cima do jogo na tela de pausa. */
    static final Color VEU = new Color(0f, 0f, 0f, 0.6f);
    static final Color PERGAMINHO = new Color(0xead4aaff);

    /** Até quantos pontos ganhos/perdidos o número continua mudando de cor. */
    private static final int MODIFICADOR_MAXIMO = 4;
    /** Normal: vermelho (perdeu) e verde (ganhou). Daltônico: laranja e azul-céu (Okabe-Ito), que quem confunde vermelho/verde distingue. */
    private static final Color[] NUMEROS_NORMAIS =
            escalaDeNumeros(new Color(1f, 0.25f, 0.25f, 1f), new Color(0.35f, 1f, 0.35f, 1f));
    private static final Color[] NUMEROS_DALTONICOS =
            escalaDeNumeros(new Color(0.9f, 0.62f, 0f, 1f), new Color(0.34f, 0.71f, 0.91f, 1f));

    /**
     * Monta a escala de cores dos números: posição m + 4 = cor de um lado com modificador m (de -4 a +4).
     * 0 = branco; cada ponto perdido/ganho se afasta um pouco mais do branco, rumo à cor do extremo.
     */
    private static Color[] escalaDeNumeros(Color enfraquecido, Color fortalecido) {
        Color[] escala = new Color[2 * MODIFICADOR_MAXIMO + 1];
        for (int m = -MODIFICADOR_MAXIMO; m <= MODIFICADOR_MAXIMO; m++) {
            Color extremo = m < 0 ? enfraquecido : fortalecido;
            float forca = Math.abs(m) / (float) MODIFICADOR_MAXIMO;
            escala[m + MODIFICADOR_MAXIMO] = new Color(Color.WHITE).lerp(extremo, forca);
        }
        return escala;
    }

    private static boolean paletaDaltonica;

    private Cores() {
    }

    /**
     * Cor do número de um lado: branco no valor original, cada ponto perdido deixa mais avermelhado e cada
     * ponto ganho mais esverdeado (laranja/azul no modo daltônico), até 4 pontos (depois disso a cor não muda mais).
     */
    static Color doModificador(int modificador) {
        int limitado = Math.max(-MODIFICADOR_MAXIMO, Math.min(MODIFICADOR_MAXIMO, modificador));
        Color[] escala = paletaDaltonica ? NUMEROS_DALTONICOS : NUMEROS_NORMAIS;
        return escala[limitado + MODIFICADOR_MAXIMO];
    }

    /** Cor do "-1" que aparece quando uma carta perde pontos (vermelho, ou laranja no modo daltônico). */
    static Color perda() {
        return paletaDaltonica ? PERDA_DALTONICA : PERDA;
    }

    /** Liga/desliga a paleta azul/laranja (modo daltônico) no lugar da azul/vermelha. */
    public static void usarPaletaDaltonica(boolean ligada) {
        paletaDaltonica = ligada;
    }

    /** Cor do adversário na paleta atual (vermelho, ou laranja no modo daltônico). */
    static Color adversario() {
        return paletaDaltonica ? ADVERSARIO_DALTONICO : ADVERSARIO;
    }

    static Color doDono(Dono dono) {
        return dono == Dono.JOGADOR ? JOGADOR : adversario();
    }
}
