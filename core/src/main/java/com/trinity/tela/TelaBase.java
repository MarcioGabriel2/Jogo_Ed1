package com.trinity.tela;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.trinity.TrinityGame;
import com.trinity.modelo.Carta;

/**
 * Base das telas: viewport 1280x720, mouse em coordenadas do mundo e helpers de desenho.
 * As telas só DESENHAM e leem entrada; as regras ficam no pacote {@code modelo}.
 */
abstract class TelaBase extends ScreenAdapter {

    static final float LARGURA = 1280f;
    static final float ALTURA = 720f;

    /** A arte da carta tem 80 px de base; no jogo ela é ampliada exatamente 2x (160 px). */
    static final float LADO_CARTA = 160f;
    private static final float LADO_ARTE = 80f;
    private static final float RETRATO_ARTE = 32f;

    protected final TrinityGame jogo;
    protected final OrthographicCamera camera = new OrthographicCamera();
    protected final Viewport viewport = new FitViewport(LARGURA, ALTURA, camera);
    protected final Vector2 mouse = new Vector2();
    private final GlyphLayout medida = new GlyphLayout();

    TelaBase(TrinityGame jogo) {
        this.jogo = jogo;
    }

    @Override
    public void resize(int largura, int altura) {
        viewport.update(largura, altura, true);
    }

    protected void atualizarMouse() {
        mouse.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mouse);
    }

    /** Limpa a tela e prepara câmera e blending. */
    protected void prepararQuadro() {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        viewport.apply();
        jogo.formas.setProjectionMatrix(camera.combined);
        jogo.lote.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Gdx.gl.glLineWidth(2f);
    }

    protected void desenharFundo(Color cor) {
        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(cor);
        jogo.formas.rect(0, 0, LARGURA, ALTURA);
        jogo.formas.end();
    }

    /** Desenha o triângulo na cor dada; preenchido ou só contorno depende do begin() em uso. */
    protected void preencher(Triangulo t, Color cor) {
        jogo.formas.setColor(cor);
        jogo.formas.triangle(t.v[0], t.v[1], t.v[2], t.v[3], t.v[4], t.v[5]);
    }

    /** Só o contorno do triângulo, para bordas e destaques por cima de cartas já desenhadas. */
    protected void destacar(Triangulo t, Color cor) {
        jogo.formas.begin(ShapeType.Line);
        preencher(t, cor);
        jogo.formas.end();
    }

    protected void desenharEspacoVazio(Triangulo t) {
        jogo.formas.begin(ShapeType.Filled);
        preencher(t, Cores.VAZIO);
        jogo.formas.end();
        destacar(t, Cores.BORDA);
    }

    /**
     * Desenha uma carta completa, de baixo para cima: fundo, contorno, retrato e números.
     * Cada carta é desenhada inteira antes da próxima, para que as sobrepostas fiquem certas.
     * Não pode ser chamado dentro de begin/end do lote ou das formas.
     */
    protected void desenharCarta(Triangulo t, Color fundo, Color borda, Carta carta, int rotacao,
                                 float alfa, float escalaNumeros) {
        jogo.formas.begin(ShapeType.Filled);
        preencher(t, fundo);
        jogo.formas.end();
        destacar(t, borda);

        jogo.lote.begin();
        Texture retrato = jogo.retrato(carta);
        if (retrato != null) {
            // o retrato fica sempre em pé, centrado no centro do triângulo (serve para cima e para baixo)
            float tamanho = RETRATO_ARTE * t.largura() / LADO_ARTE;
            jogo.lote.setColor(1f, 1f, 1f, alfa);
            jogo.lote.draw(retrato, Math.round(t.centroX() - tamanho / 2), Math.round(t.centroY() - tamanho / 2),
                    tamanho, tamanho);
            jogo.lote.setColor(Color.WHITE);
        }
        numeros(t, Triangulo.valores(carta, rotacao), escalaNumeros);
        jogo.lote.end();
    }

    /** Escreve os 3 números de uma carta nos lados do triângulo (chamar dentro do lote). */
    protected void numeros(Triangulo t, int[] valores, float escala) {
        for (int lado = 0; lado < 3; lado++) {
            float[] p = t.rotulo(lado, 0.3f);
            String s = textoDoValor(valores[lado]);
            // contorno escuro para o número continuar legível por cima do desenho
            for (float[] d : new float[][]{{-1.5f, 0}, {1.5f, 0}, {0, -1.5f}, {0, 1.5f}}) {
                texto(s, p[0] + d[0], p[1] + d[1], escala, Cores.BORDA, true);
            }
            texto(s, p[0], p[1], escala, Color.WHITE, true);
        }
    }

    static String textoDoValor(int valor) {
        return valor == Carta.ESTRELA ? "A" : String.valueOf(valor);
    }

    /**
     * Escreve texto (dentro do lote). Se centralizar, (x,y) é o centro do texto.
     * A escala 1 equivale a uma fonte de 16 px; a fonte é gerada no tamanho exato.
     */
    protected void texto(String s, float x, float y, float escala, Color cor, boolean centralizar) {
        BitmapFont fonte = jogo.fonte(Math.round(16 * escala));
        fonte.setColor(cor);
        medida.setText(fonte, s);
        float px = centralizar ? x - medida.width / 2 : x;
        fonte.draw(jogo.lote, s, px, y + medida.height / 2);
    }

    protected static boolean dentro(float px, float py, float x, float y, float w, float h) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }
}
