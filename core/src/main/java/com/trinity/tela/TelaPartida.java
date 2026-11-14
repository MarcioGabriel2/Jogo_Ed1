package com.trinity.tela;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.trinity.TrinityGame;
import com.trinity.estruturas.Fila;
import com.trinity.estruturas.ListaEncadeada;
import com.trinity.modelo.Carta;
import com.trinity.modelo.Dono;
import com.trinity.modelo.IA;
import com.trinity.modelo.Jogada;
import com.trinity.modelo.Partida;
import com.trinity.modelo.Tabuleiro;

import java.util.Random;

/**
 * Tela da partida: jogador (azul) contra a IA (vermelho).
 * Cada quadro faz {@code atualizar} (entrada + lógica, delegando as regras a {@link Partida})
 * e depois {@code desenhar}.
 */
public class TelaPartida extends TelaBase {

    private static final float TAB_X = 400f, TAB_Y = 130f;
    private static final float MAO_Y = 525f, MAO_PASSO = 112f; // cartas da mão se sobrepõem
    private static final float MAO_X_JOGADOR = 60f, MAO_X_ADVERSARIO = 1060f;
    private static final float SALTO_SELECIONADA = 36f;
    private static final float ESPERA_IA = 0.9f;
    /** Tempo, em segundos, entre uma carta capturada virar e a próxima. */
    private static final float INTERVALO_CAPTURA = 0.4f;
    private static final float BTN_X = 560f, BTN_Y = 40f, BTN_W = 160f, BTN_H = 44f;

    private final Partida partida;
    private final IA ia = new IA(new Random());
    private final Triangulo[] espacos = new Triangulo[Tabuleiro.ESPACOS];

    private Carta selecionada;
    private int rotacao;
    private float espera;
    private boolean registrou;

    // Animação de captura. O modelo já aplica todas as capturas de uma vez; a tela usa uma FILA
    // para mostrar as cartas virando uma de cada vez, na ordem em que foram capturadas.
    private final Fila<Integer> capturasPendentes = new Fila<>();
    private final boolean[] aindaNaoVirou = new boolean[Tabuleiro.ESPACOS];
    private Dono donoDaCaptura;       // quem capturou (as cartas ainda não viradas mostram a cor do oposto)
    private int ultimaVirada = -1;    // espaço que acabou de virar (ganha destaque)
    private float relogioCaptura;

    public TelaPartida(TrinityGame jogo, ListaEncadeada<Carta> escolhidas) {
        super(jogo);
        partida = new Partida(escolhidas, sortearAdversario(), new Random());
        for (int e = 0; e < Tabuleiro.ESPACOS; e++) {
            espacos[e] = Triangulo.doEspaco(e, TAB_X, TAB_Y, LADO_CARTA);
        }
    }

    /** Mão do adversário: cartas aleatórias e distintas do catálogo. */
    private ListaEncadeada<Carta> sortearAdversario() {
        Random sorteio = new Random();
        ListaEncadeada<Carta> pool = jogo.catalogo.todas();
        ListaEncadeada<Carta> mao = new ListaEncadeada<>();
        for (int i = 0; i < Partida.CARTAS_POR_MAO; i++) {
            mao.adicionarFim(pool.removerEm(sorteio.nextInt(pool.tamanho())));
        }
        return mao;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                girar(amountY > 0 ? 1 : 2);
                return true;
            }
        });
    }

    private void girar(int passos) {
        rotacao = (rotacao + passos) % 3;
    }

    /** Posição da carta na mão; a selecionada "salta" em direção ao tabuleiro. */
    private Triangulo triMao(Dono dono, int indice, Carta carta) {
        float x = dono == Dono.JOGADOR ? MAO_X_JOGADOR : MAO_X_ADVERSARIO;
        if (carta == selecionada) x += SALTO_SELECIONADA;
        return Triangulo.cima(x, MAO_Y - indice * MAO_PASSO, LADO_CARTA);
    }

    @Override
    public void render(float delta) {
        atualizar(delta);
        desenhar();
    }

    // ------------------------------------------------------------------ lógica

    private void atualizar(float delta) {
        atualizarMouse();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            jogo.setScreen(new TelaSelecao(jogo));
            return;
        }
        if (!capturasPendentes.estaVazia() || ultimaVirada >= 0) {
            animarCapturas(delta);
            return;
        }
        if (partida.terminou()) {
            if (!registrou) {
                jogo.placar.registrar(partida.vencedor());
                registrou = true;
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                    || Gdx.input.justTouched()) {
                jogo.setScreen(new TelaSelecao(jogo));
            }
            return;
        }
        if (partida.turno() == Dono.ADVERSARIO) {
            espera += delta;
            if (espera >= ESPERA_IA) {
                IA.Escolha escolha = ia.escolher(partida);
                iniciarAnimacao(partida.jogar(escolha.carta, escolha.espaco, escolha.rotacao));
                espera = 0;
            }
            return;
        }
        vezDoJogador();
    }

    private void vezDoJogador() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.E) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)
                || Gdx.input.isKeyJustPressed(Input.Keys.R) || Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
            girar(1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            girar(2);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.U)) {
            desfazer();
            return;
        }
        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return;

        if (podeDesfazer() && dentro(mouse.x, mouse.y, BTN_X, BTN_Y, BTN_W, BTN_H)) {
            desfazer();
            return;
        }
        // a última carta da mão está por cima das outras, então é testada primeiro
        ListaEncadeada<Carta> mao = partida.mao(Dono.JOGADOR);
        for (int i = mao.tamanho() - 1; i >= 0; i--) {
            Carta carta = mao.obter(i);
            if (triMao(Dono.JOGADOR, i, carta).contem(mouse.x, mouse.y)) {
                selecionada = carta == selecionada ? null : carta;
                rotacao = 0;
                return;
            }
        }
        int alvo = espacoVazioSob(mouse.x, mouse.y);
        if (selecionada != null && alvo >= 0) {
            iniciarAnimacao(partida.jogar(selecionada, alvo, rotacao));
            selecionada = null;
            rotacao = 0;
            espera = 0;
        }
    }

    /** Coloca os espaços capturados na fila: eles continuam com a cor antiga até a vez de cada um. */
    private void iniciarAnimacao(Jogada jogada) {
        donoDaCaptura = jogada.dono;
        for (int espaco : jogada.capturados) {
            capturasPendentes.enfileirar(espaco);   // O(1): entra no fim da fila
            aindaNaoVirou[espaco] = true;
        }
        relogioCaptura = 0;
    }

    /** A cada intervalo, tira a próxima carta da frente da fila e a vira. Bloqueia o jogo enquanto roda. */
    private void animarCapturas(float delta) {
        relogioCaptura += delta;
        if (relogioCaptura < INTERVALO_CAPTURA) return;
        relogioCaptura = 0;
        if (capturasPendentes.estaVazia()) {
            ultimaVirada = -1;                       // fim: tira o destaque da última carta
            return;
        }
        ultimaVirada = capturasPendentes.desenfileirar(); // O(1): sai da frente da fila
        aindaNaoVirou[ultimaVirada] = false;
    }

    private boolean podeDesfazer() {
        return partida.turno() == Dono.JOGADOR && partida.podeDesfazer() && !partida.terminou();
    }

    private void desfazer() {
        if (!podeDesfazer()) return;
        partida.desfazerRodada();
        selecionada = null;
        rotacao = 0;
    }

    private int espacoVazioSob(float x, float y) {
        for (int e = 0; e < Tabuleiro.ESPACOS; e++) {
            if (partida.tabuleiro().estaVazio(e) && espacos[e].contem(x, y)) return e;
        }
        return -1;
    }

    // ----------------------------------------------------------------- desenho

    private void desenhar() {
        prepararQuadro();
        desenharFundo(Cores.FUNDO);
        Tabuleiro tab = partida.tabuleiro();

        int hover = partida.turno() == Dono.JOGADOR && selecionada != null && !partida.terminou()
                ? espacoVazioSob(mouse.x, mouse.y) : -1;
        ListaEncadeada<Integer> alvos = hover >= 0
                ? tab.simular(hover, selecionada, rotacao, Dono.JOGADOR) : new ListaEncadeada<>();

        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(podeDesfazer() ? Cores.BOTAO : Cores.BOTAO_OFF);
        jogo.formas.rect(BTN_X, BTN_Y, BTN_W, BTN_H);
        jogo.formas.end();

        for (int e = 0; e < Tabuleiro.ESPACOS; e++) {
            Tabuleiro.Casa casa = tab.casa(e);
            if (casa == null) {
                desenharEspacoVazio(espacos[e]);
            } else {
                Dono donoVisivel = aindaNaoVirou[e] ? donoDaCaptura.oposto() : casa.dono();
                desenharCarta(espacos[e], Cores.doDono(donoVisivel), Cores.BORDA, casa.carta, casa.rotacao, 1f, 1.6f);
            }
        }
        if (hover >= 0) {
            desenharCarta(espacos[hover], Cores.FANTASMA, Cores.BORDA, selecionada, rotacao, 0.6f, 1.6f);
        }
        if (ultimaVirada >= 0) destacar(espacos[ultimaVirada], Cores.DESTAQUE);
        for (int alvo : alvos) destacar(espacos[alvo], Cores.DESTAQUE);

        for (Dono dono : Dono.values()) desenharMao(dono);

        jogo.lote.begin();
        texto("VOCÊ", 140, 700, 1.3f, Cores.JOGADOR, true);
        texto("ADVERSÁRIO", 1140, 700, 1.3f, Cores.ADVERSARIO, true);
        texto(cabecalho(), 640, 695, 1.5f, Cores.BORDA, true);
        texto("Você " + tab.contar(Dono.JOGADOR) + "  x  " + tab.contar(Dono.ADVERSARIO) + " Adversário",
                640, 660, 1.3f, Cores.BORDA, true);
        texto("Desfazer (U)", BTN_X + BTN_W / 2, BTN_Y + BTN_H / 2, 1.2f, Color.WHITE, true);
        texto("Girar: botão direito / roda / Q e E      Menu: Esc", 640, 15, 1f, Cores.BORDA, true);
        jogo.lote.end();
    }

    /** Desenha a mão de cima para baixo; a carta selecionada vai por último, por cima das outras. */
    private void desenharMao(Dono dono) {
        ListaEncadeada<Carta> mao = partida.mao(dono);
        for (int i = 0; i < mao.tamanho(); i++) {
            Carta carta = mao.obter(i);
            if (carta != selecionada) desenharCartaDaMao(dono, i, carta);
        }
        for (int i = 0; i < mao.tamanho(); i++) {
            Carta carta = mao.obter(i);
            if (carta == selecionada) desenharCartaDaMao(dono, i, carta);
        }
    }

    private void desenharCartaDaMao(Dono dono, int indice, Carta carta) {
        boolean escolhida = carta == selecionada;
        desenharCarta(triMao(dono, indice, carta), Cores.doDono(dono), escolhida ? Cores.DESTAQUE : Cores.BORDA,
                carta, escolhida ? rotacao : 0, 1f, 1.6f);
    }

    private String cabecalho() {
        if (partida.terminou()) {
            Dono vencedor = partida.vencedor();
            String resultado = vencedor == null ? "EMPATE" : vencedor == Dono.JOGADOR ? "VITÓRIA!" : "DERROTA";
            return resultado + "  (Enter para voltar)";
        }
        if (partida.turno() == Dono.ADVERSARIO) return "Adversário pensando...";
        return selecionada == null ? "Sua vez: escolha uma carta"
                : selecionada.getNome() + ": clique num espaço do tabuleiro";
    }
}
