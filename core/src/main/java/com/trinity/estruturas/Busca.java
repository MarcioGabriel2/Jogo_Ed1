package com.trinity.estruturas;

import java.util.Comparator;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Os dois algoritmos de busca do jogo:
 * <ul>
 *   <li><b>Sequencial</b>: olha um por um até achar. Serve para qualquer lista, mas é O(n).</li>
 *   <li><b>Binária</b>: só funciona em vetor ordenado. Compara com o elemento do meio e joga fora
 *   a metade que não interessa, então é O(log n).</li>
 * </ul>
 * Quem usa é o {@code CatalogoCartas}: {@code buscarPorId} faz busca binária e {@code buscarPorNome}
 * faz busca sequencial.
 */
public final class Busca {

    private Busca() {
    }

    /** Devolve a posição do primeiro elemento que passa no teste, ou -1 se nenhum passar. */
    public static <T> int sequencial(ListaEncadeada<T> lista, Predicate<? super T> predicado) {
        int i = 0;
        for (T valor : lista) {
            if (predicado.test(valor)) return i;
            i++;
        }
        return -1;
    }

    /**
     * Busca binária num vetor que já está ordenado pela chave.
     * Devolve a posição do elemento, ou -1 se não achar.
     *
     * @param chaveDe     como pegar a chave de cada elemento (ex.: {@code Carta::getId})
     * @param comparador  como comparar duas chaves
     */
    public static <T, K> int binaria(T[] vetor, K chave, Function<? super T, ? extends K> chaveDe,
                                     Comparator<? super K> comparador) {
        int baixo = 0, alto = vetor.length - 1;
        while (baixo <= alto) {
            int meio = (baixo + alto) >>> 1;
            int cmp = comparador.compare(chaveDe.apply(vetor[meio]), chave);
            if (cmp == 0) return meio;
            if (cmp < 0) baixo = meio + 1; // o do meio é menor, então a chave só pode estar depois
            else alto = meio - 1;          // o do meio é maior, então a chave só pode estar antes
        }
        return -1;
    }
}
