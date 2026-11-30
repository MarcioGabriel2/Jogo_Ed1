package com.trinity.dados;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

import java.util.HashMap;
import java.util.Map;

/**
 * Músicas e efeitos sonoros do jogo, com os volumes das {@link Configuracoes}.
 *
 * <p>MÚSICA: as faixas são arquivos longos e ficam em {@link Music} (o libGDX lê aos poucos, direto do disco,
 * sem carregar os 3 MB na memória). Cada faixa é carregada só na primeira vez que toca e fica em loop.
 * {@link #tocar(Faixa)} pausa a faixa anterior em vez de parar: assim, ao voltar de uma tela, a música
 * recomeça de onde parou.
 *
 * <p>SOM: os efeitos são curtos e ficam em {@link Sound} (carregados inteiros na memória, podem tocar
 * vários ao mesmo tempo). O volume deles é aplicado no momento de tocar.
 *
 * <p>ARQUIVOS: {@code assets/musicas/} e {@code assets/sons/}. Usada por {@code TrinityGame} (dono único
 * da instância) e pelas telas do pacote {@code tela}.
 */
public class Audio {

    /** Faixas de música do jogo e seus arquivos. */
    public enum Faixa {
        MENU("musicas/menu.mp3"),
        CALMA("musicas/calma.mp3"),
        BATALHA("musicas/batalha.ogg");

        private final String arquivo;

        Faixa(String arquivo) {
            this.arquivo = arquivo;
        }

        public String getArquivo() {
            return arquivo;
        }
    }

    private static final String SOM_CLIQUE = "sons/clique.wav";
    private static final String SOM_GIRAR = "sons/girar.wav";

    private final Configuracoes config;
    /** Faixa -> música. Carregada na primeira vez que toca (por isso o mapa começa vazio). */
    private final Map<Faixa, Music> musicas = new HashMap<>();
    private final Sound clique;
    private final Sound girar;
    /** Faixa que está tocando (ou pausada); null enquanto nenhuma tocou. */
    private Faixa faixaAtual;

    /** Carrega os efeitos de som (as músicas carregam na primeira vez que tocam). */
    public Audio(Configuracoes config) {
        this.config = config;
        clique = Gdx.audio.newSound(Gdx.files.internal(SOM_CLIQUE));
        girar = Gdx.audio.newSound(Gdx.files.internal(SOM_GIRAR));
    }

    /**
     * Troca a música de fundo: pausa a atual e toca a pedida (ou retoma, se ela já estava pausada).
     * Chamar a mesma faixa de novo não faz nada, para a música não reiniciar a cada quadro.
     */
    public void tocar(Faixa faixa) {
        if (faixa == faixaAtual) return;
        if (faixaAtual != null) musicas.get(faixaAtual).pause();

        Music musica = musica(faixa);
        musica.setVolume(config.getVolumeMusica());
        musica.play();
        faixaAtual = faixa;
    }

    /** Para a música de fundo no ponto em que está (ex.: menu de pausa da partida). */
    public void pausar() {
        if (faixaAtual != null) musicas.get(faixaAtual).pause();
    }

    /** Continua a música de fundo de onde ela parou. */
    public void retomar() {
        if (faixaAtual != null) musicas.get(faixaAtual).play();
    }

    /** Passa os volumes salvos para a música que está tocando (chamado ao mexer nos medidores). */
    public void aplicarVolumes() {
        for (Music musica : musicas.values()) musica.setVolume(config.getVolumeMusica());
    }

    /** Som de clique em botão, carta, interruptor ou opção. */
    public void somClique() {
        tocarEfeito(clique);
    }

    /** Som de girar a carta (roda do mouse, botão direito ou Q/E). */
    public void somGirar() {
        tocarEfeito(girar);
    }

    /** Toca um efeito com o volume de som das configurações; volume zero nem toca. */
    private void tocarEfeito(Sound efeito) {
        float volume = config.getVolumeSom();
        if (volume > 0f) efeito.play(volume);
    }

    /** Devolve a música da faixa, carregando-a (em loop) na primeira vez. */
    private Music musica(Faixa faixa) {
        Music musica = musicas.get(faixa);
        if (musica == null) {
            musica = Gdx.audio.newMusic(Gdx.files.internal(faixa.getArquivo()));
            musica.setLooping(true);
            musica.setVolume(config.getVolumeMusica());
            musicas.put(faixa, musica);
        }
        return musica;
    }

    /** Libera músicas e efeitos; chamado ao fechar o jogo. */
    public void dispose() {
        for (Music musica : musicas.values()) musica.dispose();
        musicas.clear();
        clique.dispose();
        girar.dispose();
    }
}
