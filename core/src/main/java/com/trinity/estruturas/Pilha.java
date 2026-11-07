package com.trinity.estruturas;

/** Pilha (LIFO) genérica, implementada sobre a lista encadeada. */
public class Pilha<T> {

    private final ListaEncadeada<T> itens = new ListaEncadeada<>();

    public void empilhar(T valor) {
        itens.adicionarInicio(valor);
    }

    public T desempilhar() {
        return itens.removerPrimeiro();
    }

    public T topo() {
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
