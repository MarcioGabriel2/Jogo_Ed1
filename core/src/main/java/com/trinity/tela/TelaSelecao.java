package com.trinity.tela;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.trinity.TrinityGame;
import com.trinity.dados.Audio;
import com.trinity.estruturas.ListaEncadeada;
import com.trinity.modelo.Carta;
import com.trinity.modelo.Partida;

import java.util.Comparator;
import java.util.Random;

/**
 * Tela onde o jogador monta o deck, escolhendo 5 cartas entre todas as disponíveis.
 * As cartas mostradas e as escolhidas ficam em listas encadeadas. O botão de ordem chama o
 * merge sort próprio (por id, soma ou nome) através de {@code CatalogoCartas.ordenadas}.
 */
public class TelaSelecao extends TelaBase {

    private static final int MAX = Partida.CARTAS_POR_MAO;
    private static final int COLUNAS = 5;
    private static final float CEL_W = 170f, CEL_H = 142f;
    private static final float GRADE_X = 40f, GRADE_Y = 470f;

    private static final float PAINEL_X = 930f;
    private static final float ORDEM_Y = 560f, ALEATORIO_Y = 490f, JOGAR_Y = 110f;

    private static final String[] MODOS = {"Ordem: ID", "Ordem: Soma (Maior)", "Ordem: Nome"};

    private final ListaEncadeada<Carta> escolhidas = new ListaEncadeada<>();
    private ListaEncadeada<Carta> exibidas;
    private Triangulo[] triangulos;
    private final Random sorteio = new Random();
    private int modo;

    public TelaSelecao(TrinityGame jogo) {
        this(jogo, new ListaEncadeada<>());
    }

    /** Abre a seleção já com {@code jaEscolhidas} marcadas (usado por "Reconstruir Deck" no fim da partida). */
    public TelaSelecao(TrinityGame jogo, ListaEncadeada<Carta> jaEscolhidas) {
        super(jogo);
        for (Carta carta : jaEscolhidas) escolhidas.adicionarFim(carta);
        reordenar();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);
        jogo.audio.tocar(Audio.Faixa.CALMA);
    }

    private void reordenar() {
        Comparator<Carta> criterio = switch (modo) {
            case 1 -> Comparator.comparingInt(Carta::soma).reversed();
            case 2 -> Comparator.comparing(Carta::getNome);
            default -> Comparator.comparingInt(Carta::getId);
        };
        exibidas = jogo.catalogo.ordenadas(criterio);
        triangulos = new Triangulo[exibidas.tamanho()];
        for (int i = 0; i < triangulos.length; i++) {
            float x = GRADE_X + (i % COLUNAS) * CEL_W;
            float y = GRADE_Y - (i / COLUNAS) * CEL_H;
            triangulos[i] = Triangulo.cima(x, y, LADO_CARTA);
        }
    }

    private boolean podeJogar() {
        return escolhidas.tamanho() == MAX;
    }

    /** Troca a mão escolhida por {@code MAX} cartas sorteadas do catálogo. */
    private void escolherAleatorias() {
        escolhidas.limpar();
        for (Carta carta : jogo.catalogo.sortear(MAX, sorteio)) escolhidas.adicionarFim(carta);
    }

    private void iniciarPartida() {
        somClique();
        jogo.setScreen(new TelaPartida(jogo, escolhidas));
    }

    @Override
    public void render(float delta) {
        atualizar();
        desenhar();
    }

    private void atualizar() {
        atualizarMouse();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            jogo.setScreen(new TelaMenu(jogo));
            return;
        }
        if (podeJogar() && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            iniciarPartida();
            return;
        }
        if (!Gdx.input.justTouched()) return;
        if (tratarBotoesDeCanto(this)) return; // tela cheia / configurações
        if (cliqueNoBotaoFechar()) {
            jogo.setScreen(new TelaMenu(jogo));
            return;
        }

        if (dentro(mouse.x, mouse.y, PAINEL_X, ORDEM_Y, BOTAO_L, BOTAO_A)) {
            somClique();
            modo = (modo + 1) % MODOS.length;
            reordenar();
            return;
        }
        if (dentro(mouse.x, mouse.y, PAINEL_X, ALEATORIO_Y, BOTAO_L, BOTAO_A)) {
            somClique();
            escolherAleatorias();
            return;
        }
        if (podeJogar() && dentro(mouse.x, mouse.y, PAINEL_X, JOGAR_Y, BOTAO_L, BOTAO_A)) {
            iniciarPartida();
            return;
        }
        int i = 0;
        for (Carta carta : exibidas) {
            if (triangulos[i].contem(mouse.x, mouse.y)) {
                if (escolhidas.contem(carta)) {
                    escolhidas.remover(carta);
                    somClique();
                } else if (escolhidas.tamanho() < MAX) {
                    escolhidas.adicionarFim(carta);
                    somClique();
                }
                return;
            }
            i++;
        }
    }

    /** Ex.: "Escorpião  3-5-6  (veneno no 1º)". */
    private static String descricao(Carta carta) {
        String texto = carta.getNome() + "  " + carta.getLado(0) + "-" + carta.getLado(1) + "-" + carta.getLado(2);
        if (carta.temVeneno()) texto += "  (veneno no " + (carta.getLadoVeneno() + 1) + "º)";
        if (carta.getHabilidade() != null) texto += "  (" + carta.getHabilidade().getNome() + ")";
        return texto;
    }

    private void desenhar() {
        prepararQuadro();
        desenharFundo(Cores.FUNDO);

        Carta sobMouse = null;
        int i = 0;
        for (Carta carta : exibidas) {
            Triangulo t = triangulos[i++];
            boolean sobre = t.contem(mouse.x, mouse.y);
            if (sobre) sobMouse = carta;
            desenharCarta(t, escolhidas.contem(carta) ? Cores.JOGADOR : Cores.NEUTRA,
                    sobre ? Cores.DESTAQUE : Cores.BORDA, carta, 0, 1f, 1.6f);
        }

        desenharBotao(MODOS[modo], PAINEL_X, ORDEM_Y, true);
        desenharBotao("Cartas Aleatórias", PAINEL_X, ALEATORIO_Y, true);
        desenharBotao("JOGAR (Enter)", PAINEL_X, JOGAR_Y, podeJogar());

        jogo.lote.begin();
        texto("Monte Sua Mão", 90, 680, 2f, Cores.BORDA, false);
        texto("Clique nas cartas para escolher " + MAX + " (" + escolhidas.tamanho() + "/" + MAX + ")",
                40, 640, 1.2f, Cores.BORDA, false);

        texto("Sua Mão:", PAINEL_X, 455, 1.4f, Cores.BORDA, false);
        i = 0;
        for (Carta carta : escolhidas) {
            texto(descricao(carta), PAINEL_X, 420 - i * 30, 1.1f, Cores.BORDA, false);
            i++;
        }
        if (sobMouse != null) {
            texto("Sob o Mouse:", PAINEL_X, 255, 1f, Cores.BORDA, false);
            texto(descricao(sobMouse), PAINEL_X, 225, 1.2f, Cores.BORDA, false);
        }
        texto("Vitórias " + jogo.placar.vitorias() + "   Derrotas " + jogo.placar.derrotas()
                        + "   Empates " + jogo.placar.empates(),
                PAINEL_X, 85, 1f, Cores.BORDA, false); // acima dos ícones do canto
        jogo.lote.end();
        desenharBotoesDeCanto();
        desenharBotaoFechar();
        desenharDica();
    }
}
