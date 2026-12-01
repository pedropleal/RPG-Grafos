# Marco 3 — Rastreamento manual do Dijkstra

**Disciplina:** Resolução de Problemas com Grafos — UNIFOR  
**Grupo C:** CSES Shortest Routes I (1671)  
**Integrantes:** Pedro Pinheiro Barros Leal e Emmanuel Rosendo Parente Dias  
**Referência principal:** material A9 — Caminhos de Custo Mínimo, do professor Ricardo Carubbi; demonstração em vídeo `dijkstra.mov`.

## 1. Instância escolhida e modelagem

Utilizamos o exemplo oficial do problema, com **3 vértices** e **4 arestas dirigidas**. A origem é o vértice **1**.

**Entrada:**

```text
3 4
1 2 6
1 3 2
3 2 3
1 3 4
```

**Arestas do grafo:** `1 → 2 (6)`, `1 → 3 (2)`, `3 → 2 (3)` e `1 → 3 (4)`.

> As duas arestas `1 → 3` são distintas, embora tenham o mesmo par origem/destino. No rastreamento, ambas são examinadas; a de custo 4 não melhora o caminho de custo 2.

```mermaid
flowchart LR
  A((1)) -- "6" --> B((2))
  A -- "2" --> C((3))
  A -- "4" --> C
  C -- "3" --> B
```

Lista de adjacência conceitual:

| Vértice | Arestas de saída |
|---|---|
| 1 | `1→2 (6)`, `1→3 (2)`, `1→3 (4)` |
| 2 | Nenhuma |
| 3 | `3→2 (3)` |

A **ordem de exame das arestas de saída** usada abaixo é a ordem apresentada nessa tabela para facilitar a anotação manual. A biblioteca `algs4` pode percorrê-las em outra ordem, conforme a estrutura de adjacência; isso altera alguns estados intermediários, **não** o resultado final.

## 2. Estruturas da algs4 e estados iniciais

- **`EdgeWeightedDigraph`**: representa o grafo dirigido ponderado por listas de adjacência.
- **`DirectedEdge`**: representa uma aresta `from() → to()` com peso `weight()`.
- **`distTo[v]`**: menor distância **conhecida até o momento** da origem 1 ao vértice `v`.
- **`edgeTo[v]`**: última aresta do melhor caminho conhecido até `v` (ou `null` se não houver).
- **`IndexMinPQ`**: fila de prioridade indexada que escolhe o vértice pendente com menor `distTo`.

**Estado inicial:**

| v | `distTo[v]` | `edgeTo[v]` |
|---|---:|---|
| 1 | **0** | — |
| 2 | ∞ | — |
| 3 | ∞ | — |

**Fila:** `[(1, 0)]`. Apenas o vértice de origem está inserido inicialmente.

**Convenção de anotação:** `[(v, d)]` significa vértice `v` com prioridade/distância `d`. A tabela lista os itens da fila em ordem crescente de prioridade para facilitar a leitura; não é o arranjo interno literal do heap.

## 3. Rastreamento manual — atualização a cada operação

A operação de **relaxamento da aresta `v → w` de peso `c`** verifica se `distTo[v] + c < distTo[w]`. Se for verdadeiro, atualiza **ambos** `distTo[w]` e `edgeTo[w]`, além da prioridade na fila.

| Etapa | Operação e justificativa | `distTo[1]` | `distTo[2]` | `distTo[3]` | Mudança em `edgeTo` | Fila após a operação |
|---|---|---:|---:|---:|---|---|
| 0 | Inicialização | 0 | ∞ | ∞ | Nenhuma | `[(1,0)]` |
| 1 | Retirar o vértice 1 (menor prioridade = 0) | 0 | ∞ | ∞ | Nenhuma | `[]` |
| 2 | Relaxar `1→2 (6)`: `0+6=6 < ∞` | 0 | **6** | ∞ | `edgeTo[2] = 1→2 (6)` | `[(2,6)]` |
| 3 | Relaxar `1→3 (2)`: `0+2=2 < ∞` | 0 | 6 | **2** | `edgeTo[3] = 1→3 (2)` | `[(3,2),(2,6)]` |
| 4 | Examinar `1→3 (4)`: `0+4=4`, que **não é menor** que 2 | 0 | 6 | 2 | Nenhuma | `[(3,2),(2,6)]` |
| 5 | Retirar o vértice **3**, pois 2 é a menor prioridade pendente | 0 | 6 | 2 | Nenhuma | `[(2,6)]` |
| 6 | Relaxar `3→2 (3)`: `2+3=5 < 6` | 0 | **5** | 2 | **`edgeTo[2] = 3→2 (3)`** | `[(2,5)]` |
| 7 | Retirar o vértice 2; não possui arestas de saída | 0 | 5 | 2 | Nenhuma | `[]` |

**Ordem de retirada de vértices da fila:** **1 → 3 → 2**. O algoritmo termina quando a fila fica vazia.

### Estados completos para reproduzir na folha

**Após examinar todas as arestas do vértice 1:**

| v | `distTo[v]` | `edgeTo[v]` |
|---|---:|---|
| 1 | 0 | — |
| 2 | 6 | `1→2 (6)` |
| 3 | 2 | `1→3 (2)` |

**Após processar o vértice 3:**

| v | `distTo[v]` | `edgeTo[v]` |
|---|---:|---|
| 1 | 0 | — |
| 2 | **5** | **`3→2 (3)`** |
| 3 | 2 | `1→3 (2)` |

A tabela permanece igual após processar o vértice 2. Observe que o vetor `edgeTo` armazena **somente a última aresta**, e não o caminho inteiro.

## 4. Justificativa das decisões e do resultado

1. A origem é 1; portanto `distTo[1] = 0` e os demais valores são inicialmente infinitos.
2. Ao relaxar as arestas de 1, obtemos os custos 6 para chegar ao vértice 2 e 2 para chegar ao vértice 3. O voo paralelo `1→3 (4)` não melhora o custo 2.
3. A fila de prioridade escolhe **3 antes de 2** porque `distTo[3] = 2 < distTo[2] = 6`; **não** se escolhe pela ordem dos números dos vértices.
4. Ao relaxar `3→2 (3)`, encontramos um caminho até o vértice 2 com custo `2+3=5`, melhor que o custo direto 6. Atualizamos `distTo[2]` de 6 para 5 e `edgeTo[2]` de `1→2` para `3→2`.
5. O vértice 2 não possui arestas de saída e a fila fica vazia.

**Caminhos mínimos obtidos:**

| Destino | Caminho | Custo |
|---|---|---:|
| 1 | `1` | 0 |
| 2 | `1 → 3 → 2` | `2 + 3 = 5` |
| 3 | `1 → 3` (peso 2) | 2 |

**Saída esperada do CSES:**

```text
0 5 2
```

A escolha de Dijkstra é correta porque **todos os pesos são positivos**. Quando um vértice com menor distância é removido da fila, seu custo já é mínimo, dadas essas condições.

## 5. Etapa individual no código de referência algs4

**Etapa escolhida para explicação oral: relaxamento da aresta `3→2 (3)`.**

O material A9 apresenta os conceitos e o código de Dijkstra em Java usando `DirectedEdge`, `distTo[]`, `edgeTo[]` e `IndexMinPQ`. O trecho a seguir **reproduz a lógica essencial** do método de relaxamento, em forma simplificada para estudo:

```java
private void relax(DirectedEdge e) {
    int v = e.from();
    int w = e.to();

    if (distTo[w] > distTo[v] + e.weight()) {
        distTo[w] = distTo[v] + e.weight();
        edgeTo[w] = e;

        if (pq.contains(w)) pq.decreaseKey(w, distTo[w]);
        else pq.insert(w, distTo[w]);
    }
}
```

**Explicação individual desta etapa:**

- `v = 3`, `w = 2`, `e.weight() = 3`.
- Antes do relaxamento: `distTo[3] = 2`, `distTo[2] = 6`.
- A condição é `6 > 2+3`, isto é, `6 > 5`: **verdadeira**.
- Atualizar `distTo[2] = 5` e `edgeTo[2] = 3→2 (3)`.
- O vértice 2 já está na fila, então `pq.decreaseKey(2, 5)` diminui sua prioridade de 6 para 5.

**Observação de implementação:** os exemplos da `algs4` usam identificadores de vértices de `0` a `V−1` e distâncias em `double`. Nossa explicação mantém os rótulos **1, 2 e 3** do enunciado do CSES. Na futura solução Java do problema, podemos usar indexação 1-based com arrays de tamanho `n+1` e **`long`** para os custos inteiros.

## 6. Referências

- Material do professor **A9 — Caminhos de Custo Mínimo**: relaxamento de aresta, condições de otimalidade, algoritmo Dijkstra e fila de prioridade indexada (seções 1.11 a 1.18).
- Vídeo demonstrativo do professor: **`dijkstra.mov`**, disponibilizado no Google Drive, utilizado como referência para o formato do rastreamento com `distTo[]` e `edgeTo[]`.
- CSES — **Shortest Routes I**, https://cses.fi/problemset/task/1671.

> **Registro de evidência:** este documento descreve um rastreamento manual reproduzível. Uma fotografia da folha preenchida pode ser adicionada posteriormente a `T3/evidencias/` se exigida pelo professor. Não é evidência de `Accepted` do código.
