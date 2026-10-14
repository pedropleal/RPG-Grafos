# Marco 3 — Estruturas e estratégia de DFS

**Problema:** UVA 796 — Critical Links
**Integrantes:** Pedro Pinheiro Barros Leal e Emmanuel Rosendo Parente Dias

> **Registro da evolução:** este marco preserva a estratégia inicial com `disc[]` e `low[]`. Após a orientação do professor, a implementação final passou a utilizar a classe `CC`, adaptada para ignorar uma aresta por vez e recontar as componentes conexas. O código definitivo está em [`../src/Main.java`](../src/Main.java).

## Escopo

Apresentar as estruturas de representação e busca em profundidade, explicar o primeiro planejamento do grupo e documentar a mudança para a solução efetivamente implementada. A estratégia original com `disc[]` e `low[]` permanece registrada como etapa do desenvolvimento, **não como o algoritmo atualmente executado**.

## Classes de referência

| Classe de referência | Papel no estudo e no projeto |
|---|---|
| `Graph` | Representação de grafo não direcionado por listas de adjacência; na versão final há uma classe `Graph` simplificada, compatível com os métodos necessários. |
| `DepthFirstPaths` | Referência para o funcionamento da DFS e para a marcação dos vértices visitados. |
| `CC` | Base principal da versão final: uma DFS para cada vértice ainda não marcado, contabilizando as componentes conexas. |

Os materiais estudados explicam a representação de grafos, a DFS e as componentes conexas. A detecção de pontes pela remoção lógica de arestas foi uma adaptação para o UVA 796.

## Estratégia inicialmente planejada: `disc[]` e `low[]`

A primeira proposta identificava pontes durante uma DFS utilizando:

| Estrutura | Finalidade planejada |
|---|---|
| Lista de adjacência | Guardar os vizinhos de cada vértice. |
| `marked[]` | Indicar os vértices já visitados. |
| `parent[]` / `edgeTo[]` | Registrar o pai na árvore da DFS. |
| `disc[]` | Registrar a ordem de descoberta do vértice. |
| `low[]` | Menor tempo de descoberta alcançável pela subárvore por caminhos da DFS e, no máximo, uma aresta de retorno. |
| Contador de tempo | Numerar as descobertas. |
| Lista de pontes | Armazenar os pares identificados como pontes. |
| Pilha da DFS | Manter as chamadas recursivas em andamento. |

Nessa proposta, uma aresta da árvore DFS `(v,w)` seria ponte se **`low[w] > disc[v]`**. O grupo estudou essa propriedade antes de optar por outra estratégia na implementação final.

### Rastreamento manual da proposta inicial

Grafo de exemplo utilizado nos marcos:

```text
    0
    |
    1
    |
    3
   / \
  2---4
```

As listas de adjacência adotadas são:

```text
0 -> 1
1 -> 0, 3
2 -> 3, 4
3 -> 1, 2, 4
4 -> 2, 3
```

Iniciando a DFS em `0` e visitando os vizinhos na ordem das listas: descobertas `0, 1, 3, 2, 4`; arestas da árvore `(0,1), (1,3), (3,2), (2,4)`; e aresta de retorno de `4` para `3`.

| Vértice | Pai | `disc` | `low` final |
|---|---:|---:|---:|
| 0 | −1 | 0 | 0 |
| 1 | 0 | 1 | 1 |
| 2 | 3 | 3 | 2 |
| 3 | 1 | 2 | 2 |
| 4 | 2 | 4 | 2 |

Pelo critério `low[w] > disc[v]`, as únicas pontes são `(0,1)` e `(1,3)`. Essa abordagem poderia realizar a DFS em `O(V+E)` e ordenar as `B` pontes em `O(B log B)`, totalizando `O(V+E+B log B)`. **Esse custo se refere à estratégia estudada, não à implementação entregue.**

## Mudança de estratégia: componentes conexas com `CC`

Por orientação do professor, o grupo passou a aplicar diretamente a definição de ponte:

**Uma aresta `e` é ponte quando `ω(G − e) > ω(G)`, em que `ω` representa a quantidade de componentes conexas.**

Em vez de calcular `disc[]` e `low[]`, a solução final conta as componentes do grafo original, ignora temporariamente cada aresta e conta novamente as componentes. Se houver aumento, a aresta testada é uma ponte.

A decisão favoreceu uma explicação diretamente relacionada à classe `CC.java` estudada em aula. A desvantagem é repetir uma DFS para cada aresta.

### Estruturas efetivamente utilizadas

| Classe/estrutura | Função na versão final |
|---|---|
| `Graph` | Guarda `V`, `E` e as listas de adjacência; `addEdge(a,b)` insere os dois sentidos. |
| `CC.marked[]` | Informa se um vértice já foi visitado na contagem atual. |
| `CC.id[]` | Identifica a componente conexa de cada vértice. |
| `CC.size[]` | Guarda o tamanho de cada componente. |
| `CC.count` | Guarda quantas componentes conexas foram identificadas. |
| `CC.dfs(graph,v,a,b)` | Percorre o grafo ignorando temporariamente a aresta `(a,b)` nos dois sentidos. |
| `TreeSet<Long>` | Mantém cada aresta normalizada uma vez e em ordem crescente. |
| `ArrayList<String> pontes` | Guarda as pontes encontradas para produzir a saída. |

`parent[]`, `disc[]`, `low[]` e o contador de descoberta **não estão presentes** na implementação final. As três classes (`Main`, `Graph` e `CC`) ficam no mesmo arquivo `Main.java`, exigência prática da submissão em Java no VJudge.

### Como `CC` conta as componentes

A classe mantém a estrutura essencial do algoritmo de referência: percorre todos os vértices e inicia uma nova DFS apenas quando encontra um vértice ainda não visitado.

```java
for (int v = 0; v < graph.V(); v++) {
    if (!marked[v]) {
        dfs(graph, v, a, b);
        count++;
    }
}
```

A chamada `new CC(graph)` utiliza o construtor sem exclusão lógica de arestas. Já `new CC(graph, a, b)` permite testar a conectividade sem a aresta `(a,b)`.

No interior da DFS, a adaptação principal é:

```java
for (int w : graph.adj(v)) {
    if ((v == a && w == b) ||
        (v == b && w == a)) {
        continue;
    }
    if (!marked[w]) {
        dfs(graph, w, a, b);
    }
}
```

A aresta **não é apagada fisicamente** da lista de adjacência. Ela só é ignorada naquela execução da DFS, nos dois sentidos de um grafo não direcionado.

### Algoritmo efetivamente implementado em `Main`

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

O `TreeSet<Long>` ordena os pares de extremos. A classe `Graph` insere cada aresta uma única vez, apesar de o formato de entrada normalmente listar cada conexão a partir de suas duas extremidades.

## Execução manual da estratégia final

Com o grafo de cinco vértices, a contagem original encontra uma única componente: `ω(G)=1`.

| Aresta ignorada | Componentes após ignorar | Quantidade | Ponte? |
|---|---|---:|:---:|
| `(0,1)` | `{0}` e `{1,2,3,4}` | 2 | **Sim** |
| `(1,3)` | `{0,1}` e `{2,3,4}` | 2 | **Sim** |
| `(2,3)` | `{0,1,2,3,4}` | 1 | Não |
| `(2,4)` | `{0,1,2,3,4}` | 1 | Não |
| `(3,4)` | `{0,1,2,3,4}` | 1 | Não |

Ao ignorar `(0,1)`, a DFS iniciada em `0` alcança somente `{0}`; uma segunda DFS alcança `{1,2,3,4}`. Ao ignorar `(2,3)`, continua existindo o caminho alternativo `3 → 4 → 2`, então o grafo permanece conectado.

Saída do exemplo:

```text
2 critical links
0 - 1
1 - 3
```

As pontes coincidem com o rastreamento da estratégia inicial, mas foram obtidas por um algoritmo diferente.

## Complexidade da estratégia final

Uma contagem de componentes com DFS visita no máximo `V` vértices e percorre `E` arestas, custando `O(V+E)`. O programa realiza **uma contagem inicial e outra para cada uma das `E` arestas**, totalizando `O((E+1)(V+E))`. A construção/ordenação no `TreeSet` acrescenta `O(E log E)`.

Assim, o tempo pode ser descrito por **`O((E+1)(V+E) + E log E)`** e, para grafos com pelo menos uma aresta, simplificado para **`O(E(V+E))`** — a expressão utilizada na apresentação. A memória é **`O(V+E)`**, considerando grafo, vetores de `CC`, conjunto de arestas, pontes e pilha recursiva.

## Validação e conclusão

A versão final com `Graph` e `CC` obteve **Accepted** no VJudge para UVA 796: **Java 8, 620 ms, Remote RunID 31339506, submissão #73379790, em 14/10/2026**. Após a atualização local do arquivo, o grupo compilou o Java e verificou seis casos de teste com saídas correspondentes ao arquivo `dados/saida-esperada.txt`.

O detalhamento dos testes e do código está no [Marco 4](marco-4.md); o comprovante está em [`../evidencias/verificacao_UVA.png`](../evidencias/verificacao_UVA.png).

## Referências

- Materiais da disciplina disponibilizados por Ricardo Carubbi: A2_Tipos_Representação_Computacional, A3_BFS_DFS e A4_Conectividade.
- [Graph — algs4](https://algs4.cs.princeton.edu/41graph/Graph.java.html).
- [DepthFirstPaths — algs4](https://algs4.cs.princeton.edu/41graph/DepthFirstPaths.java.html).
- [CC — algs4](https://algs4.cs.princeton.edu/41graph/CC.java.html).
- [UVA 796 — Critical Links](https://onlinejudge.org/external/7/796.pdf).