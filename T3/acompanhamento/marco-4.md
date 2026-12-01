# Marco 4 — Adaptação e integração

**Problema:** CSES Shortest Routes I (1671) — Grupo C  
**Linguagem:** Java (um único arquivo `src/Main.java`)  
**Origem do algoritmo:** Sedgewick e Wayne, *Algorithms, 4th Edition*, biblioteca algs4: https://github.com/kevin-wayne/algs4

## 1. Implementação adaptada da algs4

O arquivo `src/Main.java` reúne quatro classes **internas** para compilar e executar sem bibliotecas adicionais:

| Classe | Base na algs4 | Responsabilidade |
|---|---|---|
| `DirectedEdge` | `DirectedEdge.java` | Representa uma aresta dirigida e ponderada (`from`, `to`, `weight`) |
| `EdgeWeightedDigraph` | `EdgeWeightedDigraph.java` | Representa o grafo em listas de adjacência e permite adicionar/consultar arestas |
| `DijkstraSP` | `DijkstraSP.java` | Guarda `distTo[]` e `edgeTo[]`, extrai o próximo vértice e relaxa suas arestas |
| `Main` | Adaptação para CSES | Lê as entradas, monta o grafo, executa o algoritmo e imprime as distâncias |

O código não cria uma classe chamada `Graph`, pois **`EdgeWeightedDigraph` cumpre essa função**; o grafo está representado em memória, não desenhado nem impresso na saída padrão.

## 2. Alterações e justificativas

1. **Pesos e distâncias `long`** em lugar de `double`, porque o problema exige resultados inteiros exatos e somas que podem ultrapassar `int`.
2. **Listas de adjacência com `ArrayList`**, no lugar da classe `Bag`, preservando a representação utilizada na algs4 e reduzindo dependências.
3. **`PriorityQueue` do Java**, no lugar da `IndexMinPQ`: quando `distTo[w]` melhora, inserimos novo par `(distância, vértice)` e ignoramos pares antigos ao removê-los. Isso substitui `decreaseKey()` sem alterar a regra de relaxamento.
4. **`edgeTo[]` preservado** para relacionar o código ao rastreamento do Marco 3; `pathTo()` e `Stack` não são necessários porque o CSES solicita somente as distâncias.
5. **Numeração adaptada**: as cidades 1..n passam a índices internos 0..n−1; a origem é a cidade 1 (índice 0).
6. **Entrada/saída do juiz** por `System.in`/`System.out`: não usamos `In`, `StdIn` nem `StdOut`, e não imprimimos mensagens de depuração ou o desenho do grafo.
7. **Arquivo único e independente**: as classes ficam dentro de `Main.java` para permitir submissão direta ao CSES. Não é necessário `algs4.jar`.

Trata-se de **adaptação simplificada** da estrutura da algs4, não reprodução textual integral dos arquivos originais. A lógica central do Dijkstra permanece: `distTo`, `edgeTo`, extração do menor custo e `relax()`.

## 3. Rastreamento correspondente ao Marco 3

Para o exemplo de entrada:

```text
3 4
1 2 6
1 3 2
3 2 3
1 3 4
```

A lista de adjacência, em rótulos das cidades, representa:

- Cidade 1: 1→2 (6); 1→3 (2); 1→3 (4)
- Cidade 2: nenhuma aresta de saída
- Cidade 3: 3→2 (3)

Estado inicial de `distTo`: `[0, ∞, ∞]`. Após relaxar as arestas que saem da cidade 1, as distâncias ficam `[0, 6, 2]`. Ao processar a cidade 3, relaxar 3→2 produz `2 + 3 = 5`, menor que 6. O resultado é `[0, 5, 2]`.

**Observação:** a ordem real de inspeção das arestas não precisa coincidir com a ordem em que aparecem na entrada. Ela não altera as distâncias mínimas finais.

## 4. Execução reproduzível

**Requisito:** JDK 8 ou superior. Execute a partir da pasta `T3` do repositório.

No **PowerShell** do Windows:

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -encoding UTF-8 -d build src/Main.java
Get-Content dados/exemplo.in | java -cp build Main
```

Saída esperada:

```text
0 5 2
```

Para executar no terminal Linux/macOS:

```bash
mkdir -p build
javac -encoding UTF-8 -d build src/Main.java
java -cp build Main < dados/exemplo.in
```

**Testes locais efetuados:** exemplo oficial, vértice único, pesos grandes e 100 grafos aleatórios comparados com Bellman-Ford independente. Os testes locais passaram. **Accepted oficial no CSES ainda não verificado**.

## 5. Complexidade

- **Tempo:** `O((V + E) log(V + E))` nesta versão com `PriorityQueue` e possíveis entradas duplicadas. A implementação algs4 original, com `IndexMinPQ` e `decreaseKey`, tem análise usual `O((V + E) log V)`.
- **Espaço:** `O(V + E)` para as listas de adjacência, vetores e fila.

## 6. Dependências diretas e referências

A implementação entregue importa somente `java.io.*` e `java.util.*`, que fazem parte do JDK. Não há dependências externas. As estruturas originais consultadas são `DijkstraSP.java`, `DirectedEdge.java`, `EdgeWeightedDigraph.java` e `IndexMinPQ.java` do repositório algs4. `Bag.java` e `Stack.java` foram substituídas ou tornaram-se desnecessárias pelas adaptações descritas.

**Licença e atribuição:** implementação adaptada a partir do material de Sedgewick e Wayne; consultar as condições da licença do projeto original para redistribuição.

## 7. Situação da entrega

- [x] Adaptação e integração do Dijkstra da algs4 em Java
- [x] Justificativa das alterações
- [x] Dependências diretas resolvidas dentro do JDK
- [x] Execução reproduzível documentada
- [ ] Submissão e evidência de Accepted no CSES
- [ ] Publicação destes arquivos no GitHub
