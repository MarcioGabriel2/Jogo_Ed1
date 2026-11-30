package com.trinity.estruturas;

/**
 * Fila genérica (FIFO: o primeiro que entra é o primeiro que sai).
 *
 * <p>Foi feita em cima da {@link ListaEncadeada}: entra pelo fim e sai pelo início,
 * os dois em O(1).
 *
 * <p>No jogo, a {@code TelaPartida} coloca nela os espaços capturados em uma jogada. Na animação,
 * as cartas viram uma de cada vez, na mesma ordem em que foram capturadas.
 *
 * @param <T> tipo do que a fila guarda
 */
public class Fila<T> {

    private final ListaEncadeada<T> itens = new ListaEncadeada<>();

    /** Coloca o valor no fim da fila. */
    public void enfileirar(T valor) {
        itens.adicionarFim(valor);
    }

    /** Remove e devolve o valor da frente. */
    public T desenfileirar() {
        return itens.removerPrimeiro();
    }

    /** Valor da frente, sem remover. */
    public T frente() {
        return itens.primeiro();
    }

    public boolean estaVazia() {
        return itens.estaVazia();
    }

    public int tamanho() {
        return itens.tamanho();
    }

    public void limpar() {
        itens.limpar();
    }
}
