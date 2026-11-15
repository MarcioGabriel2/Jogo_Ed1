package com.trinity.dados;

/** Os três jeitos de mostrar o jogo na tela (escolhidos nas configurações). */
public enum ModoDeTela {

    /** Janela comum de 1280x720. */
    JANELA("Modo Janela"),
    /** Janela maximizada, com barra de título e bordas (o mesmo que a caixinha de maximizar do Windows). */
    CHEIA_COM_BORDAS("Tela Cheia com Bordas"),
    /** Janela sem bordas que cobre o monitor inteiro (a barra de tarefas fica por baixo). */
    CHEIA_SEM_BORDAS("Tela Cheia sem Bordas");

    private final String rotulo;

    ModoDeTela(String rotulo) {
        this.rotulo = rotulo;
    }

    /** Texto mostrado na tela de configurações. */
    public String getRotulo() {
        return rotulo;
    }
}
