package com.trinity.tela;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.trinity.TrinityGame;
import com.trinity.dados.Audio;
import com.trinity.estruturas.Fila;
import com.trinity.estruturas.ListaEncadeada;
import com.trinity.modelo.Carta;
import com.trinity.modelo.Dono;
import com.trinity.modelo.IA;
import com.trinity.modelo.Jogada;
import com.trinity.modelo.Partida;
import com.trinity.modelo.Tabuleiro;

import java.util.HashMap;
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
    /** Quanto a carta da mão avança em direção ao tabuleiro: escolhida, ou só com o mouse em cima. */
    private static final float SALTO_SELECIONADA = 36f, SALTO_HOVER = 18f;
    private static final float ESPERA_IA = 0.9f;
    /** Duração, em segundos, do voo da carta da mão até o espaço. */
    private static final float DURACAO_VOO = 0.35f;
    /** Duração da virada de UMA carta capturada (fecha, troca de cor e abre). */
    private static final float DURACAO_VIRADA = 0.4f;
    /** Botões do menu de pausa (centralizados). */
    private static final float PAUSA_X = (LARGURA - BOTAO_L) / 2;
    private static final float FIM_Y = 40f; // botões do fim da partida
    private static final float REVANCHE_X = LARGURA / 2 - BOTAO_L - 10f, RECONSTRUIR_X = LARGURA / 2 + 10f;
    private static final float PAUSA_VOLTAR_Y = 400f, PAUSA_CONFIG_Y = 330f, PAUSA_MENU_Y = 260f, PAUSA_SAIR_Y = 190f;
    /** Lista vazia compartilhada: "nenhum espaço será capturado" (nunca é alterada). */
    private static final ListaEncadeada<Integer> SEM_ALVOS = new ListaEncadeada<>();

    /** Duração do "-1" (sobe e some) e quanto ele sobe, em unidades do mundo. */
    private static final float DURACAO_PERDA = 0.8f;
    private static final float SUBIDA_PERDA = 50f;
    private static final String TEXTO_PERDA = "-" + Carta.PERDA_POR_TURNO;
    /** Rapidez com que a carta escolhida sobe/desce na mão (maior = mais rápido). */
    private static final float VELOCIDADE_SALTO = 14f;

    private final Partida partida;
    private final IA ia = new IA(new Random());
    private final Triangulo[] espacos = new Triangulo[Tabuleiro.ESPACOS];

    private Carta selecionada;
    private int rotacao;
    private float espera;
    private boolean registrou;
    /** O som de girar já tocou neste quadro? (a roda do mouse pode disparar vários giros de uma vez) */
    private boolean somGirarTocado;
    private final ListaEncadeada<Carta> deck; // as 5 cartas escolhidas, para revanche e reconstruir o deck
    private boolean pausada;
    private final Color corPerda = new Color(Cores.PERDA);

    // ---- Animações. O modelo resolve a jogada inteira de uma vez; a tela "conta a história" aos poucos.
    // 1) VOO: a carta jogada voa da mão até o espaço.
    private Carta vooCarta;
    private Dono vooDono;
    private int vooRotacao;
    private int vooEspaco = -1;       // -1 = sem voo em andamento
    private Triangulo vooOrigem;
    private float vooTempo;

    // 2) VIRADA: as cartas capturadas entram numa fila e viram uma de cada vez, na ordem da captura.
    private final Fila<Integer> capturasPendentes = new Fila<>();
    private final boolean[] aindaNaoVirou = new boolean[Tabuleiro.ESPACOS];
    private Dono donoDaCaptura;       // quem capturou (as cartas ainda não viradas mostram a cor do oposto)
    private int viradaEspaco = -1;    // espaço que está virando agora (-1 = nenhum)
    private float viradaTempo;

    // 3) PERDA: o "-1" que sobe e some sobre a carta que perdeu pontos (veneno). Aparece quando as
    //    animações acima terminam e não trava o jogo.
    private final ListaEncadeada<Integer> perdasPendentes = new ListaEncadeada<>();
    private final ListaEncadeada<Perda> perdas = new ListaEncadeada<>();

    /** Um "-1" em andamento sobre um espaço do tabuleiro. */
    private static final class Perda {
        final int espaco;
        float tempo;

        Perda(int espaco) {
            this.espaco = espaco;
        }
    }

    // 4) SALTO suave das cartas da mão: cada carta tem o seu próprio avanço (sobe com o mouse em cima ou
    //    quando escolhida, e volta ao largar). Um valor por carta evita que as seguintes percam a animação.
    private final HashMap<Carta, Float> saltos = new HashMap<>();
    private Carta cartaSobMouse;

    public TelaPartida(TrinityGame jogo, ListaEncadeada<Carta> escolhidas) {
        super(jogo);
        deck = new ListaEncadeada<>();
        for (Carta carta : escolhidas) deck.adicionarFim(carta);
        partida = new Partida(deck, sortearAdversario(), new Random());
        for (int e = 0; e < Tabuleiro.ESPACOS; e++) {
            espacos[e] = Triangulo.doEspaco(e, TAB_X, TAB_Y, LADO_CARTA);
        }
    }

    /** Mão do adversário: cartas aleatórias e distintas do catálogo. */
    private ListaEncadeada<Carta> sortearAdversario() {
        return jogo.catalogo.sortear(Partida.CARTAS_POR_MAO, new Random());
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
        // Ao voltar das Configurações com o menu de pausa aberto, a batalha volta tocando e já é pausada de novo.
        jogo.audio.tocar(Audio.Faixa.BATALHA);
        if (pausada) jogo.audio.pausar();
    }

    private void girar(int passos) {
        rotacao = (rotacao + passos) % 3;
        if (!somGirarTocado) {
            jogo.audio.somGirar();
            somGirarTocado = true;
        }
    }

    /** Posição da carta na mão, já com o avanço (salto) atual dela em direção ao tabuleiro. */
    private Triangulo triMao(Dono dono, int indice, Carta carta) {
        return Triangulo.cima(xDaMao(dono) + saltos.getOrDefault(carta, 0f), MAO_Y - indice * MAO_PASSO, LADO_CARTA);
    }

    private static float xDaMao(Dono dono) {
        return dono == Dono.JOGADOR ? MAO_X_JOGADOR : MAO_X_ADVERSARIO;
    }

    /**
     * Carta do jogador sob o ponto (a de cima, se houver sobreposição), ou null. Vale tanto a posição
     * parada quanto a levantada, para a carta não "fugir" do mouse ao subir.
     */
    private Carta cartaDoJogadorSob(float x, float y) {
        ListaEncadeada<Carta> mao = partida.mao(Dono.JOGADOR);
        for (int i = mao.tamanho() - 1; i >= 0; i--) { // a última da mão está por cima
            Carta carta = mao.obter(i);
            Triangulo parada = Triangulo.cima(xDaMao(Dono.JOGADOR), MAO_Y - i * MAO_PASSO, LADO_CARTA);
            if (parada.contem(x, y) || triMao(Dono.JOGADOR, i, carta).contem(x, y)) return carta;
        }
        return null;
    }

    @Override
    public void render(float delta) {
        somGirarTocado = false;
        atualizar(delta);
        desenhar();
    }

    // ------------------------------------------------------------------ lógica

    private void atualizar(float delta) {
        atualizarMouse();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            pausada = !pausada;
            musicaDaPausa();
        }
        if (pausada) {
            atualizarPausa();
            return; // pausado: nada do jogo anda (nem a IA, nem as animações)
        }
        atualizarSalto(delta);
        atualizarPerdas(delta);
        if (animar(delta)) return; // enquanto algo anima, o jogo fica parado
        if (partida.terminou()) {
            if (!registrou) {
                jogo.placar.registrar(partida.vencedor());
                registrou = true;
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                revanche();
            } else if (Gdx.input.justTouched()) {
                if (dentro(mouse.x, mouse.y, REVANCHE_X, FIM_Y, BOTAO_L, BOTAO_A)) {
                    somClique();
                    revanche();
                } else if (dentro(mouse.x, mouse.y, RECONSTRUIR_X, FIM_Y, BOTAO_L, BOTAO_A)) {
                    somClique();
                    reconstruirDeck();
                }
            }
            return;
        }
        if (partida.turno() == Dono.ADVERSARIO) {
            espera += delta;
            if (espera >= ESPERA_IA) {
                IA.Escolha escolha = ia.escolher(partida);
                jogarComAnimacao(escolha.carta, escolha.espaco, escolha.rotacao);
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
        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return;

        Carta clicada = cartaDoJogadorSob(mouse.x, mouse.y);
        if (clicada != null) {
            somClique();
            selecionada = clicada == selecionada ? null : clicada;
            rotacao = 0;
            return;
        }
        int alvo = espacoVazioSob(mouse.x, mouse.y);
        if (selecionada != null && alvo >= 0) {
            somClique();
            jogarComAnimacao(selecionada, alvo, rotacao);
            selecionada = null;
            rotacao = 0;
            espera = 0;
        }
    }

    /** Nova partida com o mesmo deck (o adversário recebe cartas novas e a vez é sorteada de novo). */
    private void revanche() {
        jogo.setScreen(new TelaPartida(jogo, deck));
    }

    /** Volta à escolha de cartas com o deck desta partida já selecionado. */
    private void reconstruirDeck() {
        jogo.setScreen(new TelaSelecao(jogo, deck));
    }

    /** Menu de pausa: Voltar ao Jogo, Configurações (volta para cá) e Voltar ao Menu (abandona a partida) e Sair do Jogo. */
    private void atualizarPausa() {
        if (!Gdx.input.justTouched()) return;
        if (dentro(mouse.x, mouse.y, PAUSA_X, PAUSA_VOLTAR_Y, BOTAO_L, BOTAO_A)) {
            somClique();
            pausada = false;
            musicaDaPausa();
        } else if (dentro(mouse.x, mouse.y, PAUSA_X, PAUSA_CONFIG_Y, BOTAO_L, BOTAO_A)) {
            somClique();
            jogo.setScreen(new TelaConfiguracoes(jogo, this));
        } else if (dentro(mouse.x, mouse.y, PAUSA_X, PAUSA_MENU_Y, BOTAO_L, BOTAO_A)) {
            somClique();
            jogo.setScreen(new TelaMenu(jogo));
        } else if (dentro(mouse.x, mouse.y, PAUSA_X, PAUSA_SAIR_Y, BOTAO_L, BOTAO_A)) {
            somClique();
            Gdx.app.exit();
        }
    }

    /** Com o menu de pausa aberto a música de batalha para; ao voltar ao jogo, continua de onde estava. */
    private void musicaDaPausa() {
        if (pausada) jogo.audio.pausar();
        else jogo.audio.retomar();
    }

    /** Joga no modelo e prepara as animações: o voo da carta e a fila de capturas a virar. */
    private void jogarComAnimacao(Carta carta, int espaco, int rot) {
        Dono dono = partida.turno();
        vooOrigem = triMao(dono, indiceNaMao(dono, carta), carta); // posição na mão ANTES de sair dela
        Jogada jogada = partida.jogar(carta, espaco, rot);
        if (jogo.config.isModoDesempenho()) return; // modo de desempenho: sem animações, a jogada já aparece pronta

        vooCarta = carta;
        vooDono = dono;
        vooRotacao = rot;
        vooEspaco = espaco;
        vooTempo = 0;

        for (int perdido : jogada.enfraquecidos) perdasPendentes.adicionarFim(perdido);

        donoDaCaptura = dono;
        for (int capturado : jogada.capturados) {
            capturasPendentes.enfileirar(capturado);   // O(1): entra no fim da fila
            aindaNaoVirou[capturado] = true;           // continua com a cor antiga até a vez dele
        }
    }

    private int indiceNaMao(Dono dono, Carta carta) {
        ListaEncadeada<Carta> mao = partida.mao(dono);
        for (int i = 0; i < mao.tamanho(); i++) {
            if (mao.obter(i) == carta) return i;
        }
        throw new IllegalArgumentException("carta não está na mão");
    }

    /**
     * Avança as animações em ordem: primeiro o voo, depois as viradas (uma carta por vez, tirada da
     * frente da fila). Devolve true enquanto alguma estiver rodando.
     */
    private boolean animar(float delta) {
        if (vooEspaco >= 0) {
            vooTempo += delta;
            if (vooTempo >= DURACAO_VOO) vooEspaco = -1;
            return true;
        }
        if (viradaEspaco >= 0) {
            viradaTempo += delta;
            if (viradaTempo >= DURACAO_VIRADA / 2) aindaNaoVirou[viradaEspaco] = false; // meio da virada: troca a cor
            if (viradaTempo >= DURACAO_VIRADA) viradaEspaco = -1;
            return true;
        }
        if (!capturasPendentes.estaVazia()) {
            viradaEspaco = capturasPendentes.desenfileirar(); // O(1): sai da frente da fila
            viradaTempo = 0;
            return true;
        }
        for (int espaco : perdasPendentes) perdas.adicionarFim(new Perda(espaco)); // agora o "-1" pode aparecer
        perdasPendentes.limpar();
        return false;
    }

    /** Avança o tempo dos "-1" e tira os que já sumiram (os mais antigos estão sempre na frente da lista). */
    private void atualizarPerdas(float delta) {
        for (Perda perda : perdas) perda.tempo += delta;
        while (!perdas.estaVazia() && perdas.primeiro().tempo >= DURACAO_PERDA) perdas.removerPrimeiro();
    }

    /**
     * Cada carta da mão do jogador caminha suavemente até o seu avanço-alvo: o maior se estiver escolhida,
     * o menor se o mouse estiver em cima (só na vez do jogador), zero nos outros casos.
     */
    private void atualizarSalto(float delta) {
        boolean vezDoJogador = partida.turno() == Dono.JOGADOR && !partida.terminou();
        cartaSobMouse = vezDoJogador ? cartaDoJogadorSob(mouse.x, mouse.y) : null;
        for (Carta carta : partida.mao(Dono.JOGADOR)) {
            float alvo = carta == selecionada ? SALTO_SELECIONADA : carta == cartaSobMouse ? SALTO_HOVER : 0f;
            float atual = saltos.getOrDefault(carta, 0f);
            if (jogo.config.isModoDesempenho()) {
                atual = alvo; // sem animação: sobe e desce de uma vez
            } else {
                atual += (alvo - atual) * Math.min(1f, delta * VELOCIDADE_SALTO);
            }
            saltos.put(carta, atual);
        }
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
                ? tab.simular(hover, selecionada, rotacao, Dono.JOGADOR) : SEM_ALVOS;

        for (int e = 0; e < Tabuleiro.ESPACOS; e++) {
            Tabuleiro.Casa casa = tab.casa(e);
            if (casa == null || e == vooEspaco) {
                desenharEspacoVazio(espacos[e]);   // durante o voo, o espaço ainda aparece vazio
            } else if (e == viradaEspaco) {
                desenharCartaVirando(e, casa);
            } else {
                Dono donoVisivel = aindaNaoVirou[e] ? donoDaCaptura.oposto() : casa.dono();
                Color borda = casa.carta.estaEnvenenada() ? Cores.VENENO : Cores.BORDA; // borda verde = envenenada
                desenharCarta(espacos[e], Cores.doDono(donoVisivel), borda, casa.carta, casa.rotacao, 1f, 1.6f);
            }
        }
        if (hover >= 0) {
            desenharCarta(espacos[hover], Cores.FANTASMA, Cores.BORDA, selecionada, rotacao, 0.6f, 1.6f);
        }
        for (int alvo : alvos) destacar(espacos[alvo], Cores.DESTAQUE);

        for (Dono dono : Dono.values()) desenharMao(dono);
        if (vooEspaco >= 0) desenharCartaVoando(); // por cima das mãos
        if (partida.terminou() && vooEspaco < 0 && viradaEspaco < 0 && capturasPendentes.estaVazia()) {
            desenharBotao("Revanche", REVANCHE_X, FIM_Y, true);
            desenharBotao("Reconstruir Deck", RECONSTRUIR_X, FIM_Y, true);
        }

        jogo.lote.begin();
        for (Perda perda : perdas) desenharPerda(perda);
        texto("VOCÊ", 140, 700, 1.3f, Cores.JOGADOR, true);
        texto("ADVERSÁRIO", 1140, 700, 1.3f, Cores.adversario(), true);
        texto(cabecalho(), 640, 695, 1.5f, Cores.BORDA, true);
        texto("Você " + tab.contar(Dono.JOGADOR) + "  x  " + tab.contar(Dono.ADVERSARIO) + " Adversário",
                640, 660, 1.3f, Cores.BORDA, true);
        texto("Girar: botão direito / roda / Q e E      Pausa: Esc", 640, 15, 1f, Cores.BORDA, true);
        jogo.lote.end();
        if (pausada) desenharPausa();
        else desenharDica();
    }

    /** Véu escuro sobre a partida, com o título e os três botões da pausa. */
    private void desenharPausa() {
        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(Cores.VEU);
        jogo.formas.rect(0, 0, LARGURA, ALTURA);
        jogo.formas.end();

        jogo.lote.begin();
        texto("PAUSADO", LARGURA / 2, 520, 2.4f, Color.WHITE, true);
        jogo.lote.end();

        desenharBotao("Voltar ao Jogo", PAUSA_X, PAUSA_VOLTAR_Y, true);
        desenharBotao("Configurações", PAUSA_X, PAUSA_CONFIG_Y, true);
        desenharBotao("Voltar ao Menu", PAUSA_X, PAUSA_MENU_Y, true);
        desenharBotao("Sair do Jogo", PAUSA_X, PAUSA_SAIR_Y, true);
    }

    /** O "-1" nasce no alto da carta, sobe e vai ficando transparente até sumir. Dentro do lote. */
    private void desenharPerda(Perda perda) {
        float progresso = Math.min(1f, perda.tempo / DURACAO_PERDA);
        Triangulo carta = espacos[perda.espaco];
        float topo = Math.max(carta.v[1], Math.max(carta.v[3], carta.v[5]));
        corPerda.set(Cores.perda());
        corPerda.a = 1f - progresso;
        textoComContorno(TEXTO_PERDA, carta.centroX(), topo + 14f + SUBIDA_PERDA * suavizarSaida(progresso), 2f, corPerda);
    }

    /** A carta vai se fechando (largura 1 -> 0), troca de cor no meio e abre de novo (0 -> 1). */
    private void desenharCartaVirando(int espaco, Tabuleiro.Casa casa) {
        float progresso = viradaTempo / DURACAO_VIRADA;
        boolean segundaMetade = progresso >= 0.5f;
        float largura = segundaMetade ? 2 * progresso - 1 : 1 - 2 * progresso;
        Dono dono = segundaMetade ? casa.dono() : donoDaCaptura.oposto();
        Triangulo triangulo = espacos[espaco].achatado(Math.max(largura, 0.05f));
        desenharCarta(triangulo, Cores.doDono(dono), Cores.DESTAQUE, casa.carta, casa.rotacao, 1f, 1.6f);
    }

    /** A carta sai da posição que tinha na mão e desliza até o espaço, freando ao chegar. */
    private void desenharCartaVoando() {
        float restante = 1f - suavizarSaida(Math.min(1f, vooTempo / DURACAO_VOO));
        Triangulo destino = espacos[vooEspaco];
        Triangulo triangulo = destino.deslocado((vooOrigem.centroX() - destino.centroX()) * restante,
                (vooOrigem.centroY() - destino.centroY()) * restante);
        desenharCarta(triangulo, Cores.doDono(vooDono), Cores.BORDA, vooCarta, vooRotacao, 1f, 1.6f);
    }

    /**
     * Desenha a mão de cima para baixo em três camadas: as comuns, depois a que está sob o mouse e por último a
     * selecionada, para a que sobe ficar sempre por cima das outras.
     */
    private void desenharMao(Dono dono) {
        ListaEncadeada<Carta> mao = partida.mao(dono);
        for (int i = 0; i < mao.tamanho(); i++) {
            Carta carta = mao.obter(i);
            if (carta != selecionada && carta != cartaSobMouse) desenharCartaDaMao(dono, i, carta);
        }
        for (int i = 0; i < mao.tamanho(); i++) {
            Carta carta = mao.obter(i);
            if (carta == cartaSobMouse && carta != selecionada) desenharCartaDaMao(dono, i, carta);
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
            return resultado + "  (Enter: revanche)";
        }
        if (partida.turno() == Dono.ADVERSARIO) return "Adversário pensando...";
        return selecionada == null ? "Sua vez: escolha uma carta"
                : selecionada.getNome() + ": clique num espaço do tabuleiro";
    }
}
