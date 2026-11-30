package com.trinity.tela;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.trinity.TrinityGame;
import com.trinity.dados.Audio;
import com.trinity.dados.Configuracoes;
import com.trinity.dados.ModoDeTela;

/**
 * Tela de configurações: volume do som e da música (medidores que se arrastam com o mouse) e dois
 * interruptores: Modo Daltônico (cartas azul/laranja) e Modo rápido (sem animações).
 * As opções são aplicadas na hora e salvas em arquivo ({@link Configuracoes}). Ao sair, volta para a tela
 * de onde veio (menu, seleção ou partida pausada).
 */
public class TelaConfiguracoes extends TelaBase {

    private static final int SOM = 0, MUSICA = 1, FPS = 2;

    private static final float ROTULO_X = 380f;
    private static final float CONTROLE_X = 640f;
    private static final float OBS_X = 760f;

    private static final float TITULO_Y = 640f;
    private static final float SOM_Y = 565f, MUSICA_Y = 500f, FPS_Y = 435f;
    private static final float DALTONICO_Y = 365f, DESEMPENHO_Y = 295f;
    private static final float VOLTAR_Y = 60f;
    /** Opções de modo de tela (bolinhas de escolher uma): a primeira fica em TELA_Y e as outras descem RADIO_PASSO. */
    private static final float TELA_Y = 230f, RADIO_PASSO = 36f, RADIO_RAIO = 11f, RADIO_L = 360f;

    private static final float MEDIDOR_L = 300f, MEDIDOR_ESPESSURA = 12f, MEDIDOR_TOQUE = 36f, BOLA_RAIO = 14f;
    private static final float INTERRUPTOR_L = 72f, INTERRUPTOR_A = 36f;
    private static final float AMOSTRA_LADO = 44f;

    private final Screen anterior;
    private ModoDeTela modoAtual = ModoDeTela.JANELA; // lido da janela a cada quadro
    private int arrastando = -1; // medidor que está sendo arrastado (SOM, MUSICA ou FPS), ou -1

    public TelaConfiguracoes(TrinityGame jogo, Screen anterior) {
        super(jogo);
        this.anterior = anterior;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);
        jogo.audio.tocar(Audio.Faixa.CALMA);
    }

    @Override
    public void render(float delta) {
        atualizar();
        desenhar();
    }

    private Configuracoes config() {
        return jogo.config;
    }

    private void voltar() {
        config().salvar();
        jogo.setScreen(anterior);
    }

    // ------------------------------------------------------------------ lógica

    private void atualizar() {
        atualizarMouse();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            voltar();
            return;
        }
        if (Gdx.input.justTouched()) {
            tratarClique();
        }
        if (arrastando >= 0) {
            if (Gdx.input.isTouched()) {
                definirMedidor(arrastando, (mouse.x - CONTROLE_X) / MEDIDOR_L);
            } else {
                arrastando = -1;
                config().salvar(); // soltou o medidor: guarda o volume
            }
        }
    }

    private void tratarClique() {
        if (cliqueNoBotaoFechar()) {
            voltar();
        } else if (dentro(mouse.x, mouse.y, CONTROLE_X - BOLA_RAIO, SOM_Y - MEDIDOR_TOQUE / 2, MEDIDOR_L + 2 * BOLA_RAIO, MEDIDOR_TOQUE)) {
            arrastando = SOM;
        } else if (dentro(mouse.x, mouse.y, CONTROLE_X - BOLA_RAIO, MUSICA_Y - MEDIDOR_TOQUE / 2, MEDIDOR_L + 2 * BOLA_RAIO, MEDIDOR_TOQUE)) {
            arrastando = MUSICA;
        } else if (dentro(mouse.x, mouse.y, CONTROLE_X - BOLA_RAIO, FPS_Y - MEDIDOR_TOQUE / 2, MEDIDOR_L + 2 * BOLA_RAIO, MEDIDOR_TOQUE)) {
            arrastando = FPS;
        } else if (escolherModoDeTela()) {
            // modo de tela trocado (já aplicado e salvo)
        } else if (sobreLinha(DALTONICO_Y)) {
            somClique();
            config().setModoDaltonico(!config().isModoDaltonico());
            mudouOpcao();
        } else if (sobreLinha(DESEMPENHO_Y)) {
            somClique();
            config().setModoDesempenho(!config().isModoDesempenho());
            // ligar o modo de desempenho coloca o limite em 60 FPS; depois o jogador ainda pode mudar o medidor
            if (config().isModoDesempenho()) config().setLimiteFps(Configuracoes.FPS_PADRAO);
            mudouOpcao();
        } else if (dentro(mouse.x, mouse.y, botaoX(), VOLTAR_Y, BOTAO_L, BOTAO_A)) {
            somClique();
            voltar();
        }
    }

    private static float yDoModo(int indice) {
        return TELA_Y - indice * RADIO_PASSO;
    }

    /** Se o clique foi numa das bolinhas de modo de tela, aplica o modo e devolve true. */
    private boolean escolherModoDeTela() {
        ModoDeTela[] modos = ModoDeTela.values();
        for (int i = 0; i < modos.length; i++) {
            if (dentro(mouse.x, mouse.y, CONTROLE_X - RADIO_RAIO, yDoModo(i) - RADIO_PASSO / 2, RADIO_L, RADIO_PASSO)) {
                jogo.mudarModoDeTela(modos[i]);
                somClique();
                return true;
            }
        }
        return false;
    }

    /** O mouse está na linha de um interruptor (rótulo ou chave)? Clicar em qualquer ponto dela liga/desliga. */
    private boolean sobreLinha(float y) {
        return dentro(mouse.x, mouse.y, ROTULO_X - 10, y - INTERRUPTOR_A / 2 - 6, CONTROLE_X + INTERRUPTOR_L - ROTULO_X + 20, INTERRUPTOR_A + 12);
    }

    private void mudouOpcao() {
        jogo.aplicarConfiguracoes();
        config().salvar();
    }

    /** Aplica a posição (0 a 1) do medidor indicado: volume contínuo, ou uma das opções de FPS. */
    private void definirMedidor(int medidor, float posicao) {
        if (medidor == SOM) {
            config().setVolumeSom(posicao);
            jogo.audio.aplicarVolumes();
        } else if (medidor == MUSICA) {
            config().setVolumeMusica(posicao);
            jogo.audio.aplicarVolumes();
        } else {
            int opcoes = Configuracoes.OPCOES_FPS.length;
            int indice = Math.max(0, Math.min(opcoes - 1, Math.round(posicao * (opcoes - 1))));
            int novoLimite = Configuracoes.OPCOES_FPS[indice];
            if (novoLimite != config().getLimiteFps()) {
                config().setLimiteFps(novoLimite);
                jogo.aplicarConfiguracoes();
            }
        }
    }

    /** Posição (0 a 1) do limite de FPS atual entre as opções. */
    private float posicaoDoFps() {
        for (int i = 0; i < Configuracoes.OPCOES_FPS.length; i++) {
            if (Configuracoes.OPCOES_FPS[i] == config().getLimiteFps()) {
                return i / (float) (Configuracoes.OPCOES_FPS.length - 1);
            }
        }
        return 0f;
    }

    private String textoDoFps() {
        int limite = config().getLimiteFps();
        return limite == Configuracoes.FPS_ILIMITADO ? "Ilimitado" : limite + " FPS";
    }

    private static float botaoX() {
        return (LARGURA - BOTAO_L) / 2;
    }

    // ------------------------------------------------------------------ desenho

    private void desenhar() {
        prepararQuadro();
        desenharFundo(Cores.FUNDO);

        modoAtual = jogo.modoDeTelaAtual();
        desenharMedidor(SOM_Y, config().getVolumeSom());
        desenharMedidor(MUSICA_Y, config().getVolumeMusica());
        desenharMedidor(FPS_Y, posicaoDoFps());
        desenharMarcasDoFps();
        desenharInterruptor(DALTONICO_Y, config().isModoDaltonico());
        desenharInterruptor(DESEMPENHO_Y, config().isModoDesempenho());
        desenharAmostrasDeCor();
        desenharBolinhasDeTela();

        jogo.lote.begin();
        texto("Configurações", LARGURA / 2, TITULO_Y, 2.2f, Cores.BORDA, true);
        texto("Som", ROTULO_X, SOM_Y, 1.4f, Cores.BORDA, false);
        texto(porcentagem(config().getVolumeSom()), CONTROLE_X + MEDIDOR_L + 40, SOM_Y, 1.2f, Cores.BORDA, false);
        texto("Música", ROTULO_X, MUSICA_Y, 1.4f, Cores.BORDA, false);
        texto(porcentagem(config().getVolumeMusica()), CONTROLE_X + MEDIDOR_L + 40, MUSICA_Y, 1.2f, Cores.BORDA, false);
        texto("Limite de FPS", ROTULO_X, FPS_Y, 1.4f, Cores.BORDA, false);
        texto(textoDoFps(), CONTROLE_X + MEDIDOR_L + 40, FPS_Y, 1.2f, Cores.BORDA, false);
        texto("Modo de Tela", ROTULO_X, TELA_Y, 1.4f, Cores.BORDA, false);
        ModoDeTela[] modos = ModoDeTela.values();
        for (int i = 0; i < modos.length; i++) {
            texto(modos[i].getRotulo(), CONTROLE_X + 2 * RADIO_RAIO + 12, yDoModo(i), 1.2f, Cores.BORDA, false);
        }
        texto("Modo Daltônico", ROTULO_X, DALTONICO_Y, 1.4f, Cores.BORDA, false);
        texto("Modo Rápido", ROTULO_X, DESEMPENHO_Y, 1.4f, Cores.BORDA, false);
        texto("Sem animações e com melhor desempenho", OBS_X, DESEMPENHO_Y, 1f, Cores.BORDA, false);
        texto("Esc: voltar", 20, 28, 1f, Cores.BORDA, false);
        jogo.lote.end();

        desenharBotao("Voltar", botaoX(), VOLTAR_Y, true);
        desenharBotaoFechar();
        desenharDica();
    }

    private static String porcentagem(float volume) {
        return Math.round(volume * 100) + "%";
    }

    /** Barra com a parte cheia e uma bola para arrastar. */
    private void desenharMedidor(float y, float volume) {
        float bolaX = CONTROLE_X + volume * MEDIDOR_L;
        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(Cores.BOTAO_OFF);
        jogo.formas.rect(CONTROLE_X, y - MEDIDOR_ESPESSURA / 2, MEDIDOR_L, MEDIDOR_ESPESSURA);
        jogo.formas.setColor(Cores.BOTAO);
        jogo.formas.rect(CONTROLE_X, y - MEDIDOR_ESPESSURA / 2, volume * MEDIDOR_L, MEDIDOR_ESPESSURA);
        jogo.formas.setColor(Cores.DESTAQUE);
        jogo.formas.circle(bolaX, y, BOLA_RAIO);
        jogo.formas.end();
        jogo.formas.begin(ShapeType.Line);
        jogo.formas.setColor(Cores.BORDA);
        jogo.formas.rect(CONTROLE_X, y - MEDIDOR_ESPESSURA / 2, MEDIDOR_L, MEDIDOR_ESPESSURA);
        jogo.formas.circle(bolaX, y, BOLA_RAIO);
        jogo.formas.end();
    }

    /** Uma bolinha por modo de tela; a do modo atual (lido da janela) fica preenchida. */
    private void desenharBolinhasDeTela() {
        ModoDeTela[] modos = ModoDeTela.values();
        float x = CONTROLE_X + RADIO_RAIO;
        jogo.formas.begin(ShapeType.Line);
        jogo.formas.setColor(Cores.BORDA);
        for (int i = 0; i < modos.length; i++) jogo.formas.circle(x, yDoModo(i), RADIO_RAIO);
        jogo.formas.end();
        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(Cores.BOTAO);
        for (int i = 0; i < modos.length; i++) {
            if (modos[i] == modoAtual) jogo.formas.circle(x, yDoModo(i), RADIO_RAIO - 4);
        }
        jogo.formas.end();
    }

    /** Riscos no medidor de FPS, um para cada opção (30, 60, 120, ilimitado). */
    private void desenharMarcasDoFps() {
        int opcoes = Configuracoes.OPCOES_FPS.length;
        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(Cores.BORDA);
        for (int i = 0; i < opcoes; i++) {
            float x = CONTROLE_X + MEDIDOR_L * i / (opcoes - 1);
            jogo.formas.rect(x - 1.5f, FPS_Y - MEDIDOR_ESPESSURA / 2 - 6, 3f, 6f);
        }
        jogo.formas.end();
    }

    /** Chave liga/desliga: verde com a bolinha à direita quando ligada, cinza com a bolinha à esquerda quando desligada. */
    private void desenharInterruptor(float y, boolean ligado) {
        float bolaX = ligado ? CONTROLE_X + INTERRUPTOR_L - INTERRUPTOR_A / 2 : CONTROLE_X + INTERRUPTOR_A / 2;
        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(ligado ? Cores.EFEITO : Cores.BOTAO_OFF);
        jogo.formas.rect(CONTROLE_X, y - INTERRUPTOR_A / 2, INTERRUPTOR_L, INTERRUPTOR_A);
        jogo.formas.setColor(Cores.FUNDO);
        jogo.formas.circle(bolaX, y, INTERRUPTOR_A / 2 - 5);
        jogo.formas.end();
        jogo.formas.begin(ShapeType.Line);
        jogo.formas.setColor(Cores.BORDA);
        jogo.formas.rect(CONTROLE_X, y - INTERRUPTOR_A / 2, INTERRUPTOR_L, INTERRUPTOR_A);
        jogo.formas.circle(bolaX, y, INTERRUPTOR_A / 2 - 5);
        jogo.formas.end();
    }

    /** Dois triângulos com as cores do jogador e do adversário na paleta atual (mudam na hora ao ligar o modo daltônico). */
    private void desenharAmostrasDeCor() {
        Triangulo jogador = Triangulo.cima(OBS_X, DALTONICO_Y - AMOSTRA_LADO / 3, AMOSTRA_LADO);
        Triangulo adversario = Triangulo.cima(OBS_X + AMOSTRA_LADO + 8, DALTONICO_Y - AMOSTRA_LADO / 3, AMOSTRA_LADO);
        jogo.formas.begin(ShapeType.Filled);
        preencher(jogador, Cores.JOGADOR);
        preencher(adversario, Cores.adversario());
        jogo.formas.end();
        destacar(jogador, Cores.BORDA);
        destacar(adversario, Cores.BORDA);
    }
}
