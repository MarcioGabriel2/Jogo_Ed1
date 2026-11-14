# Trinity — jogo de cartas triangulares (trabalho de Estrutura de Dados 1)

Responda sempre em português do Brasil. O usuário é estudante; faz TODA a arte (pixel art) e eu faço TODA a programação.
**Prazo de entrega: 24/11/2026.** Linguagem: 100% Java (JDK 21), libGDX 1.14.2, Gradle 8.14.3 (wrapper incluso).

## Regras de código (valem para TODO Claude que mexer aqui)
- **O código será lido e explicado pelo usuário ao professor.** Deve ser claro, simples e bem organizado:
  nomes em português, métodos curtos, sem "truques" difíceis de explicar, sem números mágicos (usar constantes
  como `Partida.CARTAS_POR_MAO`, `Carta.ESTRELA`), sem lógica duplicada.
- **Todo arquivo/classe/método não óbvio tem comentário Javadoc em português** explicando O QUE faz e, nas
  estruturas de dados, ONDE são usadas e o custo (O(1), O(n)...). Ao criar código novo, siga o mesmo padrão.
- **100% Java.** Nada de Kotlin/Scala/scripts embutidos no jogo. (Scripts `.bat`/`.ps1` são só ferramentas de apoio.)
- **Estruturas de dados são próprias** (pacote `estruturas`); não usar `java.util` (List, ArrayList, LinkedList,
  Stack, Queue, Collections.sort...) para elas. Nova lista/pilha/fila/busca/ordenação → usar/estender as de lá.
  `java.util.Random`, `Comparator`, `Function` e `Predicate` são permitidos.
- Regras do jogo ficam em `modelo/` (sem libGDX); `tela/` só desenha e lê entrada. Não misturar.
- Ao mexer em `Tabuleiro`/`Partida`, rodar `.\gradlew.bat :core:test` e manter tudo passando.

## Requisito do professor (checklist)
Qualidade do jogo · Vetor/Matriz · Generic · Arquivos · Pilha ou Fila · Lista encadeada · Alg. de busca · Alg. de ordenação.
Por isso as estruturas são **próprias** (não usar `java.util` para elas): ver pacote `estruturas`.

| Item | Onde |
|---|---|
| Matriz/vetor | `Tabuleiro` (9 casas + tabelas `VIZINHO`/`LADO_VIZINHO`), `CatalogoCartas` (vetor ordenado) |
| Generic | `ListaEncadeada<T>`, `Pilha<T>`, `Fila<T>`, `Busca`, `Ordenacao` |
| Arquivos | lê `assets/dados/cartas.csv`; lê/grava `save/placar.txt` (`dados/Placar`) |
| Pilha | histórico de jogadas p/ desfazer (`Partida`) |
| Fila | fila de espaços capturados na animação de captura (`TelaPartida`) |
| Lista encadeada | mãos, catálogo, telas |
| Busca | binária por id e sequencial por nome (`CatalogoCartas`) |
| Ordenação | merge sort próprio (`Ordenacao`), usado na tela de seleção |

## Regras do jogo (transcritas do tutorial do "Pyramid Card Game" do Catgirl)
- Tabuleiro: 9 triângulos formando um triângulo maior (1 topo, 3 meio, 5 base; pontas alternam cima/baixo).
  Espaços 0..8; apontam p/ cima: 0,1,3,4,6,8; p/ baixo: 2,5,7.
- Carta: 3 números 1–9, ou estrela = 10 (mostrada como "A"). Pode girar (3 rotações) antes de jogar.
- Cada jogador escolhe 5 cartas; alternam jogadas (10 cartas, 9 espaços: quem começa joga 5, o outro 4).
- Ao colocar, cada lado encostado em carta vizinha duela: **maior vence e captura**. **Empate = nada acontece.**
- **Só a carta recém-colocada duela** (sem reação em cadeia). Vence quem tiver mais cartas da sua cor; **empate de placar existe**.
- Quem começa: sorteio. Por ora só **jogador × IA** (2 jogadores local fica para depois).
- Jogador escolhe 5 entre TODAS as cartas (por ora). Futuro: fases, cartas ganhas durante o jogo, 1ª fase com cartas prontas.

## Estrutura (pacote `com.trinity`)
- `estruturas/` ListaEncadeada, Pilha, Fila, Ordenacao (merge sort), Busca
- `modelo/` Carta, Dono, Tabuleiro, Jogada, Partida (+histórico/undo), IA (gulosa: mais capturas; gasta carta fraca primeiro)
- `dados/` CatalogoCartas (CSV), Placar (arquivo)
- `tela/` TelaBase (helpers de desenho), TelaSelecao, TelaPartida, Triangulo (geometria), Cores
- `TrinityGame` (recursos compartilhados: fontes FreeType Poppins, retratos, catálogo, placar)
- Testes JUnit 5 em `core/src/test` (14 testes, todos passando): `.\gradlew.bat :core:test`

Convenção dos lados: lados 0,1,2 em sentido horário. Para cima: direita, base, esquerda. Para baixo: topo, direita, esquerda.

## Como rodar
- `rodar_jogo.bat` (ou `.\gradlew.bat lwjgl3:run`) — NÃO colocar ponto no fim do comando (o usuário já errou assim).
- `importar_arte.bat` — importa PNGs de `arte\Personagens\` para `assets\cartas\retratos\NN.png`.
- `ferramentas\gerar_guias.ps1` — regenera os guias de arte em `arte\modelo\`.

## Pipeline de arte (decisões fechadas)
- Resolução lógica planejada **640x360**, hoje o mundo é 1280x720 com **escala exata 2x** (carta = 160 px de base).
- **Moldura da carta: 80x70 px.** **Retrato: 32x32 px**, fundo transparente, sempre em pé, centrado no centro do
  triângulo (cabe no círculo inscrito → serve p/ carta virada p/ cima e p/ baixo). Números ficam nas bordas com contorno escuro.
- Retratos: nome do arquivo começa com o id da carta (ex.: `03_goblin.png`) → `importar_arte.bat` valida 32x32 e copia.
  Carta sem PNG aparece como triângulo colorido (fallback).
- Paleta: **ENDESGA 32** (a do Lospec; usuário já usa). Azul = jogador (`#0099db`), vermelho = adversário (`#e43b44`),
  destaque `#fee761`, contorno `#181425`, pergaminho `#ead4aa`. Evitar azul/vermelho puros nos bichos.
- Moldura: usuário vai desenhar **duas** (azul e vermelha), não tintar por código (evita cores fora da paleta).
- Apps do usuário: Lospec Pixel Editor e Pixilart (PC); celular ainda em avaliação. Tema atual dos retratos: **insetos**
  (já existem aranha = 01 e barata = 02, ambas de TESTE).
- Guias em `arte\modelo\`: `guia_carta_80x70.png` (base da moldura), `guia_retrato_32x32.png`. Arquivos `*_so_para_ver.png`
  são só visualização.

## Pendências / próximos passos
1. **Moldura**: quando o usuário exportar o PNG 80x70 (azul/vermelha), desenhar por cima do retrato; revisar posição dos números.
2. Aplicar a paleta ENDESGA 32 nas cores do jogo (`tela/Cores.java`) — oferecido ao usuário, aguardando resposta.
3. Renomear as cartas conforme o tema (insetos) e ajustar valores — oferecido, aguardando o usuário escolher o tema.
4. Migrar de fato para 640x360 + fonte pixelada; fundo/botões/cursor em pixel art.
5. Usar a `Fila` (animação de captura), sons, menu inicial, dificuldade da IA, fases/cartas ganhas, 2 jogadores.
6. Possível: `CREDITOS.txt` para assets de terceiros (CC-BY exige crédito). Fonte Poppins (OFL) está em `assets\fontes`.
7. Cronograma sugerido: 10–14/11 jogo completo c/ placeholders; 15–19/11 arquivos/menus; 20–23/11 arte/sons/polimento.
   Aconselhado ao usuário começar com 10–12 cartas desenhadas (o código aceita qualquer quantidade no CSV).

## Armadilhas aprendidas
- **Não tirar screenshot da tela do usuário** (CopyFromScreen pegou outra janela dele; arquivo apagado). Peça um print ao usuário.
  Eu NÃO consigo ver a janela do jogo: só confirmo que compila, testes passam e abre sem exceção.
- Heredocs longos no Bash do Windows falharam uma vez; prefira a ferramenta Write para criar arquivos.
- O CSV é lido em UTF-8 (`reader("UTF-8")`). Fonte padrão do libGDX borra com `setScale` → usar FreeType (já feito).
- Um teste de simetria da vizinhança já pegou erro na tabela; mantenha `JogoTest` rodando após mexer em `Tabuleiro`.
