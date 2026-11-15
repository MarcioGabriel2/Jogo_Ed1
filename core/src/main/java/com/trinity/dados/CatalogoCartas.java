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
 * Todas as cartas do jogo.
 *
 * <p>ARQUIVOS: as cartas vêm do CSV {@code assets/dados/cartas.csv} (formato {@code id;nome;a;b;c;veneno;habilidade}).
 * <p>VETOR: depois de lidas (numa lista encadeada) e ordenadas por id com merge sort, ficam num
 * vetor, o que permite a BUSCA BINÁRIA por id. A busca por nome é SEQUENCIAL.
 */
public class CatalogoCartas {

    private final Carta[] cartas;

    private CatalogoCartas(Carta[] cartas) {
        this.cartas = cartas;
    }

    /** Lê linhas no formato id;nome;a;b;c;veneno;habilidade (as duas últimas colunas são opcionais). Linhas vazias e começadas por # são ignoradas. */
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
     * Sexta coluna (opcional): número do lado (1, 2 ou 3) que carrega veneno. Vazia ou 0 = sem veneno.
     * Devolve o lado como índice (0 a 2) ou {@link Carta#SEM_VENENO}.
     */
    private static int lerLadoDoVeneno(String[] colunas) {
        if (colunas.length < 6 || colunas[5].trim().isEmpty()) return Carta.SEM_VENENO;
        int numero = Integer.parseInt(colunas[5].trim());
        return numero == 0 ? Carta.SEM_VENENO : numero - 1;
    }

    /** Sétima coluna (opcional): nome da habilidade passiva (ex.: espectral). Vazia = sem habilidade. */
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

    /** Sorteia {@code quantidade} cartas distintas do catálogo (sem repetir). */
    public ListaEncadeada<Carta> sortear(int quantidade, Random sorteio) {
        ListaEncadeada<Carta> disponiveis = todas();
        ListaEncadeada<Carta> sorteadas = new ListaEncadeada<>();
        for (int i = 0; i < quantidade; i++) {
            sorteadas.adicionarFim(disponiveis.removerEm(sorteio.nextInt(disponiveis.tamanho())));
        }
        return sorteadas;
    }

    /** Cópia da lista de cartas ordenada por um critério (ex.: soma dos lados). */
    public ListaEncadeada<Carta> ordenadas(Comparator<Carta> criterio) {
        ListaEncadeada<Carta> lista = todas();
        Ordenacao.mergeSort(lista, criterio);
        return lista;
    }
}
