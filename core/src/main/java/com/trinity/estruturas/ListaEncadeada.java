package com.trinity.estruturas;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Lista simplesmente encadeada genérica, feita por nós (sem usar o java.util).
 *
 * <p>Cada elemento fica dentro de um {@link No}, que guarda o valor e quem é o próximo.
 * A lista só precisa lembrar do primeiro nó ({@code inicio}), do último ({@code fim}) e do {@code tamanho}.
 * Guardar o {@code fim} é o que deixa o adicionarFim rápido.
 *
 * <p>Custo (n = tamanho): adicionar no início ou no fim e remover o primeiro são O(1).
 * Buscar, inserir ou remover por posição são O(n), porque precisa andar nó por nó.
 *
 * <p>É usada nas mãos dos jogadores, no catálogo, nas capturas de cada jogada e nas telas.
 * A {@link Fila} e a {@link Pilha} também são feitas em cima dela.
 *
 * @param <T> tipo do que a lista guarda
 */
public class ListaEncadeada<T> implements Iterable<T> {

    /** Um nó: o valor e o próximo da fila. */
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

    // ------------------------------------------------------------ consultas

    public int tamanho() {
        return tamanho;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    /** Valor do elemento na posição {@code indice} (começa em 0). */
    public T obter(int indice) {
        checarIndice(indice);
        return noEm(indice).valor;
    }

    /** Valor do primeiro elemento, sem remover. */
    public T primeiro() {
        if (inicio == null) throw new NoSuchElementException("lista vazia");
        return inicio.valor;
    }

    /** Posição da primeira ocorrência do valor (comparado com equals), ou -1 se não existe. */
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

    // ------------------------------------------------------------ inserção

    /** Insere no começo da lista. O(1). */
    public void adicionarInicio(T valor) {
        No<T> no = new No<>(valor);
        no.proximo = inicio;
        inicio = no;
        if (fim == null) fim = no; // lista estava vazia
        tamanho++;
    }

    /** Insere no final da lista. O(1), porque a lista já sabe qual é o último nó. */
    public void adicionarFim(T valor) {
        No<T> no = new No<>(valor);
        if (fim == null) {
            inicio = no; // lista estava vazia
        } else {
            fim.proximo = no;
        }
        fim = no;
        tamanho++;
    }

    /** Insere na posição {@code indice} (0 a tamanho), empurrando os seguintes. */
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

    // ------------------------------------------------------------ remoção

    /** Remove e devolve o primeiro elemento. O(1). */
    public T removerPrimeiro() {
        if (inicio == null) throw new NoSuchElementException("lista vazia");
        T valor = inicio.valor;
        inicio = inicio.proximo;
        if (inicio == null) fim = null; // lista ficou vazia
        tamanho--;
        return valor;
    }

    /** Remove e devolve o elemento da posição {@code indice}. */
    public T removerEm(int indice) {
        checarIndice(indice);
        if (indice == 0) return removerPrimeiro();
        No<T> anterior = noEm(indice - 1);
        No<T> alvo = anterior.proximo;
        anterior.proximo = alvo.proximo; // o anterior passa a apontar para o seguinte e o alvo sai da lista
        if (alvo == fim) fim = anterior;
        tamanho--;
        return alvo.valor;
    }

    /** Remove a primeira ocorrência do valor (comparado com equals). Retorna se removeu. */
    public boolean remover(T valor) {
        int i = indiceDe(valor);
        if (i < 0) return false;
        removerEm(i);
        return true;
    }

    public void limpar() {
        inicio = null;
        fim = null;
        tamanho = 0;
    }

    // ------------------------------------------------------------ outros

    /** Ordena a lista usando o merge sort da classe {@link Ordenacao}. */
    public void ordenar(Comparator<? super T> comparador) {
        Ordenacao.mergeSort(this, comparador);
    }

    /** Copia os elementos para um vetor. A ordenação precisa disso para trabalhar por índice. */
    public Object[] paraVetor() {
        Object[] vetor = new Object[tamanho];
        int i = 0;
        for (T valor : this) vetor[i++] = valor;
        return vetor;
    }

    /** Anda do início até o nó da posição {@code indice}. Quem chama já checou se o índice existe. */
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

    /** Faz a lista funcionar no {@code for (T x : lista)}. */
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
