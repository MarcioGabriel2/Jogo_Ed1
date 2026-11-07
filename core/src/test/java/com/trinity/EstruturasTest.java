package com.trinity;

import com.trinity.estruturas.Busca;
import com.trinity.estruturas.Fila;
import com.trinity.estruturas.ListaEncadeada;
import com.trinity.estruturas.Ordenacao;
import com.trinity.estruturas.Pilha;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class EstruturasTest {

    @Test
    void listaAdicionaRemoveEItera() {
        ListaEncadeada<String> l = new ListaEncadeada<>();
        l.adicionarFim("b");
        l.adicionarInicio("a");
        l.adicionarFim("d");
        l.inserir(2, "c");
        assertEquals("[a, b, c, d]", l.toString());
        assertEquals("c", l.removerEm(2));
        assertTrue(l.remover("d"));
        assertFalse(l.remover("zzz"));
        l.adicionarFim("e"); // garante que o ponteiro do fim continua certo
        assertEquals("[a, b, e]", l.toString());
        assertEquals(3, l.tamanho());
        assertEquals(1, l.indiceDe("b"));
    }

    @Test
    void listaVaziaLancaExcecao() {
        ListaEncadeada<Integer> l = new ListaEncadeada<>();
        assertThrows(NoSuchElementException.class, l::removerPrimeiro);
        assertThrows(IndexOutOfBoundsException.class, () -> l.obter(0));
    }

    @Test
    void pilhaEhLifo() {
        Pilha<Integer> p = new Pilha<>();
        p.empilhar(1);
        p.empilhar(2);
        p.empilhar(3);
        assertEquals(3, p.topo());
        assertEquals(3, p.desempilhar());
        assertEquals(2, p.desempilhar());
        assertEquals(1, p.desempilhar());
        assertTrue(p.estaVazia());
    }

    @Test
    void filaEhFifo() {
        Fila<Integer> f = new Fila<>();
        f.enfileirar(1);
        f.enfileirar(2);
        f.enfileirar(3);
        assertEquals(1, f.desenfileirar());
        f.enfileirar(4);
        assertEquals(2, f.desenfileirar());
        assertEquals(3, f.desenfileirar());
        assertEquals(4, f.desenfileirar());
        assertTrue(f.estaVazia());
    }

    @Test
    void mergeSortOrdenaVetorELista() {
        Integer[] v = {5, 3, 9, 1, 3, 7, 2};
        Ordenacao.mergeSort(v, Comparator.naturalOrder());
        assertArrayEquals(new Integer[]{1, 2, 3, 3, 5, 7, 9}, v);

        ListaEncadeada<Integer> l = new ListaEncadeada<>();
        for (int x : new int[]{4, 2, 8, 6}) l.adicionarFim(x);
        l.ordenar(Comparator.reverseOrder());
        assertEquals("[8, 6, 4, 2]", l.toString());
    }

    @Test
    void mergeSortEhEstavel() {
        String[] v = {"bb", "a", "cc", "d", "ee"};
        Ordenacao.mergeSort(v, Comparator.comparingInt(String::length));
        assertArrayEquals(new String[]{"a", "d", "bb", "cc", "ee"}, v);
    }

    @Test
    void buscas() {
        Integer[] v = {1, 3, 5, 7, 9, 11};
        for (int i = 0; i < v.length; i++) {
            assertEquals(i, Busca.binaria(v, v[i], x -> x, Integer::compare));
        }
        assertEquals(-1, Busca.binaria(v, 4, x -> x, Integer::compare));

        ListaEncadeada<String> l = new ListaEncadeada<>();
        l.adicionarFim("x");
        l.adicionarFim("y");
        assertEquals(1, Busca.sequencial(l, s -> s.equals("y")));
        assertEquals(-1, Busca.sequencial(l, s -> s.equals("z")));
    }
}
