package com.trinity.estruturas;

import java.util.Comparator;
import java.util.function.Function;
import java.util.function.Predicate;

/** Algoritmos de busca: sequencial (lista) e binária (vetor ordenado). */
public final class Busca {

    private Busca() {
    }

    /** Retorna o índice do primeiro elemento que satisfaz o predicado, ou -1. */
    public static <T> int sequencial(ListaEncadeada<T> lista, Predicate<? super T> predicado) {
        int i = 0;
        for (T valor : lista) {
            if (predicado.test(valor)) return i;
            i++;
        }
        return -1;
    }

    /**
     * Busca binária em vetor ordenado pela chave extraída de cada elemento.
     * Retorna o índice do elemento ou -1.
     */
    public static <T, K> int binaria(T[] vetor, K chave, Function<? super T, ? extends K> chaveDe,
                                     Comparator<? super K> comparador) {
        int baixo = 0, alto = vetor.length - 1;
        while (baixo <= alto) {
            int meio = (baixo + alto) >>> 1;
            int cmp = comparador.compare(chaveDe.apply(vetor[meio]), chave);
            if (cmp == 0) return meio;
            if (cmp < 0) baixo = meio + 1;
            else alto = meio - 1;
        }
        return -1;
    }
}
