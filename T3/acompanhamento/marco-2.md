# T3 — Marco 2: Escolha do algoritmo

**Disciplina:** Resolução de Problemas com Grafos — UNIFOR  
**Professor:** Me. Ricardo Carubbi  
**Grupo:** C  
**Problema:** CSES — Shortest Routes I (1671)  
**Enunciado:** https://cses.fi/problemset/task/1671

## 1. Justificativa do algoritmo escolhido

**Algoritmo escolhido: Dijkstra, com listas de adjacência e fila de prioridade mínima (heap binário).**

O problema pede a distância mínima **da cidade 1 para todas as outras** em um grafo **direcionado e ponderado**, com pesos estritamente positivos (`c ≥ 1`). Essas características satisfazem a condição central de Dijkstra: **ausência de pesos negativos**. O material do professor explica que Dijkstra escolhe o vértice ainda não consolidado com menor `distTo[]` e relaxa todos os arcos que partem desse vértice (**A9, pp. 20–22**).

### Comparação com as alternativas do enunciado do marco

| Algoritmo | Objetivo | Serve para este problema? |
|---|---|---|
| **Dijkstra** | Menores caminhos a partir de uma origem em grafos com pesos não negativos | **Sim** |
| Kruskal | Árvore geradora mínima | Não: resolve outra função objetivo |
| Prim | Árvore geradora mínima | Não: resolve outra função objetivo |
| Ford–Fulkerson | Fluxo máximo em redes com capacidades | Não: não há capacidades nem maximização de fluxo |
| Edmonds–Karp | Fluxo máximo, via caminhos aumentantes | Não: não há fluxo a maximizar |

**BFS** não é adequada para calcular a menor soma de pesos quando as arestas têm custos diferentes. **DFS** percorre vértices, mas não garante encontrar diretamente a rota de menor peso. Os materiais **A3 (buscas)** e **A9 (relaxamento e Dijkstra)** distinguem essas finalidades.

### Estruturas previstas a partir do A9

- `DirectedEdge`: arco com origem, destino e peso (**A9, pp. 6–7**).
- `EdgeWeightedDigraph`: listas de arcos de saída de cada vértice (**A9, pp. 8–10**).
- `distTo[v]`: melhor distância conhecida até `v` (**A9, pp. 11–12**).
- `edgeTo[v]`: última aresta do caminho, caso queiramos reconstruir as rotas (**A9, pp. 12–13**). Para a saída do CSES, basta imprimir distâncias.
- Fila de prioridade mínima: seleciona o próximo vértice com menor distância; o **A9, pp. 23–24**, mostra `IndexMinPQ` na implementação de referência e compara alternativas de heap.

**Adaptação prevista para Java:** usar `long` em distâncias e pesos para evitar estouro de `int`. O PDF exemplifica `double` em `DirectedEdge` por abranger pesos reais; no CSES, os pesos são inteiros.

## 2. Representação da instância pequena

Usaremos o **exemplo oficial do CSES**:

```text
3 4
1 2 6
1 3 2
3 2 3
1 3 4
```

- Vértices: `V = {1, 2, 3}`.
- Arcos ponderados: `1 → 2 (6)`, `1 → 3 (2)`, `3 → 2 (3)`, `1 → 3 (4)`.
- Existem **dois voos distintos de 1 para 3**, um com peso `2` e outro com peso `4`. Os dois arcos devem ser preservados na modelagem; não é correto transformar o exemplo em um grafo simples descartando um voo.

### Diagrama da instância

```mermaid
flowchart LR
    A((1)) -->|6| B((2))
    A -->|2| C((3))
    A -->|4| C
    C -->|3| B
```

### Lista de adjacência ponderada

```text
1 -> (2,6), (3,2), (3,4)
2 -> (sem arcos de saída)
3 -> (2,3)
```

A representação acompanha a ideia de **lista de adjacência** do **A2, pp. 13–14**, adaptada à direção e aos pesos conforme a classe `EdgeWeightedDigraph` do **A9, pp. 8–10**.

## 3. Validação da entrada e da saída esperada

Partimos de `s = 1`. Inicialmente, `distTo[1] = 0` e as demais distâncias são tratadas como infinitas. O relaxamento testa se `distTo[w] > distTo[v] + peso(v,w)` e, em caso positivo, substitui pelo valor menor (**A9, pp. 14–16**).

| Etapa | Distância até 1 | Distância até 2 | Distância até 3 | Explicação |
|---|---:|---:|---:|---|
| Inicial | 0 | ∞ | ∞ | Origem 1 |
| Relaxar arcos que saem de 1 | 0 | 6 | 2 | O arco 1→3 de peso 2 é melhor que o de peso 4 |
| Processar 3 (distância 2) | 0 | **5** | 2 | 1→3→2 custa 2+3=5, melhor que 6 |
| Final | **0** | **5** | **2** | Não há melhorias pendentes |

**Saída esperada:**

```text
0 5 2
```

**Justificativa:** `distTo[1] = 0`; para a cidade 2, a rota `1 → 3 → 2` custa `5`, menor que o voo direto de custo `6`; para a cidade 3, o voo de custo `2` é o melhor. A saída corresponde exatamente ao exemplo do enunciado do CSES.

## 4. Complexidade de pior caso: tempo e espaço

Sejam `V = n` as cidades e `E = m` os voos.

**Tempo — `O((V + E) log V)`:**

- Construir listas de adjacência requer `O(V + E)`.
- Dijkstra analisa os arcos para relaxamento e mantém uma fila de prioridade mínima.
- Com **heap binário**, inserir/atualizar prioridades e retirar o menor elemento envolve custo logarítmico.
- A complexidade de pior caso é **`O((V + E) log V)`**, como consta na tabela-resumo do **A9, seção 1.27, p. 39**. Como todos os vértices são alcançáveis desde 1, também é comum escrever `O(E log V)` nessa situação.

**Espaço — `O(V + E)` no total:**

- Listas de adjacência e arcos armazenados: `O(V + E)`.
- Vetor `distTo[]`, informações auxiliares e fila de prioridade indexada: `O(V)` extra na implementação do **A9, p. 39**.
- Portanto, **memória total incluindo o grafo = `O(V + E)`**. Se utilizarmos, futuramente, `PriorityQueue` padrão do Java com inserções duplicadas e descarte de entradas desatualizadas, a fila poderá usar `O(E)` posições, mas a memória total continuará `O(V + E)`.

**Por que esse custo é adequado?** Os limites `n ≤ 100.000` e `m ≤ 200.000` tornam uma matriz de adjacência `O(V²)` pouco apropriada. Listas de adjacência e heap binário aproveitam melhor o caráter relativamente esparso da entrada. O material **A9, seção 1.18, p. 27** destaca o desempenho do heap binário em grafos esparsos.

## 5. Conclusão do Marco 2

Dijkstra foi escolhido por resolver **caminhos mínimos de fonte única** em grafos direcionados com **pesos não negativos**, exatamente as características de Shortest Routes I. A instância do enunciado foi modelada com quatro arcos, incluindo voos paralelos, e a saída `0 5 2` foi validada manualmente por relaxamento. A análise de pior caso justifica o uso de listas de adjacência e fila de prioridade: **tempo `O((V+E) log V)` e memória total `O(V+E)`**.

Este marco **documenta a escolha, o exemplo e a complexidade prevista**. A implementação Java, os testes automatizados e a submissão ficam para os marcos posteriores.

## Referências utilizadas

- Ricardo Carubbi, **A1_Conceitos_Iniciais.pdf**, p. 11: aplicação de voos com Dijkstra.
- Ricardo Carubbi, **A2_Tipos_Representação_Computacional_.pdf**, pp. 13–14, 17 e 23: listas de adjacência e dígrafos ponderados.
- Ricardo Carubbi, **A3_BFS_DFS.pdf**, pp. 2, 5 e 24–26: objetivos de DFS/BFS.
- Ricardo Carubbi, **A9_Caminhos_Custo_Mínimo.pdf**, pp. 5–16, 20–24, 27 e 39: fonte única, classes de referência, relaxamento, Dijkstra e complexidade.
- **CSES Problem Set — Shortest Routes I**, https://cses.fi/problemset/task/1671: enunciado, exemplo e limites do problema.
