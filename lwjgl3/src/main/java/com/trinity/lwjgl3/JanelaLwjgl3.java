package com.trinity.lwjgl3;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Window;
import com.trinity.Janela;
import com.trinity.dados.ModoDeTela;
import org.lwjgl.glfw.GLFW;

/** Controle da janela no desktop (LWJGL3/GLFW): janela, maximizada com bordas ou sem bordas cobrindo o monitor. */
public class JanelaLwjgl3 implements Janela {

    private static final int LARGURA = 1280, ALTURA = 720;

    private static Lwjgl3Graphics grafico() {
        return (Lwjgl3Graphics) Gdx.graphics;
    }

    @Override
    public void aplicar(ModoDeTela modo) {
        if (modo == atual()) return; // já está no modo pedido: não mexe (evita piscar)

        Lwjgl3Graphics grafico = grafico();
        Lwjgl3Window janela = grafico.getWindow();

        if (modo == ModoDeTela.CHEIA_SEM_BORDAS) {
            // UMA única chamada: tela cheia sem bordas do monitor, no modo de vídeo atual da área de trabalho.
            // (Tirar as bordas na mão e redimensionar a janela fazia o Windows entrar num ciclo de redimensionamentos.)
            grafico.setFullscreenMode(grafico.getDisplayMode(grafico.getMonitor()));
            return;
        }

        // volta a ser uma janela comum e sai do estado maximizado
        if (grafico.isFullscreen()) grafico.setWindowedMode(LARGURA, ALTURA);
        if (GLFW.glfwGetWindowAttrib(janela.getWindowHandle(), GLFW.GLFW_MAXIMIZED) == GLFW.GLFW_TRUE) janela.restoreWindow();

        if (modo == ModoDeTela.JANELA) {
            grafico.setWindowedMode(LARGURA, ALTURA);
        } else {
            janela.maximizeWindow();
        }
    }

    @Override
    public ModoDeTela atual() {
        Lwjgl3Graphics grafico = grafico();
        if (grafico.isFullscreen()) return ModoDeTela.CHEIA_SEM_BORDAS;
        long janela = grafico.getWindow().getWindowHandle();
        if (GLFW.glfwGetWindowAttrib(janela, GLFW.GLFW_MAXIMIZED) == GLFW.GLFW_TRUE) return ModoDeTela.CHEIA_COM_BORDAS;
        return ModoDeTela.JANELA;
    }
}
