package com.trinity;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.IntMap;
import com.trinity.dados.Audio;
import com.trinity.dados.CatalogoCartas;
import com.trinity.dados.Configuracoes;
import com.trinity.dados.ModoDeTela;
import com.trinity.tela.Cores;
import com.trinity.dados.Placar;
import com.trinity.modelo.Carta;
import com.trinity.tela.TelaMenu;

import java.util.HashMap;
import java.util.Map;

/**
 * Ponto de entrada do jogo (libGDX chama {@code create()} ao abrir a janela).
 * Guarda os recursos compartilhados entre as telas (desenho, fontes, retratos, catálogo e placar)
 * e abre a primeira tela, {@code TelaSelecao}.
 */
public class TrinityGame extends Game {

    private static final String ACENTOS = "áàâãäéèêëíìîïóòôõöúùûüçñÁÀÂÃÄÉÈÊËÍÌÎÏÓÒÔÕÖÚÙÛÜÇÑ";

    public ShapeRenderer formas;
    public SpriteBatch lote;
    public CatalogoCartas catalogo;
    public Placar placar;
    public Configuracoes config;
    /** Músicas e efeitos sonoros (um só para o jogo todo). */
    public Audio audio;

    /** Controle da janela do sistema (entregue por quem abriu o jogo; o núcleo não conhece o Windows). */
    private final Janela janela;
    /** Acima deste limite o V-Sync (que trava o jogo na taxa do monitor) é desligado, senão o limite não valeria. */
    private static final int FPS_MAXIMO_COM_VSYNC = 60;

    private FreeTypeFontGenerator gerador;
    private final IntMap<BitmapFont> fontes = new IntMap<>();
    // id da carta -> retrato (null quando o arquivo ainda não existe)
    private final Map<Integer, Texture> retratos = new HashMap<>();
    // caminho -> imagem de interface (fundo do menu, botões...)
    private final Map<String, Texture> imagens = new HashMap<>();

    public TrinityGame(Janela janela) {
        this.janela = janela;
    }

    @Override
    public void create() {
        formas = new ShapeRenderer();
        lote = new SpriteBatch();
        gerador = new FreeTypeFontGenerator(Gdx.files.internal("fontes/Poppins-Medium.ttf"));
        catalogo = CatalogoCartas.carregar(Gdx.files.internal("dados/cartas.csv").reader("UTF-8"));
        placar = Placar.carregar();
        config = Configuracoes.carregar();
        audio = new Audio(config);
        aplicarConfiguracoes();
        if (config.getModoDeTela() != ModoDeTela.JANELA) janela.aplicar(config.getModoDeTela());
        setScreen(new TelaMenu(this));
    }

    /** F11 liga/desliga a tela cheia em qualquer tela do jogo. */
    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) alternarTelaCheia();
        super.render();
    }

    /** Aplica as opções que mudam o funcionamento do jogo: paleta de cores, volumes, limite de quadros por segundo e V-Sync. */
    public void aplicarConfiguracoes() {
        Cores.usarPaletaDaltonica(config.isModoDaltonico());
        if (audio != null) audio.aplicarVolumes();
        int limite = config.getLimiteFps();
        Gdx.graphics.setForegroundFPS(limite); // 0 = sem limite
        Gdx.graphics.setVSync(limite != Configuracoes.FPS_ILIMITADO && limite <= FPS_MAXIMO_COM_VSYNC);
    }

    /** Modo de tela em que o jogo está agora (inclui o caso de o jogador ter maximizado pela caixinha do Windows). */
    public ModoDeTela modoDeTelaAtual() {
        return janela.atual();
    }

    /** Muda o modo de tela, lembra a escolha e salva. Os modos de tela cheia ficam como "preferido" do botão/F11. */
    public void mudarModoDeTela(ModoDeTela modo) {
        janela.aplicar(modo);
        config.setModoDeTela(modo);
        if (modo != ModoDeTela.JANELA) config.setModoTelaCheia(modo);
        config.salvar();
    }

    /** Botão/F11: de janela vai para o modo de tela cheia preferido; de qualquer tela cheia volta para a janela. */
    public void alternarTelaCheia() {
        mudarModoDeTela(janela.atual() == ModoDeTela.JANELA ? config.getModoTelaCheia() : ModoDeTela.JANELA);
    }

    /** Fonte rasterizada no tamanho exato em pixels (nítida, sem esticar), criada sob demanda. */
    public BitmapFont fonte(int tamanho) {
        BitmapFont fonte = fontes.get(tamanho);
        if (fonte == null) {
            FreeTypeFontParameter p = new FreeTypeFontParameter();
            p.size = tamanho;
            p.characters = FreeTypeFontGenerator.DEFAULT_CHARS + ACENTOS;
            p.minFilter = Texture.TextureFilter.Linear;
            p.magFilter = Texture.TextureFilter.Linear;
            fonte = gerador.generateFont(p);
            fontes.put(tamanho, fonte);
        }
        return fonte;
    }

    /**
     * Retrato 32x32 da carta, lido de assets/cartas/retratos/NN.png (NN = id com 2 dígitos).
     * Retorna null se o arquivo ainda não existir.
     */
    public Texture retrato(Carta carta) {
        if (!retratos.containsKey(carta.getId())) {
            FileHandle arquivo = Gdx.files.internal(String.format("cartas/retratos/%02d.png", carta.getId()));
            Texture textura = null;
            if (arquivo.exists()) {
                textura = new Texture(arquivo);
                textura.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest); // pixel art nítida
            }
            retratos.put(carta.getId(), textura);
        }
        return retratos.get(carta.getId());
    }

    /** Imagem de pixel art de assets/ (ex.: "interface/botao.png"), carregada uma vez e sem borrar. */
    public Texture imagem(String caminho) {
        Texture textura = imagens.get(caminho);
        if (textura == null) {
            textura = new Texture(Gdx.files.internal(caminho));
            textura.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            imagens.put(caminho, textura);
        }
        return textura;
    }

    @Override
    public void dispose() {
        super.dispose();
        audio.dispose();
        formas.dispose();
        lote.dispose();
        for (BitmapFont f : fontes.values()) f.dispose();
        for (Texture t : retratos.values()) if (t != null) t.dispose();
        for (Texture t : imagens.values()) t.dispose();
        gerador.dispose();
    }
}
