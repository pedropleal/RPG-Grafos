# T3 — Marco 1: Formulação do problema

**Disciplina:** Resolução de Problemas com Grafos — UNIFOR  
**Professor:** Me. Ricardo Carubbi  
**Grupo:** C  
**Problema:** CSES — Shortest Routes I (1671)  
**Enunciado:** https://cses.fi/problemset/task/1671

## 1. Resumo do problema em linguagem própria

Uma companhia possui uma rede com `n` cidades e `m` voos. Cada voo parte de uma cidade, chega a outra e possui uma distância associada. Os voos têm **sentido único**: existir um voo de `a` para `b` não implica existir um de `b` para `a`.

Devemos encontrar, partindo da **cidade 1 (Syrjälä)**, a menor distância total até **cada cidade da rede**. Podemos utilizar voos intermediários quando a soma das distâncias for menor que a de um voo direto. O problema garante que todas as cidades são alcançáveis a partir da cidade 1.

Essa situação corresponde à aplicação de rotas aéreas discutida no material **A1 — Conceitos Iniciais, p. 11**, e à variação de caminhos mínimos de **fonte única** descrita no **A9 — Caminhos de Custo Mínimo, p. 5**.

## 2. Entrada, saída, objetivo e restrições

### Entrada

- Primeira linha: inteiros `n` (cidades) e `m` (voos).
- Próximas `m` linhas: três inteiros `a b c`, representando um **arco dirigido** `a → b` de peso `c`.
- Cidades identificadas de `1` a `n`, com origem fixa `s = 1`.

### Saída

Imprimir `n` números inteiros, em uma única linha: as distâncias mínimas da cidade `1` até as cidades `1, 2, ..., n`, nessa ordem. A distância de `1` para ela mesma é `0`.

### Objetivo

Minimizar a **soma dos pesos** dos arcos de cada caminho da origem `1` até o destino considerado. Não se busca necessariamente o caminho com menos voos; o critério é o menor custo total.

### Restrições do CSES

| Parâmetro | Restrição |
|---|---|
| Quantidade de cidades | `1 ≤ n ≤ 10^5` |
| Quantidade de voos | `1 ≤ m ≤ 2 × 10^5` |
| Extremos de um voo | `1 ≤ a,b ≤ n` |
| Distância de cada voo | `1 ≤ c ≤ 10^9` |
| Alcançabilidade | Toda cidade é alcançável a partir da cidade 1 |

Os pesos são **estritamente positivos**. Os limites elevados de `n` e `m` favorecem uma representação compacta, por listas de adjacência. A solução Java deverá armazenar distâncias em `long`, porque uma soma ao longo de um caminho pode exceder o limite de `int`.

## 3. Vértices, arestas, direção, pesos e capacidades

Modelamos a rede por um **dígrafo ponderado** `G = (V, E, w)`, em que:

- `V = {1, 2, ..., n}`: conjunto de vértices, cada um correspondendo a uma cidade.
- `E`: conjunto de arcos dirigidos `a → b`, cada um correspondendo a um voo de `a` para `b`.
- `w(e) = c`: peso do arco, correspondente à distância daquele voo.
- `s = 1`: vértice de origem fixo.
- **Direção:** importa, pois os voos são de mão única.
- **Capacidades:** não há capacidades no enunciado; não se trata de fluxo em redes.

A definição de dígrafo e de caminho direcionado aparece no **A2, p. 17**, e a de grafo direcionado e ponderado no **A2, p. 23**. O material **A9, pp. 6–10**, apresenta as classes de referência `DirectedEdge` e `EdgeWeightedDigraph` para representar essas informações.

### Formulação matemática

Para cada destino `v ∈ V`, desejamos determinar

`dist(1, v) = min { Σ w(e) : P é um caminho dirigido de 1 até v }`.

A soma considera as arestas efetivamente percorridas no caminho `P`. Como os pesos são positivos e os destinos são alcançáveis, as distâncias mínimas são bem definidas.

## 4. Família preliminar do problema

**Família: caminhos mínimos (Shortest Paths), variante de fonte única (single-source shortest paths).**

- **Não é árvore geradora mínima (AGM):** Kruskal e Prim procuram conectar os vértices minimizando o peso total de uma árvore, e não as distâncias desde uma origem fixa.
- **Não é fluxo máximo:** Ford–Fulkerson/Edmonds–Karp dependem de capacidades e buscam maximizar fluxo entre origem e destino.
- **É caminho mínimo:** precisamos calcular um custo mínimo de `s = 1` para todos os destinos. Essa classificação corresponde às variações apresentadas no **A9, p. 5**.

**Conclusão do Marco 1:** o CSES Shortest Routes I é um problema de caminhos mínimos com **uma única origem**, em um **dígrafo ponderado com pesos positivos**, cuja resposta contém uma distância mínima para cada vértice.

## Referências utilizadas

- Ricardo Carubbi, **A1_Conceitos_Iniciais.pdf**, pp. 11 e 13: aplicação de voos e definição de grafo.
- Ricardo Carubbi, **A2_Tipos_Representação_Computacional_.pdf**, pp. 17, 21–23: dígrafos, caminhos dirigidos, grafos ponderados e representação.
- Ricardo Carubbi, **A9_Caminhos_Custo_Mínimo.pdf**, pp. 2, 5–10: caminhos mínimos, fonte única e dígrafos ponderados.
- **CSES Problem Set — Shortest Routes I**, https://cses.fi/problemset/task/1671: dados específicos e limites do desafio.
