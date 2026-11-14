package com.trinity.modelo;

import com.trinity.estruturas.ListaEncadeada;
import com.trinity.estruturas.Pilha;

import java.util.Random;

/**
 * Estado de uma partida: tabuleiro, as duas mãos, de quem é a vez e o histórico de jogadas.
 * Não conhece nada de tela (só regras), por isso pode ser testada sem abrir o jogo.
 *
 * <p>Estruturas usadas: mãos = {@link ListaEncadeada}; histórico = {@link Pilha} (para desfazer).
 */
public class Partida {

    /** Quantas cartas cada jogador leva para a partida. */
    public static final int CARTAS_POR_MAO = 5;

    private final Tabuleiro tabuleiro = new Tabuleiro();
    private final ListaEncadeada<Carta> maoJogador = new ListaEncadeada<>();
    private final ListaEncadeada<Carta> maoAdversario = new ListaEncadeada<>();
    private final Pilha<Jogada> historico = new Pilha<>();
    private Dono turno;

    /** Copia as cartas para as mãos e sorteia quem começa. */
    public Partida(ListaEncadeada<Carta> cartasJogador, ListaEncadeada<Carta> cartasAdversario, Random sorteio) {
        for (Carta c : cartasJogador) adicionarNaMao(maoJogador, c);
        for (Carta c : cartasAdversario) adicionarNaMao(maoAdversario, c);
        this.turno = sorteio.nextBoolean() ? Dono.JOGADOR : Dono.ADVERSARIO;
    }

    /** Põe a carta na mão e a deixa neutra (a mesma carta pode ter vindo de uma partida anterior). */
    private void adicionarNaMao(ListaEncadeada<Carta> mao, Carta carta) {
        carta.setDono(null);
        mao.adicionarFim(carta);
    }

    public Tabuleiro tabuleiro() {
        return tabuleiro;
    }

    /** De quem é a vez. */
    public Dono turno() {
        return turno;
    }

    public ListaEncadeada<Carta> mao(Dono dono) {
        return dono == Dono.JOGADOR ? maoJogador : maoAdversario;
    }

    /** A partida acaba quando os 9 espaços estão ocupados. */
    public boolean terminou() {
        return tabuleiro.estaCheio();
    }

    /** Dono com mais cartas, ou null em caso de empate. Só faz sentido após o fim. */
    public Dono vencedor() {
        int j = tabuleiro.contar(Dono.JOGADOR);
        int a = tabuleiro.contar(Dono.ADVERSARIO);
        if (j == a) return null;
        return j > a ? Dono.JOGADOR : Dono.ADVERSARIO;
    }

    public boolean podeDesfazer() {
        return !historico.estaVazia();
    }

    /** Joga a carta da mão de quem está na vez, empilha no histórico e passa o turno. */
    public Jogada jogar(Carta carta, int espaco, int rotacao) {
        if (terminou()) throw new IllegalStateException("partida terminada");
        if (!mao(turno).contem(carta)) throw new IllegalArgumentException("carta não está na mão");
        ListaEncadeada<Integer> capturados = tabuleiro.jogar(espaco, carta, rotacao, turno);
        mao(turno).remover(carta);
        Jogada jogada = new Jogada(turno, carta, espaco, rotacao, capturados);
        historico.empilhar(jogada);
        turno = turno.oposto();
        return jogada;
    }

    /** Desfaz a última jogada (topo da pilha), devolvendo a carta à mão de quem jogou. */
    public Jogada desfazer() {
        Jogada j = historico.desempilhar();
        // as cartas capturadas pertenciam ao oponente de quem jogou
        tabuleiro.desfazer(j.espaco, j.capturados, j.dono.oposto());
        mao(j.dono).adicionarFim(j.carta);
        turno = j.dono;
        return j;
    }

    /** Desfaz até a última jogada do jogador (inclusive as respostas do adversário). */
    public void desfazerRodada() {
        while (podeDesfazer()) {
            if (desfazer().dono == Dono.JOGADOR) return;
        }
    }
}
