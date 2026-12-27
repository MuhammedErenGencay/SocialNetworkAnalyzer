package socialnetwork.algorithms;

import edu.princeton.cs.algs4.Graph;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/** Breadth-first search written from scratch. Finds shortest paths by number of edges. */
public final class BreadthFirstSearch {
    private final int source;
    private final int[] distance; // -1 means "not reached"
    private final int[] previous; // vertex we came from

    public BreadthFirstSearch(Graph graph, int source) {
        this.source = source;
        distance = new int[graph.V()];
        previous = new int[graph.V()];
        Arrays.fill(distance, -1);

        Queue<Integer> queue = new ArrayDeque<>();
        distance[source] = 0;
        queue.add(source);
        while (!queue.isEmpty()) {
            int v = queue.remove();
            for (int w : graph.adj(v)) {
                if (distance[w] == -1) {
                    distance[w] = distance[v] + 1;
                    previous[w] = v;
                    queue.add(w);
                }
            }
        }
    }

    public int distanceTo(int target) {
        return distance[target];
    }

    /** Vertices from the source to the target, or an empty list if unreachable. */
    public List<Integer> pathTo(int target) {
        return distance[target] == -1 ? List.of() : Paths.rebuild(source, target, previous);
    }
}
