# T2 — UVA 796: Critical Links

## Problema e objetivo

O problema **UVA 796 — Critical Links** pede a identificação das **pontes** de uma rede de computadores representada por um grafo não direcionado. Uma ponte é uma aresta cuja remoção aumenta o número de componentes conexas do grafo.

A solução final aplica diretamente essa definição: para cada aresta, executa novamente a busca em profundidade (DFS), **ignorando temporariamente a aresta**, e compara o total de componentes com o do grafo original.

## Integrantes

- Pedro Pinheiro Barros Leal
- Emmanuel Rosendo Parente Dias

**Disciplina:** Resolução de Problemas com Grafos — UNIFOR
**Linguagem:** Java 8

## Modelo do grafo

- **Vértices:** computadores, numerados de `0` a `n - 1`.
- **Arestas:** conexões bidirecionais entre computadores.
- **Tipo:** grafo não direcionado e não ponderado; pode conter várias componentes conexas.
- **Representação:** lista de adjacência na classe `Graph`.

Exemplo estudado pelo grupo:

```text
    0
    |
    1
    |
    3
   / \
  2---4
```

`V = {0, 1, 2, 3, 4}`
`E = {(0,1), (1,3), (2,3), (3,4), (2,4)}`

As pontes são **`0 - 1` e `1 - 3`**. As arestas do triângulo `2–3–4–2` não são pontes, pois existem caminhos alternativos.

A propriedade utilizada é:

**`e` é ponte se, e somente se, `ω(G - e) > ω(G)`**, onde `ω` é a quantidade de componentes conexas.

## Organização da solução

A implementação fica em [src/Main.java](src/Main.java), contendo **três classes no mesmo arquivo** para permitir a submissão no juiz:

| Classe | Responsabilidade |
|---|---|
| `Main` | Lê a entrada do UVA 796, armazena as arestas sem duplicação, testa cada aresta e imprime as pontes ordenadas. |
| `Graph` | Guarda os vértices e a lista de adjacência; `addEdge(a,b)` registra os dois sentidos da conexão. |
| `CC` | Adaptação da classe de componentes conexas do algs4, utilizando DFS e os campos `marked[]`, `id[]`, `size[]` e `count`. |

### Como identificamos as pontes

1. `CC original = new CC(graph)` calcula o número inicial de componentes conexas.
2. Para cada aresta normalizada `(a, b)`, executamos `CC teste = new CC(graph, a, b)`.
3. A DFS ignora essa aresta **nos dois sentidos** por meio de `continue`, sem removê-la fisicamente da lista de adjacência.
4. Se `teste.count() > componentesOriginais`, a aresta é uma ponte.
5. O programa imprime o total de `critical links`, as arestas `a - b` em ordem numérica e uma linha em branco ao final de cada caso.

Trecho central da adaptação:

```java
for (int w : graph.adj(v)) {
    if ((v == a && w == b) || (v == b && w == a)) {
        continue;
    }
    if (!marked[w]) {
        dfs(graph, w, a, b);
    }
}
```

O construtor `CC(Graph)` usa `(-1, -1)` para não ignorar nenhuma aresta; `CC(Graph, int a, int b)` executa o teste de uma aresta específica.

## Evolução do trabalho

- **Marco 1 — Modelagem:** definição do problema, vértices, arestas e instância de exemplo.
- **Marco 2 — Representação:** escolha da lista de adjacência e análise estrutural do grafo.
- **Marco 3 — DFS:** estudo da conectividade e, inicialmente, da alternativa com `disc[]`/`low[]`.
- **Marco 4 — Solução final:** por orientação do professor, adotamos a contagem de componentes conexas com `CC` adaptada e o teste de remoção lógica de cada aresta.

A abordagem inicial com `disc[]`/`low[]` foi estudada, mas **não é o algoritmo utilizado na versão final**. O código definitivo não usa Tarjan para detectar pontes.

A classe `CC` foi adaptada da referência do algs4 apresentada na disciplina; `Graph` é uma implementação mínima compatível, e `Main` cuida da entrada/saída do UVA 796. Não é necessário instalar a biblioteca algs4.

## Como compilar e executar

A partir da pasta `T2`, com um JDK 8 disponível no `PATH`:

```powershell
javac -d . src/Main.java
Get-Content dados/entrada.txt | java Main
```

Alternativamente, para manter os `.class` em uma pasta separada:

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -encoding UTF-8 -d build src/Main.java
Get-Content dados/entrada.txt | java -cp build Main
```

Em Windows PowerShell, o redirecionamento `<` não funciona como no terminal `cmd`/bash. O programa lê diversos casos até EOF.

Se o Java 8 portátil estiver em `$HOME\.jdks\temurin-8`, configure o terminal:

```powershell
$env:JAVA_HOME = "$HOME\.jdks\temurin-8"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

Os dados de teste ficam em [entrada.txt](dados/entrada.txt), [saida-esperada.txt](dados/saida-esperada.txt) e [casos-de-teste.txt](dados/casos-de-teste.txt). Há também um script auxiliar em [testes/validar.py](testes/validar.py).

## Complexidade

Sejam **V** o número de vértices e **E** o número de arestas distintas:

| Operação | Custo |
|---|---|
| Construção do grafo e inserção no `TreeSet` | `O(V + E log(E + 1))` |
| Uma execução completa de `CC` com DFS | `O(V + E)` |
| Uma execução original + E testes de arestas | `O((E + 1)(V + E))` |
| **Tempo total** | **`O((E + 1)(V + E) + E log(E + 1))`**, usualmente descrito como `O(E(V + E))` para `E ≥ 1` |
| **Espaço total** | **`O(V + E)`** |

Cada DFS percorre os vértices e as adjacências. Repetimos a contagem para cada uma das E arestas. A lista de adjacência, os vetores de `CC`, a pilha de recursão, o conjunto de arestas e a lista de pontes ocupam `O(V + E)` de memória.

## Testes e resultado

**Validação manual da versão final em 14/10/2026:** o código Java 8 compilou e a saída dos **6 casos** de `dados/entrada.txt` coincidiu com `dados/saida-esperada.txt`, inclusive a quantidade e a ordem das pontes.

A documentação anterior também registrava testes ampliados (11 casos comentados, grafos pequenos exaustivos, grafos aleatórios e amostra UVA), efetuados durante o desenvolvimento. **Esses testes ampliados devem ser reexecutados na implementação atual antes de serem atribuídos à versão final.**

| Resultado da submissão final | Valor |
|---|---|
| Plataforma | VJudge — UVA 796 |
| Veredito | **Accepted** |
| Linguagem | Java 1.8 |
| Tempo | **620 ms** |
| VJudge submission | **#73379790** |
| Remote RunID | **31339506** |
| Data | **14/10/2026** |

Evidência: [verificacao_UVA.png](evidencias/verificacao_UVA.png).
Apresentação final: [T2_Critical_Links_UNIFOR.pdf](apresentacao/T2_Critical_Links_UNIFOR.pdf).

### Observações

- A implementação trata cada par de vértices como uma única aresta; foi construída considerando **grafo simples**, conforme a modelagem do grupo.
- A DFS é recursiva, e entradas extremamente profundas podem exceder a pilha de execução.
- A entrada é interpretada no formato `v (k) vizinhos...`, usado pelo UVA 796.

## Estrutura do T2

```text
T2/
├── README.md
├── acompanhamento/
│   ├── marco-1.md
│   ├── marco-2.md
│   ├── marco-3.md
│   └── marco-4.md
├── apresentacao/
│   └── T2_Critical_Links_UNIFOR.pdf
├── dados/
│   ├── casos-de-teste.txt
│   ├── entrada.txt
│   └── saida-esperada.txt
├── evidencias/
│   └── verificacao_UVA.png
├── src/
│   └── Main.java
└── testes/
    ├── resultado-local.md
    └── validar.py
```

## Acompanhamento

- [Marco 1 — Modelagem](acompanhamento/marco-1.md)
- [Marco 2 — Representação computacional](acompanhamento/marco-2.md)
- [Marco 3 — Estratégia e DFS](acompanhamento/marco-3.md)
- [Marco 4 — Implementação e conclusão](acompanhamento/marco-4.md)

## Referências

- [Enunciado oficial UVA 796](https://onlinejudge.org/external/7/796.pdf)
- [Graph — algs4](https://algs4.cs.princeton.edu/41graph/Graph.java.html)
- [DepthFirstPaths — algs4](https://algs4.cs.princeton.edu/41graph/DepthFirstPaths.java.html)
- [CC — algs4](https://algs4.cs.princeton.edu/41graph/CC.java.html)

Documentação organizada com apoio de IA; a modelagem, o código, os testes e a apresentação devem ser compreendidos pelos integrantes.
