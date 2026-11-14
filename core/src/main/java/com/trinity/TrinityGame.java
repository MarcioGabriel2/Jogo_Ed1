package com.trinity;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.IntMap;
import com.trinity.dados.CatalogoCartas;
import com.trinity.dados.Placar;
import com.trinity.modelo.Carta;
import com.trinity.tela.TelaSelecao;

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

    private FreeTypeFontGenerator gerador;
    private final IntMap<BitmapFont> fontes = new IntMap<>();
    // id da carta -> retrato (null quando o arquivo ainda não existe)
    private final Map<Integer, Texture> retratos = new HashMap<>();

    @Override
    public void create() {
        formas = new ShapeRenderer();
        lote = new SpriteBatch();
        gerador = new FreeTypeFontGenerator(Gdx.files.internal("fontes/Poppins-Medium.ttf"));
        catalogo = CatalogoCartas.carregar(Gdx.files.internal("dados/cartas.csv").reader("UTF-8"));
        placar = Placar.carregar();
        setScreen(new TelaSelecao(this));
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

    @Override
    public void dispose() {
        super.dispose();
        formas.dispose();
        lote.dispose();
        for (BitmapFont f : fontes.values()) f.dispose();
        for (Texture t : retratos.values()) if (t != null) t.dispose();
        gerador.dispose();
    }
}
