package com.trinity.tela;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.trinity.TrinityGame;
import com.trinity.modelo.Carta;
import com.trinity.modelo.Efeito;
import com.trinity.modelo.Habilidade;

import java.util.HashMap;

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

    /** Transparência de uma carta intangível (retrato e números). */
    private static final float ALFA_INTANGIVEL = 0.5f;
    /** Cada rotação da carta gira o retrato 120 graus (sentido anti-horário, como os números). */
    private static final float GRAUS_POR_ROTACAO = 360f / Carta.LADOS;
    /** Raio dos ícones de efeito/habilidade, como fração da largura da carta. */
    private static final float RAIO_ICONE = 0.035f;
    private static final float LARGURA_DICA = 380f;
    private static final float MARGEM_DICA = 10f;
    private static final float[][] DESLOCAMENTOS_CONTORNO = {{-1.5f, 0}, {1.5f, 0}, {0, -1.5f}, {0, 1.5f}};
    /** No modo de desempenho o contorno do texto vira uma única sombra (1 desenho em vez de 4). */
    private static final float DESLOCAMENTO_SOMBRA = 1.5f;
    /** A bolinha do veneno fica "embaixo" do número: mais para o centro da carta (0 = na borda, 1 = no centro). */
    private static final float PUXAR_NUMERO = 0.3f, PUXAR_ICONE_VENENO = 0.7f;

    /** O retrato e os ícones são pixel art ampliada 2x (80 px de arte -> 160 px no mundo). */
    protected static final float AMPLIACAO_DA_ARTE = LADO_CARTA / LADO_ARTE;
    /** Botões de texto: arte de 124x24 px, ampliada 2x. */
    protected static final float BOTAO_L = 124f * AMPLIACAO_DA_ARTE, BOTAO_A = 24f * AMPLIACAO_DA_ARTE;
    private static final float BOTAO_ARTE_L = 124f, BOTAO_ARTE_A = 24f;
    private static final Color BOTAO_NORMAL = new Color(0.9f, 0.9f, 0.9f, 1f);
    private static final Color BOTAO_DESLIGADO = new Color(0.6f, 0.6f, 0.6f, 1f);
    /** Botões de ícone dos cantos (tela cheia e configurações): arte de 24x24 px, ampliada 2x. */
    protected static final float ICONE_ARTE = 24f, ICONE_BOTAO = ICONE_ARTE * AMPLIACAO_DA_ARTE;
    private static final float CANTO_X = LARGURA - 16f - ICONE_BOTAO;
    private static final float ENGRENAGEM_Y = 16f;
    /** Botão X (fechar/voltar) no canto superior esquerdo. */
    private static final float FECHAR_X = 16f, FECHAR_Y = ALTURA - 16f - ICONE_BOTAO;
    private static final float TELA_CHEIA_Y = ENGRENAGEM_Y + ICONE_BOTAO + 8f;

    /** Texto de cada valor de lado (1 a 9 e "A" para a estrela), pronto para não criar texto novo a cada quadro. */
    private static final String[] TEXTO_DO_VALOR = new String[Carta.ESTRELA + 1];
    /** Máximo de textos guardados no cache de medidas (se passar, o cache é esvaziado). */
    private static final int MAX_MEDIDAS = 400;

    static {
        for (int valor = 0; valor <= Carta.ESTRELA; valor++) {
            TEXTO_DO_VALOR[valor] = valor == Carta.ESTRELA ? "A" : String.valueOf(valor);
        }
    }

    /** tamanho da fonte -> (texto -> {largura, altura}). Medir texto é caro e os mesmos textos se repetem todo quadro. */
    private final IntMap<HashMap<String, float[]>> cacheMedidas = new IntMap<>();

    /** Texto (com cores) da dica a mostrar neste quadro, ou null; definido ao desenhar um ícone sob o mouse. */
    private String dicaPendente;
    private final Color corTemporaria = new Color();
    private final Color corContorno = new Color();
    /** Cor do fundo da tela; também pinta as faixas fora do jogo quando a janela não é 16:9. */
    protected Color corDeFundo = Cores.FUNDO;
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
        ScreenUtils.clear(corDeFundo);
        dicaPendente = null;
        viewport.apply();
        jogo.formas.setProjectionMatrix(camera.combined);
        jogo.lote.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Gdx.gl.glLineWidth(2f);
    }

    protected void desenharFundo(Color cor) {
        corDeFundo = cor;
        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(cor);
        jogo.formas.rect(0, 0, LARGURA, ALTURA);
        jogo.formas.end();
    }

    /** Curva de animação que começa rápida e freia no fim (t e o resultado vão de 0 a 1). */
    static float suavizarSaida(float t) {
        float resto = 1f - t;
        return 1f - resto * resto * resto;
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
     * Desenha uma carta completa, de baixo para cima: fundo, contorno, retrato, números e ícones.
     * Cada carta é desenhada inteira antes da próxima, para que as sobrepostas fiquem certas.
     * Carta intangível tem retrato e números translúcidos.
     * Não pode ser chamado dentro de begin/end do lote ou das formas.
     */
    protected void desenharCarta(Triangulo t, Color fundo, Color borda, Carta carta, int rotacao,
                                 float alfa, float escalaNumeros) {
        float alfaIntangivel = carta.estaIntangivel() ? ALFA_INTANGIVEL : 1f;
        jogo.formas.begin(ShapeType.Filled);
        preencher(t, fundo);
        jogo.formas.end();
        destacar(t, borda);

        jogo.lote.begin();
        Texture retrato = jogo.retrato(carta);
        if (retrato != null) {
            desenharRetrato(retrato, t, alfa * alfaIntangivel, rotacao);
        }
        numeros(t, carta, rotacao, escalaNumeros, alfaIntangivel);
        jogo.lote.end();

        desenharIcones(t, carta, rotacao);
    }

    /**
     * Desenha o retrato (32x32) centrado no triângulo, girado 120 graus por rotação da carta.
     * Pixel art só fica nítida se cada pixel da arte ocupar um número INTEIRO de pixels da tela;
     * por isso o tamanho é arredondado para 1x, 2x, 3x... (em pixels da tela) e a posição também.
     * Se o retrato fosse esticado por um fator quebrado (ex.: 2,8x), alguns pixels ficariam mais largos.
     * (Cabe no círculo inscrito do triângulo, então girar em torno do centro nunca sai da carta.)
     */
    private void desenharRetrato(Texture retrato, Triangulo t, float alfa, int rotacao) {
        float pixelsPorUnidade = viewport.getScreenWidth() / LARGURA;       // pixels da tela por unidade do mundo
        float tamanhoIdeal = RETRATO_ARTE * t.largura() / LADO_ARTE * pixelsPorUnidade;
        int ampliacao = Math.max(1, Math.round(tamanhoIdeal / RETRATO_ARTE));
        float tamanhoTela = RETRATO_ARTE * ampliacao;

        float x = Math.round(t.centroX() * pixelsPorUnidade - tamanhoTela / 2) / pixelsPorUnidade;
        float y = Math.round(t.centroY() * pixelsPorUnidade - tamanhoTela / 2) / pixelsPorUnidade;
        float tamanho = tamanhoTela / pixelsPorUnidade;

        jogo.lote.setColor(1f, 1f, 1f, alfa);
        jogo.lote.draw(retrato, x, y, tamanho / 2, tamanho / 2, tamanho, tamanho, 1f, 1f,
                GRAUS_POR_ROTACAO * rotacao, 0, 0, retrato.getWidth(), retrato.getHeight(), false, false);
        jogo.lote.setColor(Color.WHITE);
    }

    /**
     * Escreve os 3 números de uma carta nos lados do triângulo (chamar dentro do lote).
     * A cor de cada número mostra efeitos: avermelhado se o lado perdeu pontos, esverdeado se ganhou.
     */
    protected void numeros(Triangulo t, Carta carta, int rotacao, float escala, float alfa) {
        for (int lado = 0; lado < Carta.LADOS; lado++) {
            float[] p = t.rotulo(lado, PUXAR_NUMERO);
            corTemporaria.set(Cores.doModificador(carta.getModificador(lado, rotacao)));
            corTemporaria.a = alfa;
            textoComContorno(textoDoValor(carta.getLado(lado, rotacao)), p[0], p[1], escala, corTemporaria);
        }
    }

    /** Texto centralizado com contorno escuro (fica legível por cima de qualquer desenho). Dentro do lote. */
    protected void textoComContorno(String s, float x, float y, float escala, Color cor) {
        corContorno.set(Cores.BORDA.r, Cores.BORDA.g, Cores.BORDA.b, cor.a);
        if (jogo.config.isModoDesempenho()) {
            texto(s, x + DESLOCAMENTO_SOMBRA, y - DESLOCAMENTO_SOMBRA, escala, corContorno, true);
        } else {
            for (float[] d : DESLOCAMENTOS_CONTORNO) {
                texto(s, x + d[0], y + d[1], escala, corContorno, true);
            }
        }
        texto(s, x, y, escala, cor, true);
    }

    // -------------------------------------------------------- ícones e dicas

    /**
     * Bolinhas que indicam poderes da carta: verde ao lado do número do lado com veneno (acompanha a
     * rotação) e branca no canto superior direito para uma habilidade. Passar o mouse mostra a descrição.
     */
    private void desenharIcones(Triangulo t, Carta carta, int rotacao) {
        float raio = RAIO_ICONE * t.largura();
        if (carta.temVeneno()) {
            int lado = (carta.getLadoVeneno() - rotacao + Carta.LADOS) % Carta.LADOS; // onde o lado está agora
            float[] p = t.rotulo(lado, PUXAR_ICONE_VENENO); // no mesmo lado do número, mais para dentro da carta
            desenharBolinha(p[0], p[1], raio, Cores.VENENO,
                    dica(Cores.EFEITO, Efeito.VENENO.getNome(), Efeito.VENENO.getDescricao()));
        }
        Habilidade habilidade = carta.getHabilidade();
        if (habilidade != null) {
            float x = t.centroX() + 0.12f * t.largura();
            float y = t.centroY() + 0.21f * t.largura();
            desenharLosango(x, y, raio, Color.WHITE,
                    dica(Cores.HABILIDADE, habilidade.getNome(), habilidade.getDescricao()));
        }
    }

    /** Ícone de efeito: bolinha com contorno escuro. Se o mouse estiver sobre ela, mostra a dica. */
    private void desenharBolinha(float x, float y, float raio, Color cor, String descricao) {
        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(cor);
        jogo.formas.circle(x, y, raio);
        jogo.formas.end();
        jogo.formas.begin(ShapeType.Line);
        jogo.formas.setColor(Cores.BORDA);
        jogo.formas.circle(x, y, raio);
        jogo.formas.end();
        if (mouse.dst(x, y) <= raio * 1.8f) dicaPendente = descricao;
    }

    /** Ícone de habilidade: losango (para diferenciar da bolinha dos efeitos), também com dica. */
    private void desenharLosango(float x, float y, float raio, Color cor, String descricao) {
        float meiaLargura = raio * 1.1f;
        float meiaAltura = raio * 1.5f;
        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(cor);
        jogo.formas.triangle(x - meiaLargura, y, x + meiaLargura, y, x, y + meiaAltura);
        jogo.formas.triangle(x - meiaLargura, y, x + meiaLargura, y, x, y - meiaAltura);
        jogo.formas.end();
        jogo.formas.begin(ShapeType.Line);
        jogo.formas.setColor(Cores.BORDA);
        jogo.formas.line(x - meiaLargura, y, x, y + meiaAltura);
        jogo.formas.line(x, y + meiaAltura, x + meiaLargura, y);
        jogo.formas.line(x + meiaLargura, y, x, y - meiaAltura);
        jogo.formas.line(x, y - meiaAltura, x - meiaLargura, y);
        jogo.formas.end();
        if (mouse.dst(x, y) <= raio * 1.8f) dicaPendente = descricao;
    }

    /** Monta o texto da dica com o nome colorido (marcação do libGDX: [#cor]texto[]). */
    private static String dica(Color corDoNome, String nome, String descricao) {
        return "[#" + corDoNome + "]" + nome + ":[] " + descricao;
    }

    /** Desenha a dica do ícone sob o mouse (se houver), por cima de tudo. Chamar no fim do desenho da tela. */
    protected void desenharDica() {
        if (dicaPendente == null) return;
        BitmapFont fonte = jogo.fonte(18);
        fonte.getData().markupEnabled = true;
        medida.setText(fonte, dicaPendente, Color.WHITE, LARGURA_DICA, Align.left, true);
        fonte.getData().markupEnabled = false;

        float largura = medida.width + 2 * MARGEM_DICA;
        float altura = medida.height + 2 * MARGEM_DICA;
        float x = Math.max(0f, Math.min(mouse.x + 18f, LARGURA - largura));
        float y = Math.max(0f, Math.min(mouse.y - 18f - altura, ALTURA - altura));

        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(Cores.DICA_FUNDO);
        jogo.formas.rect(x, y, largura, altura);
        jogo.formas.end();
        destacarRetangulo(x, y, largura, altura);

        jogo.lote.begin();
        fonte.draw(jogo.lote, medida, x + MARGEM_DICA, y + altura - MARGEM_DICA);
        jogo.lote.end();
    }

    private void destacarRetangulo(float x, float y, float largura, float altura) {
        jogo.formas.begin(ShapeType.Line);
        jogo.formas.setColor(Cores.DESTAQUE);
        jogo.formas.rect(x, y, largura, altura);
        jogo.formas.end();
    }

    static String textoDoValor(int valor) {
        return TEXTO_DO_VALOR[valor];
    }

    /**
     * Escreve texto (dentro do lote). Se centralizar, (x,y) é o centro do texto.
     * A escala 1 equivale a uma fonte de 16 px; a fonte é gerada no tamanho exato.
     */
    protected void texto(String s, float x, float y, float escala, Color cor, boolean centralizar) {
        int tamanho = Math.round(16 * escala);
        BitmapFont fonte = jogo.fonte(tamanho);
        fonte.setColor(cor);
        float[] medidas = medidas(tamanho, fonte, s);
        float px = centralizar ? x - medidas[0] / 2 : x;
        fonte.draw(jogo.lote, s, px, y + medidas[1] / 2);
    }

    /** {largura, altura} do texto: medido só na primeira vez, depois vem do cache. */
    private float[] medidas(int tamanho, BitmapFont fonte, String s) {
        HashMap<String, float[]> doTamanho = cacheMedidas.get(tamanho);
        if (doTamanho == null) {
            doTamanho = new HashMap<>();
            cacheMedidas.put(tamanho, doTamanho);
        }
        float[] medidas = doTamanho.get(s);
        if (medidas == null) {
            if (doTamanho.size() >= MAX_MEDIDAS) doTamanho.clear();
            medida.setText(fonte, s);
            medidas = new float[]{medida.width, medida.height};
            doTamanho.put(s, medidas);
        }
        return medidas;
    }

    // ------------------------------------------------------------- botões

    /**
     * Desenha pixel art de assets/ na posição (x,y) do mundo, no espaço que a arte ocupa ampliada 2x, mas com
     * ampliação INTEIRA em pixels da tela e posição alinhada aos pixels: nítida em qualquer tamanho de janela.
     * Chamar dentro de begin/end do lote.
     */
    protected void desenharPixelArt(Texture textura, float x, float y, float larguraArte, float alturaArte) {
        float pixelsPorUnidade = viewport.getScreenWidth() / LARGURA;
        int ampliacao = Math.max(1, Math.round(AMPLIACAO_DA_ARTE * pixelsPorUnidade));
        float larguraTela = larguraArte * ampliacao;
        float alturaTela = alturaArte * ampliacao;
        float centroX = (x + larguraArte * AMPLIACAO_DA_ARTE / 2) * pixelsPorUnidade;
        float centroY = (y + alturaArte * AMPLIACAO_DA_ARTE / 2) * pixelsPorUnidade;
        float esquerda = Math.round(centroX - larguraTela / 2) / pixelsPorUnidade;
        float baixo = Math.round(centroY - alturaTela / 2) / pixelsPorUnidade;
        jogo.lote.draw(textura, esquerda, baixo, larguraTela / pixelsPorUnidade, alturaTela / pixelsPorUnidade);
    }

    /**
     * Botão com a arte botao.png e o texto centralizado; acende ao passar o mouse e escurece se desativado.
     * Devolve true se o mouse está sobre ele (e ele está ativo). Chamar FORA do lote.
     */
    protected boolean desenharBotao(String rotulo, float x, float y, boolean ativo) {
        boolean sobre = ativo && dentro(mouse.x, mouse.y, x, y, BOTAO_L, BOTAO_A);
        jogo.lote.begin();
        jogo.lote.setColor(!ativo ? BOTAO_DESLIGADO : sobre ? Color.WHITE : BOTAO_NORMAL);
        desenharPixelArt(jogo.imagem("interface/botao.png"), x, y, BOTAO_ARTE_L, BOTAO_ARTE_A);
        jogo.lote.setColor(Color.WHITE);
        texto(rotulo, x + BOTAO_L / 2, y + BOTAO_A / 2, 1.3f, ativo ? Cores.BORDA : Cores.NEUTRA, true);
        jogo.lote.end();
        return sobre;
    }

    /** Desenha os botões de ícone do canto inferior direito: configurações embaixo e, em cima dela, tela cheia. Fora do lote. */
    protected void desenharBotoesDeCanto() {
        desenharBotaoDeIcone("interface/tela_cheia.png", CANTO_X, TELA_CHEIA_Y, "Tela Cheia (F11)");
        desenharBotaoDeIcone("interface/engrenagem.png", CANTO_X, ENGRENAGEM_Y, "Configurações");
    }

    /** Desenha o X do canto superior esquerdo (voltar). Fora do lote. */
    protected void desenharBotaoFechar() {
        desenharBotaoDeIcone("interface/fechar.png", FECHAR_X, FECHAR_Y, "Voltar");
    }

    /** Desenha a seta de sair do jogo no canto superior esquerdo (só no menu inicial). Fora do lote. */
    protected void desenharBotaoSair() {
        desenharBotaoDeIcone("interface/sair.png", FECHAR_X, FECHAR_Y, "Sair do Jogo");
    }

    /** O jogador acabou de clicar no X (ou na seta de sair, que fica no mesmo lugar) do canto superior esquerdo? */
    protected boolean cliqueNoBotaoFechar() {
        boolean clicou = Gdx.input.justTouched() && dentro(mouse.x, mouse.y, FECHAR_X, FECHAR_Y, ICONE_BOTAO, ICONE_BOTAO);
        if (clicou) somClique();
        return clicou;
    }

    /** Toca o som de clique: usar só quando o clique leva a uma ação de verdade (botão, carta, opção). */
    protected void somClique() {
        jogo.audio.somClique();
    }

    private void desenharBotaoDeIcone(String caminho, float x, float y, String dica) {
        boolean sobre = dentro(mouse.x, mouse.y, x, y, ICONE_BOTAO, ICONE_BOTAO);
        if (sobre) dicaPendente = dica;
        jogo.lote.begin();
        jogo.lote.setColor(sobre ? Color.WHITE : BOTAO_NORMAL);
        desenharPixelArt(jogo.imagem(caminho), x, y, ICONE_ARTE, ICONE_ARTE);
        jogo.lote.setColor(Color.WHITE);
        jogo.lote.end();
    }

    /**
     * Trata o clique nos botões de canto: tela cheia liga/desliga; configurações abre a tela de configurações
     * (que volta para {@code telaAtual}). Devolve true se o clique foi num deles.
     */
    protected boolean tratarBotoesDeCanto(Screen telaAtual) {
        if (!Gdx.input.justTouched()) return false;
        if (dentro(mouse.x, mouse.y, CANTO_X, TELA_CHEIA_Y, ICONE_BOTAO, ICONE_BOTAO)) {
            somClique();
            jogo.alternarTelaCheia();
            return true;
        }
        if (dentro(mouse.x, mouse.y, CANTO_X, ENGRENAGEM_Y, ICONE_BOTAO, ICONE_BOTAO)) {
            somClique();
            jogo.setScreen(new TelaConfiguracoes(jogo, telaAtual));
            return true;
        }
        return false;
    }

    protected static boolean dentro(float px, float py, float x, float y, float w, float h) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }
}
