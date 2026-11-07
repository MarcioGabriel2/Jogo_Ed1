package com.trinity.modelo;

import com.trinity.estruturas.ListaEncadeada;
import com.trinity.estruturas.Pilha;

import java.util.Random;

/** Estado de uma partida: tabuleiro, mãos, turno e histórico de jogadas. */
public class Partida {

    private final Tabuleiro tabuleiro = new Tabuleiro();
    private final ListaEncadeada<Carta> maoJogador = new ListaEncadeada<>();
    private final ListaEncadeada<Carta> maoAdversario = new ListaEncadeada<>();
    private final Pilha<Jogada> historico = new Pilha<>();
    private Dono turno;

    public Partida(ListaEncadeada<Carta> cartasJogador, ListaEncadeada<Carta> cartasAdversario, Random sorteio) {
        for (Carta c : cartasJogador) maoJogador.adicionarFim(c);
        for (Carta c : cartasAdversario) maoAdversario.adicionarFim(c);
        this.turno = sorteio.nextBoolean() ? Dono.JOGADOR : Dono.ADVERSARIO;
    }

    public Tabuleiro tabuleiro() {
        return tabuleiro;
    }

    public Dono turno() {
        return turno;
    }

    public ListaEncadeada<Carta> mao(Dono dono) {
        return dono == Dono.JOGADOR ? maoJogador : maoAdversario;
    }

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

    /** Joga a carta da mão de quem está na vez. */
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

    /** Desfaz a última jogada, devolvendo a carta à mão. */
    public Jogada desfazer() {
        Jogada j = historico.desempilhar();
        // capturados eram do oponente de quem jogou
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
