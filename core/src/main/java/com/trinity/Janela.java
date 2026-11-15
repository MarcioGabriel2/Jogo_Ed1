package com.trinity;

import com.trinity.dados.ModoDeTela;

/**
 * Controle da janela do sistema. O jogo (módulo {@code core}) não conhece o Windows; quem abre a janela
 * (o módulo {@code lwjgl3}) entrega uma implementação desta interface ao {@link TrinityGame}.
 */
public interface Janela {

    /** Coloca a janela no modo pedido. */
    void aplicar(ModoDeTela modo);

    /**
     * Modo em que a janela está de fato agora. Pode diferir do último modo aplicado: o jogador também
     * pode maximizar pela caixinha do Windows.
     */
    ModoDeTela atual();
}
