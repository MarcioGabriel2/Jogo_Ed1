package com.trinity.estruturas;

/**
 * ESTRUTURA DE DADOS: pilha (LIFO, "último a entrar é o primeiro a sair") GENÉRICA.
 *
 * <p>Implementada sobre {@link ListaEncadeada}: o topo da pilha é o início da lista,
 * então empilhar e desempilhar são O(1).
 *
 * <p>Onde é usada: hoje em nenhum lugar do jogo (o botão "Desfazer" e seu histórico foram removidos). Continua
 * implementada e testada ({@code EstruturasTest}); o requisito "Pilha ou Fila" é cumprido pela {@code Fila}.
 *
 * @param <T> tipo dos elementos
 */
public class Pilha<T> {

    private final ListaEncadeada<T> itens = new ListaEncadeada<>();

    /** Coloca o valor no topo. */
    public void empilhar(T valor) {
        itens.adicionarInicio(valor);
    }

    /** Remove e devolve o valor do topo. */
    public T desempilhar() {
        return itens.removerPrimeiro();
    }

    /** Valor do topo, sem remover. */
    public T topo() {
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
