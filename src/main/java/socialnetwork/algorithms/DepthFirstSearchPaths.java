package socialnetwork.algorithms;

import edu.princeton.cs.algs4.Graph;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * Depth-first search written from scratch. It uses an explicit stack instead of recursion,
 * so a very long chain of users cannot cause a StackOverflowError.
 */
public final class DepthFirstSearchPaths {
    private final int source;
    private final boolean[] visited;
    private final int[] previous;

    public DepthFirstSearchPaths(Graph graph, int source) {
        this.source = source;
        visited = new boolean[graph.V()];
        previous = new int[graph.V()];

        // Each vertex on the stack has an iterator that remembers its next neighbour.
        Deque<Integer> stack = new ArrayDeque<>();
        Deque<Iterator<Integer>> neighbours = new ArrayDeque<>();
        visited[source] = true;
        stack.push(source);
        neighbours.push(graph.adj(source).iterator());
        while (!stack.isEmpty()) {
            Iterator<Integer> next = neighbours.peek();
            if (!next.hasNext()) { // dead end: go back
                stack.pop();
                neighbours.pop();
                continue;
            }
            int w = next.next();
            if (!visited[w]) { // go deeper
                visited[w] = true;
                previous[w] = stack.peek();
                stack.push(w);
                neighbours.push(graph.adj(w).iterator());
            }
        }
    }

    /** Vertices from the source to the target, or an empty list if unreachable. */
    public List<Integer> pathTo(int target) {
        return visited[target] ? Paths.rebuild(source, target, previous) : List.of();
    }
}
