package com.trinity.dados;

import com.trinity.estruturas.Busca;
import com.trinity.estruturas.ListaEncadeada;
import com.trinity.estruturas.Ordenacao;
import com.trinity.modelo.Carta;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.Comparator;

/**
 * Todas as cartas do jogo.
 *
 * <p>ARQUIVOS: as cartas vêm do CSV {@code assets/dados/cartas.csv} (formato {@code id;nome;a;b;c}).
 * <p>VETOR: depois de lidas (numa lista encadeada) e ordenadas por id com merge sort, ficam num
 * vetor, o que permite a BUSCA BINÁRIA por id. A busca por nome é SEQUENCIAL.
 */
public class CatalogoCartas {

    private final Carta[] cartas;

    private CatalogoCartas(Carta[] cartas) {
        this.cartas = cartas;
    }

    /** Lê linhas no formato id;nome;a;b;c. Linhas vazias e começadas por # são ignoradas. */
    public static CatalogoCartas carregar(Reader leitor) {
        ListaEncadeada<Carta> lista = new ListaEncadeada<>();
        try (BufferedReader br = new BufferedReader(leitor)) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) continue;
                String[] p = linha.split(";");
                lista.adicionarFim(new Carta(Integer.parseInt(p[0].trim()), p[1].trim(),
                        Integer.parseInt(p[2].trim()), Integer.parseInt(p[3].trim()), Integer.parseInt(p[4].trim())));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        lista.ordenar(Comparator.comparingInt(Carta::getId));
        Carta[] vetor = new Carta[lista.tamanho()];
        int i = 0;
        for (Carta c : lista) vetor[i++] = c;
        return new CatalogoCartas(vetor);
    }

    public int tamanho() {
        return cartas.length;
    }

    public Carta obter(int indice) {
        return cartas[indice];
    }

    /** Busca binária (o vetor está ordenado por id). */
    public Carta buscarPorId(int id) {
        int i = Busca.binaria(cartas, id, Carta::getId, Integer::compare);
        return i < 0 ? null : cartas[i];
    }

    /** Busca sequencial por nome, ignorando maiúsculas. */
    public Carta buscarPorNome(String nome) {
        ListaEncadeada<Carta> todas = todas();
        int i = Busca.sequencial(todas, c -> c.getNome().equalsIgnoreCase(nome));
        return i < 0 ? null : todas.obter(i);
    }

    public ListaEncadeada<Carta> todas() {
        ListaEncadeada<Carta> lista = new ListaEncadeada<>();
        for (Carta c : cartas) lista.adicionarFim(c);
        return lista;
    }

    /** Cópia da lista de cartas ordenada por um critério (ex.: soma dos lados). */
    public ListaEncadeada<Carta> ordenadas(Comparator<Carta> criterio) {
        ListaEncadeada<Carta> lista = todas();
        Ordenacao.mergeSort(lista, criterio);
        return lista;
    }
}
