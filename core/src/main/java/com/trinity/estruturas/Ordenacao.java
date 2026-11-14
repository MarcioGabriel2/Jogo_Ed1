package com.trinity.estruturas;

import java.util.Comparator;

/**
 * ALGORITMO DE ORDENAÇÃO: merge sort (ordenação por intercalação), feito à mão.
 *
 * <p>Ideia: divide o vetor ao meio, ordena cada metade (recursivamente) e depois "intercala"
 * as duas metades já ordenadas num vetor auxiliar. É estável (elementos iguais mantêm a
 * ordem original) e custa O(n log n).
 *
 * <p>Onde é usado: {@code CatalogoCartas} (ordena por id ao carregar) e {@code TelaSelecao}
 * (ordenar por id, soma ou nome).
 */
public final class Ordenacao {

    private Ordenacao() {
    }

    /** Ordena o vetor no próprio lugar, segundo o comparador. */
    public static <T> void mergeSort(T[] vetor, Comparator<? super T> comparador) {
        Object[] aux = new Object[vetor.length];
        ordenar(vetor, aux, 0, vetor.length, comparador);
    }

    /** Ordena uma {@link ListaEncadeada}: copia para vetor, ordena e reconstrói a lista. */
    public static <T> void mergeSort(ListaEncadeada<T> lista, Comparator<? super T> comparador) {
        @SuppressWarnings("unchecked")
        T[] vetor = (T[]) lista.paraVetor();
        mergeSort(vetor, comparador);
        lista.limpar();
        for (T valor : vetor) lista.adicionarFim(valor);
    }

    /** Ordena o intervalo [ini, fim) do vetor. */
    @SuppressWarnings("unchecked")
    private static <T> void ordenar(T[] v, Object[] aux, int ini, int fim, Comparator<? super T> cmp) {
        if (fim - ini < 2) return; // 0 ou 1 elemento: já está ordenado
        int meio = (ini + fim) >>> 1;
        ordenar(v, aux, ini, meio, cmp);
        ordenar(v, aux, meio, fim, cmp);

        // intercala as duas metades ordenadas: [ini, meio) e [meio, fim)
        int i = ini, j = meio, k = ini;
        while (i < meio && j < fim) {
            // só pega da direita se for estritamente menor (garante a estabilidade)
            aux[k++] = cmp.compare(v[j], v[i]) < 0 ? v[j++] : v[i++];
        }
        while (i < meio) aux[k++] = v[i++];
        while (j < fim) aux[k++] = v[j++];
        for (k = ini; k < fim; k++) v[k] = (T) aux[k];
    }
}
