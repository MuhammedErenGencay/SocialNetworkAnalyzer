package socialnetwork.tools;

import edu.princeton.cs.algs4.Graph;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.function.IntConsumer;
import socialnetwork.algorithms.BreadthFirstSearch;
import socialnetwork.algorithms.DepthFirstSearchPaths;

/** Times complete BFS and DFS traversals on random connected graphs with E = 3V. */
public final class Benchmark {
    private static final int[] SIZES = {100, 1_000, 10_000, 50_000, 100_000};
    private static final int RUNS = 15;
    private static final int TARGETS = 100;

    private Benchmark() { }

    public static void main(String[] args) {
        System.out.printf("Java %s, %s, median of %d runs%n",
            System.getProperty("java.version"), System.getProperty("os.name"), RUNS);
        Graph warmUp = randomGraph(1_000);
        for (int i = 0; i < 2_000; i++) {
            new BreadthFirstSearch(warmUp, i % 1_000);
            new DepthFirstSearchPaths(warmUp, i % 1_000);
        }
        System.out.println("users,friendships,bfs_ms,dfs_ms,bfs_avg_steps,dfs_avg_steps");
        for (int n : SIZES) {
            Graph graph = randomGraph(n);
            double bfs = medianMillis(s -> new BreadthFirstSearch(graph, s), n);
            double dfs = medianMillis(s -> new DepthFirstSearchPaths(graph, s), n);
            BreadthFirstSearch b = new BreadthFirstSearch(graph, 0);
            DepthFirstSearchPaths d = new DepthFirstSearchPaths(graph, 0);
            Random random = new Random(n);
            double bSteps = 0;
            double dSteps = 0;
            for (int i = 0; i < TARGETS; i++) {
                int target = 1 + random.nextInt(n - 1);
                bSteps += b.distanceTo(target);
                dSteps += d.pathTo(target).size() - 1;
            }
            System.out.printf(Locale.US, "%d,%d,%.3f,%.3f,%.1f,%.1f%n",
                n, graph.E(), bfs, dfs, bSteps / TARGETS, dSteps / TARGETS);
        }
    }

    private static double medianMillis(IntConsumer search, int n) {
        Random random = new Random(1);
        double[] times = new double[RUNS];
        for (int i = 0; i < RUNS; i++) {
            int source = random.nextInt(n);
            long start = System.nanoTime();
            search.accept(source);
            times[i] = (System.nanoTime() - start) / 1e6;
        }
        Arrays.sort(times);
        return times[RUNS / 2];
    }

    /** A random tree makes the graph connected, then random edges are added up to 3V. */
    static Graph randomGraph(int n) {
        Random random = new Random(n);
        Graph graph = new Graph(n);
        Set<Long> used = new HashSet<>();
        for (int v = 1; v < n; v++) {
            addOnce(graph, used, random.nextInt(v), v);
        }
        while (graph.E() < 3 * n) {
            addOnce(graph, used, random.nextInt(n), random.nextInt(n));
        }
        return graph;
    }

    private static void addOnce(Graph graph, Set<Long> used, int v, int w) {
        long edge = (long) Math.min(v, w) * graph.V() + Math.max(v, w);
        if (v != w && used.add(edge)) {
            graph.addEdge(v, w);
        }
    }
}
