package com.trinity.dados;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

/**
 * Opções do jogador: volume do som e da música, modo daltônico e modo de desempenho.
 *
 * <p>ARQUIVOS: salvas em texto, uma opção por linha ({@code chave=valor}), em {@code save/config.txt}.
 * Se o arquivo não existir ou tiver linhas inválidas, os valores padrão são usados.
 */
public class Configuracoes {

    private static final String ARQUIVO = "save/config.txt";

    private static final String CHAVE_SOM = "som";
    private static final String CHAVE_MUSICA = "musica";
    private static final String CHAVE_DALTONICO = "daltonico";
    private static final String CHAVE_DESEMPENHO = "desempenho";
    private static final String CHAVE_FPS = "fps";
    private static final String CHAVE_TELA = "tela";
    private static final String CHAVE_TELA_CHEIA = "telaCheia";

    /** Valor de {@code limiteFps} que significa "sem limite". */
    public static final int FPS_ILIMITADO = 0;
    /** Limites de quadros por segundo que o jogador pode escolher, em ordem. */
    public static final int[] OPCOES_FPS = {30, 60, 120, FPS_ILIMITADO};
    /** Limite usado por padrão e ao ligar o modo de desempenho. */
    public static final int FPS_PADRAO = 60;

    private float volumeSom = 0.8f;
    private float volumeMusica = 0.6f;
    private boolean modoDaltonico;
    private boolean modoDesempenho;
    private int limiteFps = FPS_PADRAO;
    /** Modo de tela escolhido por último (aplicado ao abrir o jogo). */
    private ModoDeTela modoDeTela = ModoDeTela.JANELA;
    /** Modo de tela cheia preferido: o que o botão/F11 de tela cheia liga. */
    private ModoDeTela modoTelaCheia = ModoDeTela.CHEIA_SEM_BORDAS;

    /** Lê o arquivo de configurações (ou devolve os padrões se ele não existir). */
    public static Configuracoes carregar() {
        FileHandle arquivo = Gdx.files.local(ARQUIVO);
        return arquivo.exists() ? deTexto(arquivo.readString()) : new Configuracoes();
    }

    /** Grava as configurações no arquivo. */
    public void salvar() {
        Gdx.files.local(ARQUIVO).writeString(paraTexto(), false);
    }

    /** Converte o texto do arquivo em configurações; linhas inválidas são ignoradas. (Sem libGDX: testável.) */
    public static Configuracoes deTexto(String texto) {
        Configuracoes config = new Configuracoes();
        for (String linha : texto.split("\\R")) {
            String[] partes = linha.split("=", 2);
            if (partes.length != 2) continue;
            String valor = partes[1].trim();
            try {
                switch (partes[0].trim()) {
                    case CHAVE_SOM -> config.setVolumeSom(Float.parseFloat(valor));
                    case CHAVE_MUSICA -> config.setVolumeMusica(Float.parseFloat(valor));
                    case CHAVE_DALTONICO -> config.modoDaltonico = Boolean.parseBoolean(valor);
                    case CHAVE_DESEMPENHO -> config.modoDesempenho = Boolean.parseBoolean(valor);
                    case CHAVE_FPS -> config.setLimiteFps(Integer.parseInt(valor));
                    case CHAVE_TELA -> config.modoDeTela = ModoDeTela.valueOf(valor);
                    case CHAVE_TELA_CHEIA -> config.setModoTelaCheia(ModoDeTela.valueOf(valor));
                    default -> { }
                }
            } catch (IllegalArgumentException e) { // inclui NumberFormatException
                // valor inválido: fica o padrão
            }
        }
        return config;
    }

    /** Texto no formato do arquivo, uma opção por linha. */
    public String paraTexto() {
        return CHAVE_SOM + "=" + volumeSom + "\n"
                + CHAVE_MUSICA + "=" + volumeMusica + "\n"
                + CHAVE_DALTONICO + "=" + modoDaltonico + "\n"
                + CHAVE_DESEMPENHO + "=" + modoDesempenho + "\n"
                + CHAVE_FPS + "=" + limiteFps + "\n"
                + CHAVE_TELA + "=" + modoDeTela + "\n"
                + CHAVE_TELA_CHEIA + "=" + modoTelaCheia + "\n";
    }

    public float getVolumeSom() {
        return volumeSom;
    }

    public float getVolumeMusica() {
        return volumeMusica;
    }

    /** Volume de 0 (mudo) a 1 (máximo); valores fora disso são ajustados ao limite. */
    public void setVolumeSom(float volume) {
        this.volumeSom = limitar(volume);
    }

    public void setVolumeMusica(float volume) {
        this.volumeMusica = limitar(volume);
    }

    public boolean isModoDaltonico() {
        return modoDaltonico;
    }

    public void setModoDaltonico(boolean ligado) {
        this.modoDaltonico = ligado;
    }

    public boolean isModoDesempenho() {
        return modoDesempenho;
    }

    public void setModoDesempenho(boolean ligado) {
        this.modoDesempenho = ligado;
    }

    public ModoDeTela getModoDeTela() {
        return modoDeTela;
    }

    public void setModoDeTela(ModoDeTela modo) {
        this.modoDeTela = modo;
    }

    /** Modo de tela cheia que o botão/F11 liga (nunca {@link ModoDeTela#JANELA}). */
    public ModoDeTela getModoTelaCheia() {
        return modoTelaCheia;
    }

    public void setModoTelaCheia(ModoDeTela modo) {
        if (modo == ModoDeTela.JANELA) throw new IllegalArgumentException("modo de tela cheia não pode ser JANELA");
        this.modoTelaCheia = modo;
    }

    /** Limite de quadros por segundo (um de {@link #OPCOES_FPS}; {@link #FPS_ILIMITADO} = sem limite). */
    public int getLimiteFps() {
        return limiteFps;
    }

    public void setLimiteFps(int fps) {
        for (int opcao : OPCOES_FPS) {
            if (opcao == fps) {
                this.limiteFps = fps;
                return;
            }
        }
        throw new IllegalArgumentException("limite de fps inválido: " + fps);
    }

    private static float limitar(float volume) {
        if (Float.isNaN(volume)) return 0f;
        return Math.max(0f, Math.min(1f, volume));
    }
}
