package socialnetwork.algorithms;

import java.util.LinkedList;
import java.util.List;

/** Shared helper: follows the "previous" links back from the target to the source. */
final class Paths {
    private Paths() { }

    static List<Integer> rebuild(int source, int target, int[] previous) {
        LinkedList<Integer> path = new LinkedList<>();
        for (int v = target; v != source; v = previous[v]) {
            path.addFirst(v);
        }
        path.addFirst(source);
        return path;
    }
}
