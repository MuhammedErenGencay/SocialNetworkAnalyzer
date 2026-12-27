package socialnetwork.algorithms;

import edu.princeton.cs.algs4.Graph;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

/** Connected components written from scratch: one search per undiscovered vertex. */
public final class Components {
    private final int[] id;
    private int count;

    public Components(Graph graph) {
        id = new int[graph.V()];
        Arrays.fill(id, -1);
        for (int start = 0; start < graph.V(); start++) {
            if (id[start] == -1) {
                explore(graph, start);
                count++;
            }
        }
    }

    private void explore(Graph graph, int start) {
        Queue<Integer> queue = new ArrayDeque<>();
        id[start] = count;
        queue.add(start);
        while (!queue.isEmpty()) {
            for (int w : graph.adj(queue.remove())) {
                if (id[w] == -1) {
                    id[w] = count;
                    queue.add(w);
                }
            }
        }
    }

    public int count() {
        return count;
    }

    public int id(int v) {
        return id[v];
    }
}
