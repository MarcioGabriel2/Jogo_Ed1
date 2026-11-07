package com.trinity.estruturas;

/** Fila (FIFO) genérica, implementada sobre a lista encadeada. */
public class Fila<T> {

    private final ListaEncadeada<T> itens = new ListaEncadeada<>();

    public void enfileirar(T valor) {
        itens.adicionarFim(valor);
    }

    public T desenfileirar() {
        return itens.removerPrimeiro();
    }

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
