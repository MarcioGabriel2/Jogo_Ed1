package com.trinity.tela;

import com.trinity.modelo.Carta;
import com.trinity.modelo.Tabuleiro;

/** Geometria de um triângulo equilátero na tela (vértices e pontos dos lados). */
final class Triangulo {

    /** Proporção altura/base da arte da carta: 70 px de altura para 80 px de base. */
    private static final float ALTURA = 70f / 80f;

    /** x0,y0,x1,y1,x2,y2. Para cima: esquerda, direita, topo. Para baixo: topo-esq, topo-dir, base. */
    final float[] v;
    final boolean paraCima;

    private Triangulo(boolean paraCima, float... v) {
        this.paraCima = paraCima;
        this.v = v;
    }

    /** x,y = canto inferior esquerdo. */
    static Triangulo cima(float x, float y, float lado) {
        float h = lado * ALTURA;
        return new Triangulo(true, x, y, x + lado, y, x + lado / 2, y + h);
    }

    /** x = esquerda, y = ponta de baixo. */
    static Triangulo baixo(float x, float y, float lado) {
        float h = lado * ALTURA;
        return new Triangulo(false, x, y + h, x + lado, y + h, x + lado / 2, y);
    }

    /** Triângulo do espaço do tabuleiro; (x0,y0) é o canto inferior esquerdo do tabuleiro. */
    static Triangulo doEspaco(int espaco, float x0, float y0, float lado) {
        int[] linha = {0, 1, 1, 1, 2, 2, 2, 2, 2};
        int[] coluna = {0, 0, 1, 2, 0, 1, 2, 3, 4};
        float h = lado * ALTURA;
        float x = x0 + (2 - linha[espaco]) * lado / 2 + coluna[espaco] * lado / 2;
        float y = y0 + (2 - linha[espaco]) * h;
        return Tabuleiro.apontaParaCima(espaco) ? cima(x, y, lado) : baixo(x, y, lado);
    }

    /** Valores visíveis de uma carta em cada lado do espaço, dada a rotação. */
    static int[] valores(Carta carta, int rotacao) {
        return new int[]{carta.getLado(0, rotacao), carta.getLado(1, rotacao), carta.getLado(2, rotacao)};
    }

    float largura() {
        return v[2] - v[0];
    }

    float centroX() {
        return (v[0] + v[2] + v[4]) / 3;
    }

    float centroY() {
        return (v[1] + v[3] + v[5]) / 3;
    }

    /** Ponto no meio do lado, puxado em direção ao centro (0 = na borda, 1 = no centro). */
    float[] rotulo(int lado, float puxar) {
        // a e b = índices dos dois vértices que formam o lado (a convenção dos lados está em Tabuleiro)
        int a, b;
        if (paraCima) {
            a = lado == 0 ? 1 : lado == 1 ? 0 : 2;
            b = lado == 0 ? 2 : lado == 1 ? 1 : 0;
        } else {
            a = lado == 0 ? 0 : lado == 1 ? 1 : 2;
            b = lado == 0 ? 1 : lado == 1 ? 2 : 0;
        }
        float mx = (v[a * 2] + v[b * 2]) / 2;
        float my = (v[a * 2 + 1] + v[b * 2 + 1]) / 2;
        return new float[]{mx + (centroX() - mx) * puxar, my + (centroY() - my) * puxar};
    }

    /** O ponto está dentro do triângulo? (testa de que lado de cada aresta o ponto fica) */
    boolean contem(float px, float py) {
        float d1 = sinal(px, py, v[0], v[1], v[2], v[3]);
        float d2 = sinal(px, py, v[2], v[3], v[4], v[5]);
        float d3 = sinal(px, py, v[4], v[5], v[0], v[1]);
        boolean neg = d1 < 0 || d2 < 0 || d3 < 0;
        boolean pos = d1 > 0 || d2 > 0 || d3 > 0;
        return !(neg && pos);
    }

    private static float sinal(float px, float py, float x1, float y1, float x2, float y2) {
        return (px - x2) * (y1 - y2) - (x1 - x2) * (py - y2);
    }
}
