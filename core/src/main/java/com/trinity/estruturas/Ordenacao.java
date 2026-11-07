package com.trinity.estruturas;

import java.util.Comparator;

/** Algoritmo de ordenação: merge sort (estável, O(n log n)). */
public final class Ordenacao {

    private Ordenacao() {
    }

    public static <T> void mergeSort(T[] vetor, Comparator<? super T> comparador) {
        Object[] aux = new Object[vetor.length];
        ordenar(vetor, aux, 0, vetor.length, comparador);
    }

    public static <T> void mergeSort(ListaEncadeada<T> lista, Comparator<? super T> comparador) {
        @SuppressWarnings("unchecked")
        T[] vetor = (T[]) lista.paraVetor();
        mergeSort(vetor, comparador);
        lista.limpar();
        for (T valor : vetor) lista.adicionarFim(valor);
    }

    // ordena o intervalo [ini, fim)
    @SuppressWarnings("unchecked")
    private static <T> void ordenar(T[] v, Object[] aux, int ini, int fim, Comparator<? super T> cmp) {
        if (fim - ini < 2) return;
        int meio = (ini + fim) >>> 1;
        ordenar(v, aux, ini, meio, cmp);
        ordenar(v, aux, meio, fim, cmp);

        int i = ini, j = meio, k = ini;
        while (i < meio && j < fim) {
            aux[k++] = cmp.compare(v[j], v[i]) < 0 ? v[j++] : v[i++];
        }
        while (i < meio) aux[k++] = v[i++];
        while (j < fim) aux[k++] = v[j++];
        for (k = ini; k < fim; k++) v[k] = (T) aux[k];
    }
}
