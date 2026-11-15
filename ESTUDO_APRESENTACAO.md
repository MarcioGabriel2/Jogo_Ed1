# Estudo para a apresentação (10 min)

Regra de ouro: uma estrutura por vez, ~30 segundos cada. Mostrar o arquivo e dizer uma frase.

## Onde está cada requisito

| Requisito | Onde está | O que dizer em uma frase |
|---|---|---|
| Vetor/Matriz | `Tabuleiro`: vetor de 9 casas e as matrizes `VIZINHO` e `LADO_VIZINHO` | "A matriz diz quem encosta em quem; consultar um vizinho é O(1), sem cálculo geométrico." |
| Generic | `ListaEncadeada<T>`, `Pilha<T>`, `Fila<T>`, `Busca`, `Ordenacao` | "Escrevi uma vez e serve para qualquer tipo: cartas, inteiros, etc." |
| Lista encadeada | Mãos dos jogadores, catálogo, lista de capturados | "Cada nó aponta para o próximo; inserir no fim e remover são operações simples." |
| Fila | `TelaPartida` (animação de captura) | "As capturas entram na fila e viram uma de cada vez, na ordem; entrar e sair é O(1)." |
| Pilha | `Pilha<T>` existe e tem teste, mas **não é usada no jogo** (o desfazer foi removido). Basta a Fila. | "Se perguntarem: pilha é LIFO; implementei, mas o jogo usa a fila." |
| Busca | `CatalogoCartas`: binária por id, sequencial por nome | "Catálogo ordenado por id, então a binária é O(log n); por nome precisa ser sequencial, O(n)." |
| Ordenação | `Ordenacao` (merge sort), usada na tela de seleção | "Merge sort divide ao meio e junta ordenado, O(n log n)." |
| Arquivos | Lê `assets/dados/cartas.csv`; lê e grava `save/placar.txt` | "As cartas vêm de um arquivo, então dá para criar novas sem mexer no código." |
| Qualidade | O jogo em si | "Jogador contra IA gulosa, com rotação de cartas e captura por lados." |

## Como funciona a animação de captura (Fila)

1. O modelo (`Partida`/`Tabuleiro`) resolve a jogada inteira de uma vez e devolve a lista de espaços capturados.
2. A tela (`TelaPartida.iniciarAnimacao`) coloca esses espaços numa `Fila` e marca cada um como "ainda não virou".
3. Enquanto a fila não está vazia, o jogo fica parado. A cada 0,4 s (`INTERVALO_CAPTURA`) a tela tira
   o primeiro da fila (`desenfileirar`), desmarca e destaca a carta; ela passa a ser desenhada com a cor do novo dono.
4. Quando a fila esvazia, o jogo volta ao normal.

Não precisa de frames desenhados: o efeito é só troca de cor + destaque amarelo.
Se um dia quiser arte, dá para desenhar frames de "virar" e trocar o destaque por eles.

## Perguntas prováveis
- Por que lista encadeada e não vetor? (Mão muda de tamanho; inserir/remover sem deslocar elementos.)
- Por que busca binária no catálogo? (Está ordenado por id; O(log n) contra O(n).)
- Qual a diferença entre pilha e fila? (LIFO x FIFO; onde cada uma é usada.)
- Por que a IA é "gulosa"? (Escolhe a jogada que captura mais no momento, sem olhar jogadas futuras.)
