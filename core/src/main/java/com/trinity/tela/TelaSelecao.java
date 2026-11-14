package com.trinity.tela;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.trinity.TrinityGame;
import com.trinity.estruturas.ListaEncadeada;
import com.trinity.modelo.Carta;
import com.trinity.modelo.Partida;

import java.util.Comparator;

/**
 * Tela onde o jogador monta a mão de 5 cartas entre todas as disponíveis.
 * Usa ListaEncadeada (cartas exibidas e escolhidas) e a ordenação própria (botão de ordem).
 */
public class TelaSelecao extends TelaBase {

    private static final int MAX = Partida.CARTAS_POR_MAO;
    private static final int COLUNAS = 5;
    private static final float CEL_W = 170f, CEL_H = 142f;
    private static final float GRADE_X = 40f, GRADE_Y = 470f;

    private static final float PAINEL_X = 930f;
    private static final float ORDEM_Y = 560f, JOGAR_Y = 110f;
    private static final float BTN_W = 300f, BTN_H = 56f;

    private static final String[] MODOS = {"Ordem: ID", "Ordem: soma (maior)", "Ordem: nome"};

    private final ListaEncadeada<Carta> escolhidas = new ListaEncadeada<>();
    private ListaEncadeada<Carta> exibidas;
    private Triangulo[] triangulos;
    private int modo;

    public TelaSelecao(TrinityGame jogo) {
        super(jogo);
        reordenar();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);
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

    private void iniciarPartida() {
        jogo.setScreen(new TelaPartida(jogo, escolhidas));
    }

    @Override
    public void render(float delta) {
        atualizar();
        desenhar();
    }

    private void atualizar() {
        atualizarMouse();
        if (podeJogar() && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            iniciarPartida();
            return;
        }
        if (!Gdx.input.justTouched()) return;

        if (dentro(mouse.x, mouse.y, PAINEL_X, ORDEM_Y, BTN_W, BTN_H)) {
            modo = (modo + 1) % MODOS.length;
            reordenar();
            return;
        }
        if (podeJogar() && dentro(mouse.x, mouse.y, PAINEL_X, JOGAR_Y, BTN_W, BTN_H)) {
            iniciarPartida();
            return;
        }
        int i = 0;
        for (Carta carta : exibidas) {
            if (triangulos[i].contem(mouse.x, mouse.y)) {
                if (escolhidas.contem(carta)) escolhidas.remover(carta);
                else if (escolhidas.tamanho() < MAX) escolhidas.adicionarFim(carta);
                return;
            }
            i++;
        }
    }

    private void desenhar() {
        prepararQuadro();
        desenharFundo(Cores.FUNDO);

        jogo.formas.begin(ShapeType.Filled);
        jogo.formas.setColor(Cores.BOTAO);
        jogo.formas.rect(PAINEL_X, ORDEM_Y, BTN_W, BTN_H);
        jogo.formas.setColor(podeJogar() ? Cores.BOTAO : Cores.BOTAO_OFF);
        jogo.formas.rect(PAINEL_X, JOGAR_Y, BTN_W, BTN_H);
        jogo.formas.end();

        Carta sobMouse = null;
        int i = 0;
        for (Carta carta : exibidas) {
            Triangulo t = triangulos[i++];
            boolean sobre = t.contem(mouse.x, mouse.y);
            if (sobre) sobMouse = carta;
            desenharCarta(t, escolhidas.contem(carta) ? Cores.JOGADOR : Cores.NEUTRA,
                    sobre ? Cores.DESTAQUE : Cores.BORDA, carta, 0, 1f, 1.6f);
        }

        jogo.lote.begin();
        texto("Monte sua mão", 40, 680, 2f, Cores.BORDA, false);
        texto("Clique nas cartas para escolher " + MAX + " (" + escolhidas.tamanho() + "/" + MAX + ")",
                40, 640, 1.2f, Cores.BORDA, false);

        texto(MODOS[modo], PAINEL_X + BTN_W / 2, ORDEM_Y + BTN_H / 2, 1.3f, Color.WHITE, true);
        texto("Sua mão:", PAINEL_X, 520, 1.4f, Cores.BORDA, false);
        i = 0;
        for (Carta carta : escolhidas) {
            texto(carta.getNome() + "  " + carta.getLado(0) + "-" + carta.getLado(1) + "-" + carta.getLado(2),
                    PAINEL_X, 485 - i * 30, 1.1f, Cores.BORDA, false);
            i++;
        }
        if (sobMouse != null) {
            texto("Sob o mouse:", PAINEL_X, 300, 1f, Cores.BORDA, false);
            texto(sobMouse.getNome() + "  " + sobMouse.getLado(0) + "-" + sobMouse.getLado(1) + "-" + sobMouse.getLado(2),
                    PAINEL_X, 270, 1.2f, Cores.BORDA, false);
        }
        texto("JOGAR (Enter)", PAINEL_X + BTN_W / 2, JOGAR_Y + BTN_H / 2, 1.5f, Color.WHITE, true);
        texto("Vitórias " + jogo.placar.vitorias() + "   Derrotas " + jogo.placar.derrotas()
                        + "   Empates " + jogo.placar.empates(),
                PAINEL_X, 60, 1.1f, Cores.BORDA, false);
        jogo.lote.end();
    }
}
