package com.trinity.dados;

import com.trinity.estruturas.Busca;
import com.trinity.estruturas.ListaEncadeada;
import com.trinity.estruturas.Ordenacao;
import com.trinity.modelo.Carta;
import com.trinity.modelo.Habilidade;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.Comparator;
import java.util.Random;

/**
 * Guarda todas as cartas do jogo.
 *
 * <p>As cartas são lidas do arquivo {@code assets/dados/cartas.csv}, no formato
 * {@code id;nome;a;b;c;veneno;habilidade}. Primeiro vão para uma lista encadeada, depois são
 * ordenadas por id (merge sort) e passadas para um vetor. Com o vetor ordenado dá para usar
 * busca binária no id. No nome não tem ordem, então a busca é sequencial.
 */
public class CatalogoCartas {

    private final Carta[] cartas;

    private CatalogoCartas(Carta[] cartas) {
        this.cartas = cartas;
    }

    /** Lê o CSV linha por linha. As duas últimas colunas são opcionais; linhas vazias ou com # no começo são puladas. */
    public static CatalogoCartas carregar(Reader leitor) {
        ListaEncadeada<Carta> lista = new ListaEncadeada<>();
        try (BufferedReader br = new BufferedReader(leitor)) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) continue;
                String[] p = linha.split(";");
                lista.adicionarFim(new Carta(Integer.parseInt(p[0].trim()), p[1].trim(),
                        Integer.parseInt(p[2].trim()), Integer.parseInt(p[3].trim()), Integer.parseInt(p[4].trim()),
                        lerLadoDoVeneno(p), lerHabilidade(p)));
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

    /**
     * Sexta coluna (opcional): qual lado (1, 2 ou 3) tem veneno. Vazia ou 0 quer dizer sem veneno.
     * Devolve o lado como índice (0 a 2) ou {@link Carta#SEM_VENENO}.
     */
    private static int lerLadoDoVeneno(String[] colunas) {
        if (colunas.length < 6 || colunas[5].trim().isEmpty()) return Carta.SEM_VENENO;
        int numero = Integer.parseInt(colunas[5].trim());
        return numero == 0 ? Carta.SEM_VENENO : numero - 1;
    }

    /** Sétima coluna (opcional): nome da habilidade da carta (ex.: espectral). Vazia = sem habilidade. */
    private static Habilidade lerHabilidade(String[] colunas) {
        if (colunas.length < 7 || colunas[6].trim().isEmpty()) return null;
        return Habilidade.deNome(colunas[6]);
    }

    public int tamanho() {
        return cartas.length;
    }

    public Carta obter(int indice) {
        return cartas[indice];
    }

    /** Acha a carta pelo id com busca binária (o vetor está ordenado por id). */
    public Carta buscarPorId(int id) {
        int i = Busca.binaria(cartas, id, Carta::getId, Integer::compare);
        return i < 0 ? null : cartas[i];
    }

    /** Acha a carta pelo nome com busca sequencial, sem diferenciar maiúscula de minúscula. */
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

    /** Sorteia {@code quantidade} cartas do catálogo, sem repetir nenhuma. */
    public ListaEncadeada<Carta> sortear(int quantidade, Random sorteio) {
        ListaEncadeada<Carta> disponiveis = todas();
        ListaEncadeada<Carta> sorteadas = new ListaEncadeada<>();
        for (int i = 0; i < quantidade; i++) {
            sorteadas.adicionarFim(disponiveis.removerEm(sorteio.nextInt(disponiveis.tamanho())));
        }
        return sorteadas;
    }

    /** Devolve uma cópia da lista ordenada pelo critério escolhido (ex.: soma dos lados). O catálogo original não muda. */
    public ListaEncadeada<Carta> ordenadas(Comparator<Carta> criterio) {
        ListaEncadeada<Carta> lista = todas();
        Ordenacao.mergeSort(lista, criterio);
        return lista;
    }
}
