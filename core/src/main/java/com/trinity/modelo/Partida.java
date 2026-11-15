package com.trinity.modelo;

import com.trinity.estruturas.ListaEncadeada;

import java.util.Random;

/**
 * Estado de uma partida: tabuleiro, as duas mãos e de quem é a vez.
 * Não conhece nada de tela (só regras), por isso pode ser testada sem abrir o jogo.
 *
 * <p>Estrutura usada: mãos = {@link ListaEncadeada}.
 */
public class Partida {

    /** Quantas cartas cada jogador leva para a partida. */
    public static final int CARTAS_POR_MAO = 5;

    private final Tabuleiro tabuleiro = new Tabuleiro();
    private final ListaEncadeada<Carta> maoJogador = new ListaEncadeada<>();
    private final ListaEncadeada<Carta> maoAdversario = new ListaEncadeada<>();
    private Dono turno;

    /** Copia as cartas (instâncias novas) para as mãos e sorteia quem começa. */
    public Partida(ListaEncadeada<Carta> cartasJogador, ListaEncadeada<Carta> cartasAdversario, Random sorteio) {
        for (Carta c : cartasJogador) adicionarNaMao(maoJogador, c);
        for (Carta c : cartasAdversario) adicionarNaMao(maoAdversario, c);
        this.turno = sorteio.nextBoolean() ? Dono.JOGADOR : Dono.ADVERSARIO;
    }

    /** Põe uma CÓPIA da carta na mão, para a partida não compartilhar estado com o catálogo nem com o oponente. */
    private void adicionarNaMao(ListaEncadeada<Carta> mao, Carta carta) {
        mao.adicionarFim(carta.copia());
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

    /** Joga a carta da mão de quem está na vez, passa o turno e depois aplica os efeitos (veneno). */
    public Jogada jogar(Carta carta, int espaco, int rotacao) {
        if (terminou()) throw new IllegalStateException("partida terminada");
        if (!mao(turno).contem(carta)) throw new IllegalArgumentException("carta não está na mão");
        ListaEncadeada<Integer> capturados = tabuleiro.jogar(espaco, carta, rotacao, turno);
        mao(turno).remover(carta);
        Dono quemJogou = turno;
        turno = turno.oposto();
        // os efeitos agem DEPOIS da jogada (o veneno não age na jogada em que foi aplicado)
        ListaEncadeada<Integer> enfraquecidos = tabuleiro.aplicarEfeitos();
        return new Jogada(quemJogou, carta, espaco, rotacao, capturados, enfraquecidos);
    }
}
