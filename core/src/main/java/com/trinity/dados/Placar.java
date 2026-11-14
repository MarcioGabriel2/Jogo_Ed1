package com.trinity.dados;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.trinity.modelo.Dono;

/**
 * ARQUIVOS: vitórias, derrotas e empates, salvos em texto no formato {@code vitorias;derrotas;empates}
 * em {@code save/placar.txt} (pasta local do jogo). Se o arquivo não existir ou estiver
 * corrompido, o placar começa zerado.
 */
public class Placar {

    private static final String ARQUIVO = "save/placar.txt";

    private int vitorias;
    private int derrotas;
    private int empates;

    public static Placar carregar() {
        Placar p = new Placar();
        FileHandle arquivo = Gdx.files.local(ARQUIVO);
        if (arquivo.exists()) {
            try {
                String[] partes = arquivo.readString().trim().split(";");
                p.vitorias = Integer.parseInt(partes[0]);
                p.derrotas = Integer.parseInt(partes[1]);
                p.empates = Integer.parseInt(partes[2]);
            } catch (RuntimeException e) {
                // arquivo corrompido: começa do zero
                p.vitorias = p.derrotas = p.empates = 0;
            }
        }
        return p;
    }

    /** Registra o resultado (vencedor null = empate) e salva no arquivo. */
    public void registrar(Dono vencedor) {
        if (vencedor == null) empates++;
        else if (vencedor == Dono.JOGADOR) vitorias++;
        else derrotas++;
        Gdx.files.local(ARQUIVO).writeString(vitorias + ";" + derrotas + ";" + empates, false);
    }

    public int vitorias() {
        return vitorias;
    }

    public int derrotas() {
        return derrotas;
    }

    public int empates() {
        return empates;
    }
}
