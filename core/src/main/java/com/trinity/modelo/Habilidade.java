package com.trinity.modelo;

/**
 * HABILIDADES são passivas que algumas cartas possuem: não dependem de um lado específico para
 * funcionar. Já os {@link Efeito}s são poderes de lados que agem quando o lado ataca.
 */
public enum Habilidade {

    ESPECTRAL("Espectral", "Depois de ser jogada, essa carta ficará intangível por um turno, "
            + "o que significa que ela não poderá ser capturada nesse turno"),

    TOXICO("Tóxico", "Qualquer criatura que atacar essa será envenenada por "
            + Carta.TURNOS_DE_VENENO + " turnos");

    private final String nome;
    private final String descricao;

    Habilidade(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Habilidade pelo nome escrito no CSV (ex.: "espectral"), sem diferenciar maiúsculas. */
    public static Habilidade deNome(String texto) {
        return valueOf(texto.trim().toUpperCase());
    }
}
