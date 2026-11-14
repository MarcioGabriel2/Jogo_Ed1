package com.trinity.modelo;

/**
 * Carta triangular com 3 lados (valores de 1 a 10, onde 10 é a estrela "A")
 * e um estado que diz de quem a carta é: neutro, azul (jogador) ou vermelho (adversário).
 *
 * <p>Os lados são numerados 0, 1 e 2 em sentido horário. Girar a carta só muda qual valor
 * cai em cada lado (ver {@link #getLado(int, int)}); os valores em si não mudam.
 */
public class Carta {

    /** Quantidade de lados de uma carta. */
    public static final int LADOS = 3;

    public static final int LADO_MINIMO = 1;
    /** Valor especial da estrela (o maior possível). */
    public static final int ESTRELA = 10;

    public static final int NEUTRO = 1;
    public static final int AZUL = 2;
    public static final int VERMELHO = 3;

    private final int id;
    private final String nome;
    private int lado1, lado2, lado3;
    private int estado;

    public Carta(int id, String nome, int lado1, int lado2, int lado3) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id inválido: " + id);
        }
        validarLado(lado1);
        validarLado(lado2);
        validarLado(lado3);

        this.id = id;
        this.nome = nome;
        this.lado1 = lado1;
        this.lado2 = lado2;
        this.lado3 = lado3;
        this.estado = NEUTRO; // toda carta começa neutra
    }

    /** Lança erro se o valor não estiver entre 1 e 10. Escrito uma vez e usado em todo lugar. */
    private void validarLado(int valor) {
        if (valor < LADO_MINIMO || valor > ESTRELA) {
            throw new IllegalArgumentException("Valor de lado inválido: " + valor);
        }
    }

    private void validarEstado(int estado) {
        if (estado < NEUTRO || estado > VERMELHO) {
            throw new IllegalArgumentException("Estado inválido: " + estado);
        }
    }

    // getters

    public int getId() { return this.id; }
    public String getNome() { return this.nome; }
    public int getLado1() { return this.lado1; }
    public int getLado2() { return this.lado2; }
    public int getLado3() { return this.lado3; }
    public int getEstado() { return this.estado; }

    // setters (id e nome são final, então não têm setter)

    public void setLado1(int lado1) {
        validarLado(lado1);
        this.lado1 = lado1;
    }

    public void setLado2(int lado2) {
        validarLado(lado2);
        this.lado2 = lado2;
    }

    public void setLado3(int lado3) {
        validarLado(lado3);
        this.lado3 = lado3;
    }

    public void setEstado(int estado) {
        validarEstado(estado);
        this.estado = estado;
    }

    /** Valor do lado 0, 1 ou 2, sem rotação. */
    public int getLado(int lado) {
        switch (lado) {
            case 0: return lado1;
            case 1: return lado2;
            case 2: return lado3;
            default: throw new IllegalArgumentException("Lado inválido: " + lado);
        }
    }

    /**
     * Valor que aparece no lado {@code lado} do espaço quando a carta está girada {@code rotacao}
     * vezes (0, 1 ou 2).
     */
    public int getLado(int lado, int rotacao) {
        return getLado((lado + rotacao) % LADOS);
    }

    /** Soma dos 3 valores (usada para ordenar e pela IA). */
    public int soma() {
        return lado1 + lado2 + lado3;
    }

    /** Dono da carta como {@link Dono}, ou null se ela estiver neutra. */
    public Dono getDono() {
        if (estado == AZUL) return Dono.JOGADOR;
        if (estado == VERMELHO) return Dono.ADVERSARIO;
        return null;
    }

    /** Define o estado a partir do dono; null deixa a carta neutra. */
    public void setDono(Dono dono) {
        if (dono == null) estado = NEUTRO;
        else estado = dono == Dono.JOGADOR ? AZUL : VERMELHO;
    }

    @Override
    public String toString() {
        return nome + "(" + lado1 + "," + lado2 + "," + lado3 + ")";
    }
}
