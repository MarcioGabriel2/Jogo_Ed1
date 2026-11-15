package com.trinity.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.trinity.TrinityGame;

public class Lwjgl3Launcher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Trinity");
        config.useVsync(true);
        config.setForegroundFPS(60);
        config.setWindowedMode(1280, 720);
        // ícone da janela e da barra de tarefas: o Fantasma (gerado por ferramentas\gerar_icones.ps1)
        config.setWindowIcon("icones/icone128.png", "icones/icone64.png", "icones/icone32.png", "icones/icone16.png");
        new Lwjgl3Application(new TrinityGame(new JanelaLwjgl3()), config);
    }
}
