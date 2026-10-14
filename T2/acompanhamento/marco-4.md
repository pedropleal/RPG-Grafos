# Marco 4 — Implementação final e conclusão

**Problema:** UVA 796 — Critical Links
**Integrantes:** Pedro Pinheiro Barros Leal e Emmanuel Rosendo Parente Dias
**Linguagem:** Java 8

> Este documento registra a implementação final e sua evolução. Caso o professor tenha fornecido um roteiro escrito específico para o Marco 4, ele deve ser conferido separadamente.

## 1. Problema e solução consolidada

O problema pede as **pontes** (*critical links*) de uma rede: arestas que, quando removidas, aumentam o número de **componentes conexas**. O grafo é modelado como não direcionado, não ponderado e com vértices de `0` a `n - 1`. A entrada pode conter vários casos até EOF.

A solução final está em [`../src/Main.java`](../src/Main.java). O arquivo tem **três classes**: `Main`, `Graph` e `CC`. A cada aresta, executamos uma nova contagem de componentes com uma DFS que **ignora temporariamente essa aresta nos dois sentidos**. Se a quantidade de componentes aumentar, a aresta é uma ponte.

A definição utilizada é:

**Uma aresta `e` é ponte se, e somente se, `ω(G − e) > ω(G)`**, em que `ω(G)` é a quantidade de componentes conexas.

## 2. Exemplo do grupo

```text
      0
      |
      1
      |
      3
     / \
    2---4
```

- **Vértices:** `{0, 1, 2, 3, 4}`.
- **Arestas:** `(0,1)`, `(1,3)`, `(2,3)`, `(3,4)`, `(2,4)`.
- **Antes de remover uma aresta:** 1 componente conexa.
- **Ignorando `(0,1)`:** 2 componentes (`{0}` e `{1,2,3,4}`) → é ponte.
- **Ignorando `(1,3)`:** 2 componentes (`{0,1}` e `{2,3,4}`) → é ponte.
- **Ignorando `(2,3)`, `(3,4)` ou `(2,4)`:** continua 1 componente, pois há caminho alternativo no triângulo → não são pontes.

**Resultado:** `0 - 1` e `1 - 3`.

## 3. Organização do código final

| Classe | Responsabilidade |
|---|---|
| `Graph` | Guarda os vértices e as arestas em listas de adjacência; `addEdge(a,b)` registra as duas direções. |
| `CC` | Percorre todos os vértices com DFS e conta componentes conexas. Possui um construtor normal e outro que ignora uma aresta. |
| `Main` | Lê a entrada do UVA 796, cria o grafo, percorre as arestas, compara contagens e imprime as pontes em ordem. |

As três classes ficam no **mesmo `Main.java`** para permitir a submissão em arquivo único ao VJudge. Somente `Main` é pública.

## 4. Trechos relevantes da implementação

### 4.1 Representação por lista de adjacência (`Graph`)

```java
private final int V;
private int E;
private final ArrayList<Integer>[] adj;

public void addEdge(int v, int w) {
    adj[v].add(w);
    adj[w].add(v);
    E++;
}

public Iterable<Integer> adj(int v) {
    return adj[v];
}
```

Cada vértice possui uma lista de vizinhos. Como o grafo é não direcionado, uma aresta `(v,w)` é inserida nas listas de `v` e de `w`.

### 4.2 Contagem das componentes conexas (`CC`)

```java
public CC(Graph graph) {
    this(graph, -1, -1);
}

public CC(Graph graph, int a, int b) {
    marked = new boolean[graph.V()];
    id = new int[graph.V()];
    size = new int[graph.V()];
    count = 0;

    for (int v = 0; v < graph.V(); v++) {
        if (!marked[v]) {
            dfs(graph, v, a, b);
            count++;
        }
    }
}
```

- `marked[v]` registra se o vértice já foi visitado.
- `id[v]` identifica a componente do vértice.
- `size[count]` registra o tamanho da componente que a DFS está visitando.
- `count` representa a quantidade de componentes identificadas.

Cada vez que o laço encontra um vértice ainda não visitado, inicia uma DFS e incrementa `count`: isso significa que foi encontrada uma nova componente. Cada objeto `CC` cria seus próprios vetores, sem reutilizar marcações de contagens anteriores.

### 4.3 DFS adaptada para ignorar uma aresta (`CC`)

```java
private void dfs(Graph graph, int v, int a, int b) {
    marked[v] = true;
    id[v] = count;
    size[count]++;

    for (int w : graph.adj(v)) {
        if ((v == a && w == b) ||
            (v == b && w == a)) {
            continue;
        }

        if (!marked[w]) {
            dfs(graph, w, a, b);
        }
    }
}
```

A adaptação central é a condição com `continue`: durante **essa contagem**, a DFS desconsidera a ligação `(a,b)` e também `(b,a)`. A aresta não é apagada da estrutura `Graph`; nas outras contagens, continua disponível.

### 4.4 Leitura e construção do grafo (`Main`)

```java
Graph graph = new Graph(n);
TreeSet<Long> arestas = new TreeSet<>();

for (int i = 0; i < n; i++) {
    int v = sc.nextInt();
    String grauTexto = sc.next();
    int grau = Integer.parseInt(
        grauTexto.replace("(", "").replace(")", "")
    );

    for (int j = 0; j < grau; j++) {
        int w = sc.nextInt();
        int a = Math.min(v, w);
        int b = Math.max(v, w);
        long chave = ((long) a << 32) | (b & 0xffffffffL);

        if (arestas.add(chave)) {
            graph.addEdge(a, b);
        }
    }
}
```

A entrada usa linhas no formato `v (k) vizinho1 ... vizinhoK`. Os extremos de cada aresta são normalizados para `a ≤ b` e codificados em um `long`. O `TreeSet<Long>` elimina a duplicação típica da listagem dos dois extremos e mantém a ordem numérica das arestas; `Graph.addEdge` registra a ligação nos dois sentidos.

### 4.5 Teste de pontes (`Main`)

```java
CC original = new CC(graph);
int componentesOriginais = original.count();
ArrayList<String> pontes = new ArrayList<>();

for (long chave : arestas) {
    int a = (int) (chave >>> 32);
    int b = (int) chave;

    CC teste = new CC(graph, a, b);
    if (teste.count() > componentesOriginais) {
        pontes.add(a + " - " + b);
    }
}
```

Primeiro, `new CC(graph)` conta as componentes do grafo sem excluir nenhuma ligação. Depois, `new CC(graph, a, b)` faz uma contagem independente ignorando apenas a aresta testada. **Se a contagem crescer, a aresta é ponte**. O conjunto ordenado garante a apresentação das pontes em ordem crescente.

### 4.6 Formato de saída

```java
System.out.println(pontes.size() + " critical links");
for (String ponte : pontes) {
    System.out.println(ponte);
}
System.out.println();
```

Cada caso imprime a quantidade de pontes, uma linha por ponte e uma linha em branco ao final, conforme o UVA 796.

## 5. Referências, reaproveitamento e evolução

A implementação foi **adaptada a partir da lógica da classe `CC.java` do algs4**, apresentada no material A4_Conectividade do professor Ricardo Carubbi, e da representação por adjacência vista na disciplina. Não há dependência externa de `algs4` na submissão.

| Referência | O que foi mantido | O que mudou |
|---|---|---|
| `CC.java` | `marked[]`, `id[]`, `size[]`, `count`, DFS recursiva e laço que percorre todos os vértices | Construtor adicional `CC(Graph,int,int)` e condição na DFS para ignorar uma aresta; o construtor `CC(Graph)` continua disponível. |
| `Graph.java` | Conceito de grafo não direcionado, contagem de vértices/arestas e lista de adjacência | Foi criada uma versão mínima da classe `Graph` no próprio `Main.java`. |
| DFS / `DepthFirstPaths` | Visita de vizinhos e marcação de visitados | Não são necessários `edgeTo` ou caminhos; o objetivo é contar componentes. |
| UVA 796 | — | Leitura de `v (k) ...`, normalização das arestas, repetição das contagens e saída ordenada. |

**Histórico da estratégia:** no Marco 3 o grupo estudou a abordagem com `disc[]` e `low[]`, que detecta pontes em DFS. Uma implementação anterior dessa ideia ficou no histórico do Git. Após a orientação do professor, a solução passou a testar cada aresta e a recontar componentes. A versão intermediária concentrava a DFS na classe `Main`; a versão **final** reorganizou o código em `Main`, `Graph` e `CC`, tornando explícita a adaptação da classe estudada.

## 6. Complexidade da solução final

Se `V` é o número de vértices e `E` o número de arestas distintas:

| Operação | Custo |
|---|---|
| Construir a lista de adjacência e inserir arestas no `TreeSet` | `O(V + E log(E+1))` tempo |
| Uma contagem de componentes por DFS (`CC`) | `O(V + E)` tempo |
| Contagem original + uma contagem para cada aresta | `O((E+1)(V+E))` tempo |
| **Tempo total** | **`O(V + E log(E+1) + (E+1)(V+E))`**; para `E ≥ 1`, **`O(E(V+E))`** |
| Grafo, conjunto de arestas, pontes, vetores de `CC` e pilha da DFS | **`O(V+E)` espaço** |

**Justificativa:** uma DFS percorre no máximo todos os vértices e arestas, custando `O(V+E)`. Como fazemos **uma DFS inicial e mais `E` contagens** (uma para cada aresta), o custo predominante é `O((E+1)(V+E))`. O espaço é linear, pois mantemos listas de adjacência, um conjunto de arestas, resultados e os vetores da DFS.

A alternativa com `disc[]`/`low[]` pode ter custo menor, mas a estratégia escolhida corresponde diretamente à definição de ponte e à classe `CC` estudada.

## 7. Testes, evidências e resultado

A versão com as três classes compilou e executou com Java 8 no PowerShell. Na validação manual final, **os seis casos de [`../dados/entrada.txt`](../dados/entrada.txt) produziram exatamente o texto de [`../dados/saida-esperada.txt`](../dados/saida-esperada.txt)**.

Outras baterias de testes (11 casos, grafos exaustivos e aleatórios) constavam da documentação da **implementação anterior**. Não devem ser atribuídas à versão final até que sejam executadas novamente; o script [`../testes/validar.py`](../testes/validar.py) permanece no repositório para isso.

| Item | Resultado final |
|---|---|
| Plataforma | VJudge — UVA 796: Critical Links |
| Veredito | **Accepted** |
| Submissão | **#73379790** |
| RunID remoto | **31339506** |
| Linguagem | **Java 1.8** |
| Tempo | **620 ms** |
| Data | **14/10/2026** |

- **Print do Accepted:** [`../evidencias/verificacao_UVA.png`](../evidencias/verificacao_UVA.png).
- **Apresentação:** [`../apresentacao/T2_Critical_Links_UNIFOR.pdf`](../apresentacao/T2_Critical_Links_UNIFOR.pdf).

### Limites e hipóteses

- **Grafo simples:** pares de vértices repetidos são deduplicados; a implementação não distingue arestas paralelas independentes.
- **DFS recursiva:** profundidade excessiva pode causar `StackOverflowError` em determinadas entradas e configurações da JVM.
- Casos com vértices isolados ou grafos inicialmente desconexos são abrangidos pelo laço externo de `CC`.

## 8. Execução no PowerShell

Dentro da pasta `T2`, com o Java 8 disponível no `PATH`:

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -encoding UTF-8 -d build src/Main.java
Get-Content dados/entrada.txt | java -cp build Main
```

No Windows, se `javac` não for reconhecido, uma instalação portátil pode ser ativada temporariamente:

```powershell
$env:JAVA_HOME = "$HOME\.jdks\temurin-8"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

Os arquivos `.class` gerados pela compilação não devem ser incluídos no commit.

## 9. Conclusão

O grupo identificou as pontes do UVA 796 por meio da contagem de componentes conexas. A implementação final torna explícita a utilização de uma classe `Graph` e a adaptação de `CC.java`: para cada aresta, a DFS a ignora temporariamente e a quantidade de componentes é comparada com a original. O código obteve **Accepted** e foi validado também nos seis casos locais apresentados.

## Referências

- Material da disciplina: A2_Tipos_Representação_Computacional_, A3_BFS_DFS e A4_Conectividade — professor Ricardo Carubbi.
- [Graph — algs4](https://algs4.cs.princeton.edu/41graph/Graph.java.html).
- [CC — algs4](https://algs4.cs.princeton.edu/41graph/CC.java.html).
- [DepthFirstPaths — algs4](https://algs4.cs.princeton.edu/41graph/DepthFirstPaths.java.html).
- [Enunciado UVA 796](https://onlinejudge.org/external/7/796.pdf).