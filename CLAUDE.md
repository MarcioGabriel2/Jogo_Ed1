# Trinity — jogo de cartas triangulares (trabalho de Estrutura de Dados 1)

Responda sempre em português do Brasil. O usuário é estudante; faz TODA a arte (pixel art) e eu faço TODA a programação.
**Prazo: 24/11/2026.** 100% Java (JDK 21), libGDX 1.14.2, Gradle 8.14.3 (wrapper incluso).

## Regras de código
- **O usuário vai explicar o código ao professor**: simples, claro, nomes em português, métodos curtos, sem "truques",
  sem números mágicos (usar constantes: `Partida.CARTAS_POR_MAO`, `Carta.ESTRELA`), sem lógica duplicada.
- **Javadoc em português** em todo arquivo/classe/método não óbvio: O QUE faz e, nas estruturas de dados, ONDE é usada e o custo (O(1), O(n)...).
- **Estruturas próprias** (pacote `estruturas`): proibido `java.util` (List, ArrayList, LinkedList, Stack, Queue, Collections.sort...).
  Precisa de lista/pilha/fila/busca/ordenação → usar ou estender as de lá. Permitidos: `Random`, `Comparator`, `Function`, `Predicate`.
- `modelo/` = regras (sem libGDX); `tela/` = só desenha e lê entrada. Não misturar.
- Ao mexer em `Tabuleiro`/`Partida`: `.\gradlew.bat :core:test` e manter tudo verde.

## Requisito do professor
Qualidade do jogo · Vetor/Matriz · Generic · Arquivos · Pilha ou Fila · Lista encadeada · Busca · Ordenação.

| Item | Onde |
|---|---|
| Matriz/vetor | `Tabuleiro` (9 casas + tabelas `VIZINHO`/`LADO_VIZINHO`), `CatalogoCartas` (vetor ordenado) |
| Generic | `ListaEncadeada<T>`, `Pilha<T>`, `Fila<T>`, `Busca`, `Ordenacao` |
| Arquivos | lê `assets/dados/cartas.csv`; lê/grava `save/placar.txt` (`Placar`) e `save/config.txt` (`Configuracoes`) |
| Fila | espaços capturados na animação de captura (`TelaPartida`) — cumpre "Pilha ou Fila" |
| Pilha | existe e tem teste, **não usada no jogo** (o desfazer foi removido) |
| Lista encadeada | mãos, catálogo, telas |
| Busca | binária por id e sequencial por nome (`CatalogoCartas`) |
| Ordenação | merge sort próprio (`Ordenacao`), usado na tela de seleção |

## Regras do jogo (do "Pyramid Card Game" do Catgirl)
- Tabuleiro: 9 triângulos (1 topo, 3 meio, 5 base). Espaços 0..8; apontam p/ cima: 0,1,3,4,6,8; p/ baixo: 2,5,7.
- Carta: 3 números 1–9 ou estrela = 10 (mostrada "A"). Pode girar (3 rotações) antes de jogar.
- Cada jogador escolhe 5 cartas (entre todas, por ora) e alternam jogadas (10 cartas, 9 espaços: quem começa joga 5, o outro 4).
- Ao colocar, cada lado encostado em vizinha duela: **maior captura; empate = nada**. **Só a carta recém-colocada duela** (sem cadeia).
- Vence quem tiver mais cartas da sua cor; empate de placar existe. Quem começa: sorteio. Por ora só jogador × IA.
- Futuro: fases, cartas ganhas, 1ª fase com cartas prontas, 2 jogadores local.
- Convenção dos lados: 0,1,2 em sentido horário. Para cima: direita, base, esquerda. Para baixo: topo, direita, esquerda.

## Efeitos e habilidades
- **Efeito** = poder de um ou mais LADOS, aplicado depois que o lado ataca (enum `Efeito`, nome em verde `Cores.EFEITO`).
  **Habilidade** = passiva da carta inteira (enum `Habilidade`, nome em roxo `Cores.HABILIDADE`). Usar sempre estes termos.
- Indicadores: bolinha verde EMBAIXO do número do lado venenoso (acompanha rotação); losango branco no canto superior direito = habilidade
  (provisório). Mouse sobre o indicador mostra a dica (`TelaBase.desenharDica`).
- Cada lado tem **modificador**; valor atual = original + modificador, entre 1 e 10, e é ele que vale nos duelos (`Carta.getLado`).
  `Carta.copia()` leva só a habilidade.
- **Veneno**: coluna opcional `veneno` do CSV (nº do lado 1-3). Hoje: Escorpião (lado 1 = direita) e Serpente (lado 3 = esquerda). Quando o lado venenoso ataca (capturando ou não),
  a carta atacada fica envenenada por 3 turnos (1 turno = 1 jogada de qualquer jogador, aplicado DEPOIS da jogada: `Partida.jogar` ->
  `Tabuleiro.aplicarEfeitos`). Não age na jogada em que foi aplicado; perde 1 ponto nos 3 lados na jogada seguinte e em mais 2 (total -3).
  Lado com estrela (10 original) resiste: perde só 1 ponto, no 3º turno. Carta envenenada tem borda verde.
- **Cor dos números** (`Cores.doModificador`): branco = original; cada ponto perdido fica mais avermelhado até -4; cada ganho, mais esverdeado até +4.
  Modo daltônico: laranja/azul-céu (Okabe-Ito).
- **Ordem dos lados no CSV** (carta em pé): lado1 = direita, lado2 = base, lado3 = esquerda. O usuário passa os valores na ordem VISUAL
  esquerda-base-direita, então ao copiar para o CSV inverte-se a ordem.
- **Tóxico** (habilidade do Hoverzul, `toxico` no CSV): quem atacar a carta (encostar nela ao ser jogado, capturando ou não) fica
  envenenado por 3 turnos (`Tabuleiro.envenenarSeAtacarToxica`).
- **Espectral** (habilidade do Fantasma, coluna `habilidade` do CSV): depois de jogada (e de atacar) a carta fica **intangível** na jogada
  seguinte: não é atacada, capturada nem sofre efeitos. Não altera números. Aparece translúcida.
- "-1" vermelho sobe e some sobre a carta que perde pontos (`Jogada.enfraquecidos` -> `TelaPartida`).
- O retrato gira 120° por rotação (instantâneo por enquanto).

## Interface e configurações
- **Esc na partida** = pausa (Voltar ao Jogo / Configurações / Voltar ao Menu / Sair do Jogo); nada anda pausado. **F11** alterna tela cheia;
  menu e seleção têm botões no canto inferior direito (tela cheia em cima, engrenagem embaixo).
- **Configurações** (`TelaConfiguracoes` -> `save/config.txt`): volume de som/música (aplicado na hora, `Audio`), **Modo Daltônico**
  (azul/laranja, `Cores.adversario()`), **Modo Rápido** (sem animações de voo/virada/"-1"/salto da mão, contorno de texto simples;
  ao ligar põe FPS em 60), **Limite de FPS** (30/60/120/ilimitado; V-Sync só até 60; `TrinityGame.aplicarConfiguracoes()`).
- **Modos de tela** (`ModoDeTela`): Janela, Tela Cheia com Bordas (maximizada) e Tela Cheia sem Bordas (`setFullscreenMode` na resolução da área de trabalho). `Janela` (interface no `core`) é
  implementada por `JanelaLwjgl3` (módulo `lwjgl3`, GLFW); o modo atual é LIDO da janela. F11 alterna entre janela e o último modo cheio escolhido.
- **Fim da partida**: botões Revanche (`TelaPartida(jogo, deck)`) e Reconstruir Deck (`TelaSelecao(jogo, deck)`, cartas já marcadas).
  Cartas da mão sobem com mouse em cima (menos) e quando escolhidas (mais, borda amarela); avanço individual por carta.
- **Textos**: botões/opções/títulos em Title Case ("de/do/ao/o" minúsculos); frases explicativas e dicas em frase normal.
- **Desenho**: botões usam `assets/interface/botao.png` (124x24, 2x) via `TelaBase.desenharBotao`; pixel art sempre com ampliação inteira
  (`TelaBase.desenharPixelArt`). O menu usa UMA ampliação inteira para fundo e botões (misturar arredondamentos deformava o JOGAR).
  Texto medido fica em cache (`TelaBase.medidas`).
- **Ícones**: `ferramentas\gerar_icones.ps1` gera o ícone da janela (Fantasma, `assets/icones/`, usado em `Lwjgl3Launcher`) e ícones PROVISÓRIOS
  (engrenagem, tela cheia, X de fechar, `Sair.png` só no menu inicial; 24x24 em `assets/interface/`). Definitivos: salvar como `Engrenagem.png`,
  `Tela_Cheia.png`, `Fechar.png` em `arte\modelo` e rodar `importar_arte.bat`.

## Áudio (`dados/Audio`, um só no `TrinityGame`)
- Músicas em loop (`Music`, lidas aos poucos do disco): `musicas/menu.mp3` no menu, `musicas/calma.mp3` nas configurações
  e na montagem do deck, `musicas/batalha.ogg` na partida. Cada tela chama `Audio.tocar()` no `show()`; a faixa anterior só
  é PAUSADA, então ao voltar de outra tela ela continua de onde parou.
- Esc na partida para a música (`Audio.pausar()`); Voltar ao Jogo retoma, inclusive depois de passar pelas configurações.
  Revanche não reinicia a faixa.
- Efeitos (`Sound`): `sons/clique.wav` (botões, cartas, interruptores — só em ações de verdade, não no medidor nem no vazio)
  e `sons/girar.wav` (girar a carta, no máximo 1 som por quadro). Helper `TelaBase.somClique()`.
- Volumes de `Configuracoes` aplicados ao vivo (`Audio.aplicarVolumes()`, chamado por `TrinityGame.aplicarConfiguracoes()` e
  ao arrastar os medidores).

## Estrutura (pacote `com.trinity`)
- `estruturas/` ListaEncadeada, Pilha, Fila, Ordenacao, Busca
- `modelo/` Carta, Dono, Efeito, Habilidade, Tabuleiro, Jogada, Partida, IA (gulosa: mais capturas; gasta carta fraca primeiro)
- `dados/` CatalogoCartas, Placar, Configuracoes, ModoDeTela, Audio
- `tela/` TelaBase, TelaMenu, TelaConfiguracoes, TelaSelecao, TelaPartida, Triangulo (geometria), Cores
- `TrinityGame` (recursos compartilhados: fontes FreeType Poppins, retratos, catálogo, placar), `Janela`
- Testes JUnit 5 em `core/src/test` (`JogoTest`, `ConfiguracoesTest`...).

## Como rodar
- `rodar_jogo.bat` ou `.\gradlew.bat lwjgl3:run` — NÃO colocar ponto no fim do comando (o usuário já errou assim).
- `.\gradlew.bat :core:test` — testes.
- `importar_arte.bat` — importa PNGs de `arte\Personagens\` para `assets\cartas\retratos\NN.png`.
- `ferramentas\gerar_guias.ps1` — regenera os guias de arte em `arte\modelo\`.

## Pipeline de arte (decisões fechadas)
- Resolução lógica planejada 640x360; hoje o mundo é 1280x720 com escala exata 2x (carta = 160 px de base).
- Moldura da carta 80x70 px (usuário desenha DUAS: azul e vermelha; não tintar por código). Retrato 32x32 px, fundo transparente, em pé,
  centrado no centro do triângulo. Números nas bordas com contorno escuro.
- Retratos: arquivo começa com o id da carta (`03_goblin.png`); `importar_arte.bat` valida 32x32 e copia. Sem PNG = triângulo colorido (fallback).
- Paleta **ENDESGA 32**: azul = jogador `#0099db`, vermelho = adversário `#e43b44`, destaque `#fee761`, contorno `#181425`,
  pergaminho `#ead4aa`. Evitar azul/vermelho puros nos bichos.
- Apps do usuário: Lospec Pixel Editor e Pixilart. Plano: **5 mundos** de cartas. 1º insetos; 2º floresta (animais terrestres e aquáticos); 3º castelo assombrado / criaturas do vazio (serpente roxa etc.); 4º e 5º a definir.
  O usuário pulou algumas fases e desenha fora de ordem, por isso há ids vagos. Hoje: 12 cartas com arte (ids 1-9, 11, 12, 13); ids 10 e 14-20 são provisórios, sem retrato.
- Guias em `arte\modelo\`: `guia_carta_80x70.png`, `guia_retrato_32x32.png`; `*_so_para_ver.png` são só visualização.

## Pendências
0. **Bug de tela cheia (em aberto):** `JanelaLwjgl3.aplicar` usa `setFullscreenMode` (desktop mode) para "Sem Bordas" — melhorou (antes entrava em
   loop de redimensionamento ao tirar as bordas na mão), mas ainda PISCA um pouco ao entrar no modo sem bordas, e apertar F11 várias vezes seguidas
   nesse modo ainda dá uma bugada. Ideias: ignorar F11 por ~300 ms após a troca; deixar a troca para o próximo quadro (`Gdx.app.postRunnable`);
   ou voltar ao método de janela sem bordas, mas aplicando tudo num único passo.
1. Moldura: quando o usuário exportar o PNG 80x70 (azul/vermelha), desenhar por cima do retrato e revisar posição dos números.
2. Aplicar a paleta ENDESGA 32 em `tela/Cores.java` (oferecido, aguardando resposta).
3. Nomes/valores das 12 cartas com arte JÁ atualizados. As provisórias (10, 14-20) ficam como estão: o usuário vai preenchendo os ids vagos com a arte dos mundos.
3b. **Criar habilidade/poder para a Aranha (01) e a Serpente Roxa (12)** — o usuário pediu para deixar anotado.
4. Migrar de fato para 640x360 + fonte pixelada; fundo/botões/cursor em pixel art.
5. Música e sons prontos (`Audio`); falta dificuldade da IA, fases/cartas ganhas, 2 jogadores e trocar por faixas definitivas, se quiser.
6. Possível `CREDITOS.txt` para assets de terceiros (CC-BY). Fonte Poppins (OFL) está em `assets\fontes`.
   Nomes originais dos áudios (todos do freesound, renomeados no projeto): `Fanfare`, `Seranade`, `yet another soundtrack - Track 02 (Castle Von Krumpen)`,
   `344509__jeremysykes__select05`, `666645__bboz87__shuffle_single`, `817579__silverdubloons__slidecard04`.
7. Cronograma: 10–14/11 jogo completo c/ placeholders; 15–19/11 arquivos/menus; 20–23/11 arte/sons/polimento.
   Aconselhado começar com 10–12 cartas desenhadas (o CSV aceita qualquer quantidade).

## Armadilhas
- **Nunca tirar screenshot da tela do usuário** (já capturou outra janela dele). Peça um print. Não vejo o jogo: só confirmo que compila,
  testes passam e abre sem exceção.
- Heredocs longos no Bash do Windows falharam; criar arquivos com a ferramenta Write.
- CSV lido em UTF-8 (`reader("UTF-8")`). Fonte padrão do libGDX borra com `setScale` → usar FreeType (já feito).
- Um teste de simetria da vizinhança já pegou erro na tabela: manter `JogoTest` rodando após mexer em `Tabuleiro`.
