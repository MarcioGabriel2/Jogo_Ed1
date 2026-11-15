package com.trinity.modelo;

/**
 * EFEITOS são poderes que um ou mais LADOS da carta possuem. Eles são aplicados depois que esse
 * lado da carta ataca outra carta (ex.: veneno). Já as {@link Habilidade}s são passivas da carta inteira.
 */
public enum Efeito {

    VENENO("Veneno", "Depois que esse lado atacar outra carta, ela perderá " + Carta.PERDA_POR_TURNO
            + " de seus pontos de ataques por turno, durante " + Carta.TURNOS_DE_VENENO
            + " turnos. Afeta todos os " + Carta.LADOS
            + " lados da carta, lados de nível máximo tem resistência");

    private final String nome;
    private final String descricao;

    Efeito(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }
}
