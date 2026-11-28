package com.trinity.modelo;

/**
 * Carta triangular com 3 lados (valores de 1 a 10, onde 10 é a estrela "A"),
 * um estado que diz de quem a carta é (neutro, azul ou vermelho) e efeitos de status.
 *
 * <p>Os lados são numerados 0, 1 e 2 em sentido horário. Girar a carta só muda qual valor
 * cai em cada lado (ver {@link #getLado(int, int)}); os valores em si não mudam.
 *
 * <p>EFEITOS: cada lado tem um MODIFICADOR (quanto ele ganhou ou perdeu em relação ao valor original).
 * O valor que vale nos duelos é {@code original + modificador}. O primeiro efeito é o VENENO: uma carta
 * pode ter veneno em um de seus lados; quando esse lado ataca, a carta atacada fica envenenada e perde
 * pontos nos três lados nos turnos seguintes (ver {@link #aplicarVeneno()}).
 *
 * <p>HABILIDADES são passivas da carta inteira (ver {@link Habilidade}); a primeira é a ESPECTRAL: depois de
 * jogada, a carta fica INTANGÍVEL por um turno (não é atacada, capturada nem sofre efeitos).
 */
public class Carta {

    /** Quantidade de lados de uma carta. */
    public static final int LADOS = 3;

    public static final int LADO_MINIMO = 1;
    /** Valor especial da estrela (o maior possível). */
    public static final int ESTRELA = 10;

    public static final int NEUTRO = 1;
    public static final int AZUL = 2;
    public static final int VERMELHO = 3;

    /** Valor de {@code ladoVeneno} para cartas sem a habilidade de veneno. */
    public static final int SEM_VENENO = -1;
    /** Quantos turnos (jogadas) o veneno dura. */
    public static final int TURNOS_DE_VENENO = 3;
    /** Pontos perdidos em cada lado a cada turno de veneno. */
    public static final int PERDA_POR_TURNO = 1;

    private final int id;
    private final String nome;
    private int lado1, lado2, lado3;
    private int estado;

    /** Lado (0, 1 ou 2) que carrega veneno, ou {@link #SEM_VENENO}. É uma habilidade fixa da carta. */
    private final int ladoVeneno;
    /** Habilidade passiva da carta, ou null se não tiver. */
    private final Habilidade habilidade;
    /** Intangível: não pode ser atacada, capturada nem sofrer efeitos (nem muda de valor por isso). */
    private boolean intangivel;
    /** Ficou intangível agora há pouco: a intangibilidade dura toda a jogada seguinte. */
    private boolean intangivelRecente;
    /** Quanto cada lado ganhou (+) ou perdeu (-) em relação ao valor original. */
    private final int[] modificadores = new int[LADOS];
    /** Turnos de veneno que ainda faltam (0 = não está envenenada). */
    private int turnosDeVeneno;
    /** O veneno acabou de ser aplicado nesta jogada: ele só começa a agir na jogada seguinte. */
    private boolean venenoRecente;

    public Carta(int id, String nome, int lado1, int lado2, int lado3) {
        this(id, nome, lado1, lado2, lado3, SEM_VENENO, null);
    }

    public Carta(int id, String nome, int lado1, int lado2, int lado3, int ladoVeneno) {
        this(id, nome, lado1, lado2, lado3, ladoVeneno, null);
    }

    public Carta(int id, String nome, int lado1, int lado2, int lado3, int ladoVeneno, Habilidade habilidade) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id inválido: " + id);
        }
        validarLado(lado1);
        validarLado(lado2);
        validarLado(lado3);
        if (ladoVeneno != SEM_VENENO && (ladoVeneno < 0 || ladoVeneno >= LADOS)) {
            throw new IllegalArgumentException("Lado de veneno inválido: " + ladoVeneno);
        }

        this.id = id;
        this.nome = nome;
        this.lado1 = lado1;
        this.lado2 = lado2;
        this.lado3 = lado3;
        this.ladoVeneno = ladoVeneno;
        this.habilidade = habilidade;
        this.estado = NEUTRO; // toda carta começa neutra
    }

    /** Lança erro se o valor não estiver entre 1 e 10. Escrito uma vez e usado em todo lugar. */
    private void validarLado(int valor) {
        if (valor < LADO_MINIMO || valor > ESTRELA) {
            throw new IllegalArgumentException("Valor de lado inválido: " + valor);
        }
    }

    private void validarEstado(int estado) {
        if (estado < NEUTRO || estado > VERMELHO) {
            throw new IllegalArgumentException("Estado inválido: " + estado);
        }
    }

    // getters

    public int getId() { return this.id; }
    public String getNome() { return this.nome; }
    public int getLado1() { return this.lado1; }
    public int getLado2() { return this.lado2; }
    public int getLado3() { return this.lado3; }
    public int getEstado() { return this.estado; }

    // setters (id e nome são final, então não têm setter)

    public void setLado1(int lado1) {
        validarLado(lado1);
        this.lado1 = lado1;
    }

    public void setLado2(int lado2) {
        validarLado(lado2);
        this.lado2 = lado2;
    }

    public void setLado3(int lado3) {
        validarLado(lado3);
        this.lado3 = lado3;
    }

    public void setEstado(int estado) {
        validarEstado(estado);
        this.estado = estado;
    }

    /** Valor ORIGINAL do lado 0, 1 ou 2 (o que está no CSV), sem efeitos. */
    public int getLadoOriginal(int lado) {
        switch (lado) {
            case 0: return lado1;
            case 1: return lado2;
            case 2: return lado3;
            default: throw new IllegalArgumentException("Lado inválido: " + lado);
        }
    }

    /** Valor ATUAL do lado 0, 1 ou 2: o original mais o modificador (é o que vale nos duelos). */
    public int getLado(int lado) {
        return getLadoOriginal(lado) + modificadores[lado];
    }

    /**
     * Valor atual que aparece no lado {@code lado} do espaço quando a carta está girada {@code rotacao}
     * vezes (0, 1 ou 2).
     */
    public int getLado(int lado, int rotacao) {
        return getLado(ladoDaCarta(lado, rotacao));
    }

    /** Quanto o lado do espaço ganhou (+) ou perdeu (-), considerando a rotação (usado para colorir o número). */
    public int getModificador(int lado, int rotacao) {
        return modificadores[ladoDaCarta(lado, rotacao)];
    }

    /** Converte "lado do espaço" em "lado da carta", dada a rotação. */
    private static int ladoDaCarta(int ladoDoEspaco, int rotacao) {
        return (ladoDoEspaco + rotacao) % LADOS;
    }

    /**
     * Soma ou subtrai pontos de um lado. O valor atual nunca sai do intervalo 1 a 10; o modificador
     * guarda só o que realmente mudou (ex.: um lado com valor 2 que perde 5 pontos fica com modificador -1).
     */
    public void alterarLado(int lado, int variacao) {
        int original = getLadoOriginal(lado);
        int novo = Math.max(LADO_MINIMO, Math.min(ESTRELA, getLado(lado) + variacao));
        modificadores[lado] = novo - original;
    }

    /** Soma dos 3 valores atuais (usada para ordenar e pela IA). */
    public int soma() {
        return getLado(0) + getLado(1) + getLado(2);
    }

    // ---------------------------------------------------------------- veneno

    /** Esta carta tem a habilidade de veneno em algum lado? */
    public boolean temVeneno() {
        return ladoVeneno != SEM_VENENO;
    }

    /** O lado (da carta, 0 a 2) que carrega o veneno atacando agora? Não depende da rotação. */
    public boolean venenoNoLado(int ladoDaCarta) {
        return ladoVeneno == ladoDaCarta;
    }

    public int getLadoVeneno() {
        return ladoVeneno;
    }

    public boolean estaEnvenenada() {
        return turnosDeVeneno > 0;
    }

    /** Envenena a carta: ela perderá pontos a partir da PRÓXIMA jogada. Envenenar de novo reinicia o tempo. */
    public void envenenar() {
        if (intangivel) return; // intangível não sofre efeitos
        turnosDeVeneno = TURNOS_DE_VENENO;
        venenoRecente = true;
    }

    /**
     * Chamado ao fim de cada jogada. Se estiver envenenada (e o veneno não for da jogada atual),
     * cada lado perde {@link #PERDA_POR_TURNO} ponto. Um lado com a estrela (valor máximo) tem
     * resistência: só perde 1 ponto, e apenas no último turno do veneno.
     * Devolve true se algum lado realmente perdeu pontos (a tela mostra o "-1").
     */
    public boolean aplicarVeneno() {
        if (turnosDeVeneno == 0 || intangivel) return false;
        if (venenoRecente) {            // acabou de ser envenenada: o efeito começa na jogada seguinte
            venenoRecente = false;
            return false;
        }
        int somaAntes = soma();
        turnosDeVeneno--;
        boolean ultimoTurno = turnosDeVeneno == 0;
        for (int lado = 0; lado < LADOS; lado++) {
            boolean resistente = getLadoOriginal(lado) == ESTRELA;
            if (!resistente || ultimoTurno) {
                alterarLado(lado, -PERDA_POR_TURNO);
            }
        }
        return soma() < somaAntes;
    }

    // ------------------------------------------------------------ habilidades

    public Habilidade getHabilidade() {
        return habilidade;
    }

    /** Esta carta tem a habilidade TÓXICO? (quem a atacar fica envenenado) */
    public boolean ehToxica() {
        return habilidade == Habilidade.TOXICO;
    }

    public boolean estaIntangivel() {
        return intangivel;
    }

    /** Chamado quando a carta acaba de ser colocada no tabuleiro (depois de atacar): ativa as habilidades. */
    public void aoSerJogada() {
        if (habilidade == Habilidade.ESPECTRAL) {
            intangivel = true;
            intangivelRecente = true;
        }
    }

    /**
     * Chamado ao fim de cada jogada: aplica o veneno e atualiza a intangibilidade (que dura a jogada
     * seguinte à que a carta foi colocada). Devolve true se a carta perdeu pontos.
     */
    public boolean aoFimDaJogada() {
        boolean perdeuPontos = aplicarVeneno();   // antes: ainda intangível nesta jogada, então não sofre
        if (intangivelRecente) {
            intangivelRecente = false;
        } else {
            intangivel = false;
        }
        return perdeuPontos;
    }

    /**
     * Cópia nova desta carta (neutra, sem efeitos, mas com a mesma habilidade). Cada partida joga com
     * cópias, porque o estado e os efeitos ficam dentro da carta: se a mesma instância estivesse nas duas
     * mãos, capturar uma viraria a outra junto.
     */
    public Carta copia() {
        return new Carta(id, nome, lado1, lado2, lado3, ladoVeneno, habilidade);
    }

    /** Dono da carta como {@link Dono}, ou null se ela estiver neutra. */
    public Dono getDono() {
        if (estado == AZUL) return Dono.JOGADOR;
        if (estado == VERMELHO) return Dono.ADVERSARIO;
        return null;
    }

    /** Define o estado a partir do dono; null deixa a carta neutra. */
    public void setDono(Dono dono) {
        if (dono == null) estado = NEUTRO;
        else estado = dono == Dono.JOGADOR ? AZUL : VERMELHO;
    }

    @Override
    public String toString() {
        return nome + "(" + getLado(0) + "," + getLado(1) + "," + getLado(2) + ")";
    }
}
