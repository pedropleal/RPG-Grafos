# T3 — CSES Shortest Routes I

## Identificação

**Disciplina:** Resolução de Problemas com Grafos — UNIFOR  
**Professor:** Ricardo Carubbi  
**Grupo:** C  
**Problema:** Shortest Routes I — CSES 1671  
**Linguagem escolhida:** Java 8

**Integrantes:**
- Pedro Pinheiro Barros Leal
- Emmanuel Rosendo Parente Dias

## Problema

Encontrar a menor distância da cidade 1 até todas as demais cidades de uma rede de voos direcionados e ponderados.

**Enunciado oficial:** https://cses.fi/problemset/task/1671

## Modelagem

O problema é representado por um grafo direcionado e ponderado:

- **Vértices:** cidades numeradas de 1 até n.
- **Arestas:** voos unidirecionais entre cidades.
- **Pesos:** distâncias positivas de cada voo.
- **Origem:** cidade 1.
- **Objetivo:** calcular a menor soma de pesos até cada vértice.

## Algoritmo escolhido

**Dijkstra**, pois todos os pesos são positivos e precisamos calcular caminhos mínimos a partir de uma única origem.

A implementação prevista utilizará listas de adjacência e uma fila de prioridade.

**Complexidade prevista:**
- Tempo: O((V + E) log V)
- Espaço: O(V + E)

## Acompanhamento

- [Marco 1 — Formulação](acompanhamento/marco-1.md)
- [Marco 2 — Escolha do algoritmo](acompanhamento/marco-2.md)

**Situação:** Marcos 1 e 2 documentados. Implementação Java, testes finais e evidência de Accepted pendentes.

## Referências

Materiais didáticos do professor Ricardo Carubbi:

- A1 — Conceitos Iniciais
- A2 — Tipos e Representação Computacional
- A3 — BFS e DFS
- A9 — Caminhos de Custo Mínimo

Referência do algoritmo: Sedgewick e Wayne, *Algorithms*.