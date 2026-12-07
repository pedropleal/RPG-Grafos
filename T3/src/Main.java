import java.io.*;
import java.util.*;

public class Main {
    static class DirectedEdge {
        final int v, w;
        final long weight;
        DirectedEdge(int v, int w, long weight) {
            this.v = v;
            this.w = w;
            this.weight = weight;
        }
        int from() { return v; }
        int to() { return w; }
        long weight() { return weight; }
    }
    
    static class EdgeWeightedDigraph {
        final List<DirectedEdge>[] adj;
        EdgeWeightedDigraph(int n) {
            adj = (List<DirectedEdge>[]) new ArrayList[n];
            for (int v = 0; v < n; v++) adj[v] = new ArrayList<>();
        }
        int V() { return adj.length; }

        // Mostra a representacao real do grafo (numeracao 1..n).
        // Escreve no canal de diagnostico: nao altera a saida do CSES.
        void mostrarGrafo() {
            System.err.println("GRAFO - LISTAS DE ADJACENCIA");
            for (int v = 0; v < V(); v++) {
                StringBuilder linha = new StringBuilder("Cidade " + (v + 1) + ":");
                if (adj[v].isEmpty()) linha.append(" sem saidas");
                for (DirectedEdge e : adj[v]) {
                    linha.append(" -> ").append(e.to() + 1)
                         .append(" (peso ").append(e.weight()).append(")");
                }
                System.err.println(linha);
            }
        }

        void addEdge(DirectedEdge e) { adj[e.from()].add(e); }
        Iterable<DirectedEdge> adj(int v) { return adj[v]; }
    }

    static class DijkstraSP {
        final long[] distTo;
        final DirectedEdge[] edgeTo;
        final PriorityQueue<long[]> pq = new PriorityQueue<>(Comparator.comparingLong(a -> a[0]));

        DijkstraSP(EdgeWeightedDigraph g, int s) {
            distTo = new long[g.V()];
            edgeTo = new DirectedEdge[g.V()];
            Arrays.fill(distTo, Long.MAX_VALUE);
            distTo[s] = 0;
            pq.add(new long[]{0, s});
            while (!pq.isEmpty()) {
                long[] current = pq.poll();
                int v = (int) current[1];
                if (current[0] != distTo[v]) continue; // entrada antiga da fila
                for (DirectedEdge e : g.adj(v)) relax(e);
            }
        }

        private void relax(DirectedEdge e) {
            int v = e.from(), w = e.to();
            long candidate = distTo[v] + e.weight();
            if (candidate < distTo[w]) {
                distTo[w] = candidate;
                edgeTo[w] = e;
                pq.add(new long[]{distTo[w], w});
            }
        }

        long distTo(int v) { return distTo[v]; }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());
        EdgeWeightedDigraph g = new EdgeWeightedDigraph(n);
        for (int i = 0; i < m; i++) {
            st = new StringTokenizer(br.readLine());
            int a = Integer.parseInt(st.nextToken()) - 1;
            int b = Integer.parseInt(st.nextToken()) - 1;
            long c = Long.parseLong(st.nextToken());
            g.addEdge(new DirectedEdge(a, b, c));
        }
        // Opcional para apresentacao: java -cp build Main --mostrar-grafo
        if (args.length > 0 && args[0].equals("--mostrar-grafo"))
            g.mostrarGrafo();

        DijkstraSP sp = new DijkstraSP(g, 0);
        StringBuilder out = new StringBuilder();
        for (int v = 0; v < n; v++) {
            if (v > 0) out.append(' ');
            out.append(sp.distTo(v));
        }
        System.out.println(out);
    }
}
