package com.trinity.estruturas;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

/** Lista simplesmente encadeada genérica, com ponteiros para início e fim. */
public class ListaEncadeada<T> implements Iterable<T> {

    private static class No<T> {
        T valor;
        No<T> proximo;

        No(T valor) {
            this.valor = valor;
        }
    }

    private No<T> inicio;
    private No<T> fim;
    private int tamanho;

    public int tamanho() {
        return tamanho;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public void adicionarInicio(T valor) {
        No<T> no = new No<>(valor);
        no.proximo = inicio;
        inicio = no;
        if (fim == null) fim = no;
        tamanho++;
    }

    public void adicionarFim(T valor) {
        No<T> no = new No<>(valor);
        if (fim == null) {
            inicio = no;
        } else {
            fim.proximo = no;
        }
        fim = no;
        tamanho++;
    }

    public void inserir(int indice, T valor) {
        if (indice < 0 || indice > tamanho) throw new IndexOutOfBoundsException("indice " + indice);
        if (indice == 0) {
            adicionarInicio(valor);
        } else if (indice == tamanho) {
            adicionarFim(valor);
        } else {
            No<T> anterior = noEm(indice - 1);
            No<T> no = new No<>(valor);
            no.proximo = anterior.proximo;
            anterior.proximo = no;
            tamanho++;
        }
    }

    public T obter(int indice) {
        checarIndice(indice);
        return noEm(indice).valor;
    }

    public T primeiro() {
        if (inicio == null) throw new NoSuchElementException("lista vazia");
        return inicio.valor;
    }

    public T removerPrimeiro() {
        if (inicio == null) throw new NoSuchElementException("lista vazia");
        T valor = inicio.valor;
        inicio = inicio.proximo;
        if (inicio == null) fim = null;
        tamanho--;
        return valor;
    }

    public T removerEm(int indice) {
        checarIndice(indice);
        if (indice == 0) return removerPrimeiro();
        No<T> anterior = noEm(indice - 1);
        No<T> alvo = anterior.proximo;
        anterior.proximo = alvo.proximo;
        if (alvo == fim) fim = anterior;
        tamanho--;
        return alvo.valor;
    }

    /** Remove a primeira ocorrência do valor (comparado com equals). */
    public boolean remover(T valor) {
        int i = indiceDe(valor);
        if (i < 0) return false;
        removerEm(i);
        return true;
    }

    public int indiceDe(T valor) {
        int i = 0;
        for (No<T> no = inicio; no != null; no = no.proximo, i++) {
            if (valor == null ? no.valor == null : valor.equals(no.valor)) return i;
        }
        return -1;
    }

    public boolean contem(T valor) {
        return indiceDe(valor) >= 0;
    }

    public void limpar() {
        inicio = null;
        fim = null;
        tamanho = 0;
    }

    /** Ordena a própria lista (merge sort, estável). */
    public void ordenar(Comparator<? super T> comparador) {
        Ordenacao.mergeSort(this, comparador);
    }

    public Object[] paraVetor() {
        Object[] vetor = new Object[tamanho];
        int i = 0;
        for (T valor : this) vetor[i++] = valor;
        return vetor;
    }

    private No<T> noEm(int indice) {
        No<T> no = inicio;
        for (int i = 0; i < indice; i++) no = no.proximo;
        return no;
    }

    private void checarIndice(int indice) {
        if (indice < 0 || indice >= tamanho) {
            throw new IndexOutOfBoundsException("indice " + indice + ", tamanho " + tamanho);
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private No<T> atual = inicio;

            @Override
            public boolean hasNext() {
                return atual != null;
            }

            @Override
            public T next() {
                if (atual == null) throw new NoSuchElementException();
                T valor = atual.valor;
                atual = atual.proximo;
                return valor;
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (No<T> no = inicio; no != null; no = no.proximo) {
            sb.append(no.valor);
            if (no.proximo != null) sb.append(", ");
        }
        return sb.append("]").toString();
    }
}
