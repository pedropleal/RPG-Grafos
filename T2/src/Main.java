import java.util.*;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (sc.hasNextInt()) {
            int n = sc.nextInt();

            Graph graph = new Graph(n);
            TreeSet<Long> arestas = new TreeSet<>();

            // Leitura do grafo no formato UVA 796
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

                    long chave = ((long) a << 32)
                               | (b & 0xffffffffL);

                    if (arestas.add(chave)) {
                        graph.addEdge(a, b);
                    }
                }
            }

            // Conta componentes antes de ignorar arestas
            CC original = new CC(graph);
            int componentesOriginais = original.count();

            ArrayList<String> pontes = new ArrayList<>();

            // Testa cada aresta
            for (long chave : arestas) {
                int a = (int) (chave >>> 32);
                int b = (int) chave;

                // CC adaptado: ignora temporariamente (a,b)
                CC teste = new CC(graph, a, b);

                if (teste.count() > componentesOriginais) {
                    pontes.add(a + " - " + b);
                }
            }

            System.out.println(pontes.size() + " critical links");

            for (String ponte : pontes) {
                System.out.println(ponte);
            }

            System.out.println();
        }

        sc.close();
    }
}

// Representacao do grafo por lista de adjacencia
class Graph {

    private final int V;
    private int E;
    private final ArrayList<Integer>[] adj;

    @SuppressWarnings("unchecked")
    public Graph(int V) {
        this.V = V;
        this.E = 0;

        adj = (ArrayList<Integer>[]) new ArrayList[V];

        for (int v = 0; v < V; v++) {
            adj[v] = new ArrayList<>();
        }
    }

    public int V() {
        return V;
    }

    public int E() {
        return E;
    }

    public void addEdge(int v, int w) {
        adj[v].add(w);
        adj[w].add(v);
        E++;
    }

    public Iterable<Integer> adj(int v) {
        return adj[v];
    }
}

// Classe CC adaptada do algs4
class CC {

    private boolean[] marked;
    private int[] id;
    private int[] size;
    private int count;

    // Construtor original: sem ignorar nenhuma aresta
    public CC(Graph graph) {
        this(graph, -1, -1);
    }

    // Adaptacao: recebe a aresta a ser ignorada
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

    // DFS original adaptada para ignorar uma aresta
    private void dfs(Graph graph, int v, int a, int b) {
        marked[v] = true;
        id[v] = count;
        size[count]++;

        for (int w : graph.adj(v)) {

            // Ignora a aresta nos dois sentidos
            if ((v == a && w == b) ||
                (v == b && w == a)) {
                continue;
            }

            if (!marked[w]) {
                dfs(graph, w, a, b);
            }
        }
    }

    public int count() {
        return count;
    }

    public int id(int v) {
        return id[v];
    }

    public int size(int v) {
        return size[id[v]];
    }

    public boolean connected(int v, int w) {
        return id[v] == id[w];
    }
}