package com.trinity.modelo;

/** Carta triangular com 3 valores (1 a 9, ou 10 = estrela), em sentido horário. */
public final class Carta {

    public static final int ESTRELA = 10;

    private final int id;
    private final String nome;
    private final int[] valores;

    public Carta(int id, String nome, int a, int b, int c) {
        for (int v : new int[]{a, b, c}) {
            if (v < 1 || v > ESTRELA) throw new IllegalArgumentException("valor fora de 1..10: " + v);
        }
        this.id = id;
        this.nome = nome;
        this.valores = new int[]{a, b, c};
    }

    public int id() {
        return id;
    }

    public String nome() {
        return nome;
    }

    /** Valor do lado i (0, 1 ou 2), sem rotação. */
    public int valor(int lado) {
        return valores[lado];
    }

    public int soma() {
        return valores[0] + valores[1] + valores[2];
    }

    @Override
    public String toString() {
        return nome + "(" + valores[0] + "," + valores[1] + "," + valores[2] + ")";
    }
}
