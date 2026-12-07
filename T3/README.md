# T3 — CSES Shortest Routes I

**Disciplina:** Resolução de Problemas com Grafos — UNIFOR  
**Professor:** Ricardo Carubbi  
**Grupo:** C  
**Integrantes:** Pedro Pinheiro Barros Leal e Emmanuel Rosendo Parente Dias  
**Problema:** [Shortest Routes I — CSES 1671](https://cses.fi/problemset/task/1671)

## Contexto e modelagem

Calcular as menores distâncias da cidade 1 até todas as cidades usando voos com distâncias positivas.

- Grafo **direcionado e ponderado**: cidades são vértices, voos são arestas com pesos.
- Representação: **listas de adjacência**, na classe `EdgeWeightedDigraph`.
- Arestas: `DirectedEdge` guarda origem, destino e peso, inclusive arestas paralelas.
- Algoritmo: **Dijkstra**, adaptado da biblioteca algs4 (`DijkstraSP`).

### Grafo do exemplo oficial

```text
Cidade 1: -> 2 (peso 6) -> 3 (peso 2) -> 3 (peso 4)
Cidade 2: sem saidas
Cidade 3: -> 2 (peso 3)
```

Caminho mais curto até a cidade 2: `1 -> 3 -> 2`, custo `2 + 3 = 5`.

## Arquivos

- [`src/Main.java`](src/Main.java): código único com `DirectedEdge`, `EdgeWeightedDigraph`, `DijkstraSP` e `Main`.
- [`dados/exemplo.in`](dados/exemplo.in): entrada do exemplo oficial.
- [`acompanhamento/marco-1.md`](acompanhamento/marco-1.md): formulação.
- [`acompanhamento/marco-2.md`](acompanhamento/marco-2.md): escolha do algoritmo.
- [`acompanhamento/marco-3.md`](acompanhamento/marco-3.md): rastreio manual.
- [`acompanhamento/marco-4.md`](acompanhamento/marco-4.md): adaptação, execução e complexidade.

## Execução (PowerShell, dentro de `T3`)

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -encoding UTF-8 -d build src/Main.java
Get-Content dados/exemplo.in | java -cp build Main
```

Saída do CSES: `0 5 2`.

**Mostrar o grafo na apresentação**, sem modificar a resposta aceita pelo juiz:

```powershell
Get-Content dados/exemplo.in | java -cp build Main --mostrar-grafo
```

A opção `--mostrar-grafo` escreve as listas de adjacência em `System.err`. A resposta oficial continua em `System.out`. **Não use o modo de demonstração na submissão ao CSES.** O desenho com setas e pesos está na apresentação.

## Rastreio manual

| Etapa | distTo (cidades 1, 2, 3) |
|---|---|
| Inicialização | `[0, ∞, ∞]` |
| Relaxar arestas da cidade 1 | `[0, 6, 2]` |
| Processar cidade 3 (`2 + 3 < 6`) | `[0, 5, 2]` |

## Complexidade

- **Tempo:** `O((V + E) log(V + E))`, pela fila com possíveis entradas duplicadas. Sob o limite de arestas de um grafo com `V` vértices, pode-se também escrever `O((V + E) log V)`.
- **Espaço:** `O(V + E)`, para listas, vetores e fila. A impressão opcional visita `O(V + E)` elementos.

## Origem e adaptações

Base: biblioteca [algs4 de Sedgewick e Wayne](https://github.com/kevin-wayne/algs4), em especial `DijkstraSP`, `DirectedEdge` e `EdgeWeightedDigraph`. Mudanças: `long` em vez de `double`, `ArrayList` em vez de `Bag`, `PriorityQueue` em vez de `IndexMinPQ` (entrada nova e descarte de antigas), entrada e saída padrão e remoção da reconstrução dos caminhos com `Stack`.

**Situação:** implementação e testes locais concluídos; a evidência de **Accepted** oficial no CSES deve ser adicionada após a submissão, caso ainda esteja pendente.
