package com.trinity.tela;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.trinity.TrinityGame;
import com.trinity.dados.Audio;

/**
 * Tela inicial: fundo com o título e os botões JOGAR e Sair do Jogo.
 *
 * <p>O fundo (640x360) e os botões são pixel art. Todos usam a MESMA ampliação inteira (1x, 2x, 3x... pixels da
 * tela por pixel da arte) para ficarem nítidos e proporcionais entre si em qualquer tamanho de janela, inclusive
 * maximizada. O que sobra nas bordas é pintado com a cor do fundo (que é a mesma cor da imagem).
 */
public class TelaMenu extends TelaBase {

    private static final float FUNDO_ARTE_L = 640f, FUNDO_ARTE_A = 360f;
    /** Distância, em pixels da arte, do topo do fundo até o topo do botão JOGAR. */
    private static final float JOGAR_ARTE_DISTANCIA_DO_TOPO = 190f;
    /** Espaço, em unidades do mundo, entre o JOGAR e o Sair do Jogo. */
    private static final float ESPACO_ENTRE_BOTOES = 24f;

    private final Texture fundo;

    // posições em unidades do mundo, recalculadas a cada quadro (a janela pode mudar de tamanho)
    private float fundoX, fundoY, fundoL, fundoA;
    private float jogarX, jogarY, sairX, sairY;

    public TelaMenu(TrinityGame jogo) {
        super(jogo);
        fundo = jogo.imagem("interface/fundo_menu.png");
        corDeFundo = Cores.PERGAMINHO;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);
        jogo.audio.tocar(Audio.Faixa.MENU);
    }

    @Override
    public void render(float delta) {
        calcularPosicoes();
        atualizar();
        desenhar();
    }

    /** Descobre onde ficam o fundo e os botões, com ampliação inteira e alinhados aos pixels da tela. */
    private void calcularPosicoes() {
        float pixelsPorUnidade = viewport.getScreenWidth() / LARGURA;
        int ampliacao = Math.max(1, Math.round(AMPLIACAO_DA_ARTE * pixelsPorUnidade)); // a mesma para tudo
        float unidadesPorPixelDaArte = ampliacao / pixelsPorUnidade;

        fundoL = FUNDO_ARTE_L * unidadesPorPixelDaArte;
        fundoA = FUNDO_ARTE_A * unidadesPorPixelDaArte;
        fundoX = Math.round((LARGURA - fundoL) / 2 * pixelsPorUnidade) / pixelsPorUnidade;
        fundoY = Math.round((ALTURA - fundoA) / 2 * pixelsPorUnidade) / pixelsPorUnidade;

        jogarX = (LARGURA - BOTAO_L) / 2;
        jogarY = fundoY + (FUNDO_ARTE_A - JOGAR_ARTE_DISTANCIA_DO_TOPO) * unidadesPorPixelDaArte - BOTAO_A;
        sairX = jogarX;
        sairY = jogarY - BOTAO_A - ESPACO_ENTRE_BOTOES;
    }

    private void atualizar() {
        atualizarMouse();
        if (tratarBotoesDeCanto(this)) return; // tela cheia / configurações
        if (cliqueNoBotaoFechar()) { // a seta de sair ocupa o lugar do X
            Gdx.app.exit();
            return;
        }
        boolean atalho = Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
        boolean clicou = Gdx.input.justTouched();
        if (atalho || (clicou && dentro(mouse.x, mouse.y, jogarX, jogarY, BOTAO_L, BOTAO_A))) {
            somClique();
            jogo.setScreen(new TelaSelecao(jogo));
        } else if (clicou && dentro(mouse.x, mouse.y, sairX, sairY, BOTAO_L, BOTAO_A)) {
            somClique();
            Gdx.app.exit();
        }
    }

    private void desenhar() {
        prepararQuadro();
        jogo.lote.begin();
        jogo.lote.draw(fundo, fundoX, fundoY, fundoL, fundoA);
        jogo.lote.end();
        desenharBotao("JOGAR", jogarX, jogarY, true);
        desenharBotao("Sair do Jogo", sairX, sairY, true);
        desenharBotoesDeCanto();
        desenharBotaoSair();
        desenharDica();
    }
}
