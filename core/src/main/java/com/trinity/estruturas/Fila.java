package com.trinity.estruturas;

/**
 * ESTRUTURA DE DADOS: fila (FIFO, "primeiro a entrar é o primeiro a sair") GENÉRICA.
 *
 * <p>Implementada sobre {@link ListaEncadeada}: entra pelo fim e sai pelo início, ambos O(1).
 *
 * <p>ONDE É USADA: {@code TelaPartida} guarda numa fila os espaços capturados em uma jogada e vira uma
 * carta de cada vez, na ordem em que entraram (animação de captura). Enfileirar e desenfileirar custam O(1).
 *
 * @param <T> tipo dos elementos
 */
public class Fila<T> {

    private final ListaEncadeada<T> itens = new ListaEncadeada<>();

    /** Coloca o valor no fim da fila. */
    public void enfileirar(T valor) {
        itens.adicionarFim(valor);
    }

    /** Remove e devolve o valor da frente. */
    public T desenfileirar() {
        return itens.removerPrimeiro();
    }

    /** Valor da frente, sem remover. */
    public T frente() {
        return itens.primeiro();
    }

    public boolean estaVazia() {
        return itens.estaVazia();
    }

    public int tamanho() {
        return itens.tamanho();
    }

    public void limpar() {
        itens.limpar();
    }
}
