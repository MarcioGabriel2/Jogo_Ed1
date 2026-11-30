package com.trinity.estruturas;

import java.util.Comparator;

/**
 * Merge sort (ordenação por intercalação) feito à mão.
 *
 * <p>Como funciona: divide o vetor ao meio, ordena cada metade do mesmo jeito (recursão) e depois
 * junta as duas metades já ordenadas num vetor auxiliar, sempre pegando o menor dos dois primeiros.
 * É estável (iguais ficam na ordem que estavam) e custa O(n log n).
 *
 * <p>É usado no {@code CatalogoCartas}, que ordena as cartas por id ao carregar o CSV, e na
 * {@code TelaSelecao}, quando o jogador troca a ordem (id, soma ou nome).
 */
public final class Ordenacao {

    private Ordenacao() {
    }

    /** Ordena o próprio vetor de acordo com o comparador. */
    public static <T> void mergeSort(T[] vetor, Comparator<? super T> comparador) {
        Object[] aux = new Object[vetor.length];
        ordenar(vetor, aux, 0, vetor.length, comparador);
    }

    /** Ordena uma {@link ListaEncadeada}: passa para vetor, ordena e monta a lista de novo. */
    public static <T> void mergeSort(ListaEncadeada<T> lista, Comparator<? super T> comparador) {
        @SuppressWarnings("unchecked")
        T[] vetor = (T[]) lista.paraVetor();
        mergeSort(vetor, comparador);
        lista.limpar();
        for (T valor : vetor) lista.adicionarFim(valor);
    }

    /** Ordena só a parte do vetor de {@code ini} até {@code fim - 1}. */
    @SuppressWarnings("unchecked")
    private static <T> void ordenar(T[] v, Object[] aux, int ini, int fim, Comparator<? super T> cmp) {
        if (fim - ini < 2) return; // com 0 ou 1 elemento não tem o que ordenar
        int meio = (ini + fim) >>> 1;
        ordenar(v, aux, ini, meio, cmp);
        ordenar(v, aux, meio, fim, cmp);

        // junta as duas metades (já ordenadas) no vetor auxiliar
        int i = ini, j = meio, k = ini;
        while (i < meio && j < fim) {
            // só pega o da direita se ele for menor de verdade; no empate fica o da esquerda (estável)
            aux[k++] = cmp.compare(v[j], v[i]) < 0 ? v[j++] : v[i++];
        }
        while (i < meio) aux[k++] = v[i++];
        while (j < fim) aux[k++] = v[j++];
        for (k = ini; k < fim; k++) v[k] = (T) aux[k];
    }
}
