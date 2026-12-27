package socialnetwork.model;

import edu.princeton.cs.algs4.Graph;
import edu.princeton.cs.algs4.SeparateChainingHashST;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import socialnetwork.algorithms.BreadthFirstSearch;
import socialnetwork.algorithms.Components;
import socialnetwork.algorithms.DepthFirstSearchPaths;

/**
 * An undirected friendship network. Users are vertices and friendships are edges.
 *
 * <p>Library code (algs4): Graph and SeparateChainingHashST.
 * Everything in the socialnetwork.algorithms package is implemented from scratch.
 */
public final class SocialNetwork {
    /** Vertex number -> display name. */
    private final List<String> names = new ArrayList<>();
    /** Lower-case name -> vertex number. */
    private SeparateChainingHashST<String, Integer> ids = new SeparateChainingHashST<>();
    private Graph graph = new Graph(0);

    // ---------------------------------------------------------------- users

    /** Adds a user. Costs O(V + E) because an algs4 Graph has a fixed number of vertices. */
    public void addUser(String name) {
        String clean = validate(name);
        if (hasUser(clean)) {
            throw new IllegalArgumentException("User already exists: " + clean);
        }
        ids.put(key(clean), names.size());
        names.add(clean);
        graph = copyWithout(names.size(), -1, -1);
    }

    /** Removes a user together with all of that user's friendships. */
    public void removeUser(String name) {
        int removed = idOf(name);
        Graph smaller = new Graph(names.size() - 1);
        for (int v = 0; v < graph.V(); v++) {
            for (int w : graph.adj(v)) {
                if (v < w && v != removed && w != removed) {
                    smaller.addEdge(shift(v, removed), shift(w, removed));
                }
            }
        }
        names.remove(removed);
        ids = new SeparateChainingHashST<>();
        for (int v = 0; v < names.size(); v++) {
            ids.put(key(names.get(v)), v);
        }
        graph = smaller;
    }

    public boolean hasUser(String name) {
        return name != null && ids.contains(key(name));
    }

    // ---------------------------------------------------------- friendships

    /** Returns false if the two users were already friends. */
    public boolean addFriendship(String first, String second) {
        int v = idOf(first);
        int w = idOf(second);
        if (v == w) {
            throw new IllegalArgumentException("A user cannot be friends with themselves.");
        }
        if (adjacent(v, w)) {
            return false;
        }
        graph.addEdge(v, w);
        return true;
    }

    /** Returns false if there was no such friendship. The graph is rebuilt without the edge. */
    public boolean removeFriendship(String first, String second) {
        int v = idOf(first);
        int w = idOf(second);
        if (!adjacent(v, w)) {
            return false;
        }
        graph = copyWithout(names.size(), v, w);
        return true;
    }

    // -------------------------------------------------------------- queries

    public List<String> friendsOf(String name) {
        List<String> friends = new ArrayList<>();
        for (int w : graph.adj(idOf(name))) {
            friends.add(names.get(w));
        }
        Collections.sort(friends);
        return friends;
    }

    /** Intersection of the two friend lists. */
    public List<String> mutualFriends(String first, String second) {
        TreeSet<String> common = new TreeSet<>(friendsOf(first));
        common.retainAll(friendsOf(second));
        return new ArrayList<>(common);
    }

    /** Shortest chain of friendships, or an empty list if the users are not connected. */
    public List<String> shortestPath(String from, String to) {
        return toNames(new BreadthFirstSearch(graph, idOf(from)).pathTo(idOf(to)));
    }

    /** Some valid chain of friendships (not necessarily shortest), or an empty list. */
    public List<String> depthFirstPath(String from, String to) {
        return toNames(new DepthFirstSearchPaths(graph, idOf(from)).pathTo(idOf(to)));
    }

    /** Number of friendships separating two users, or -1 if they are not connected. */
    public int degreesOfSeparation(String from, String to) {
        return new BreadthFirstSearch(graph, idOf(from)).distanceTo(idOf(to));
    }

    /** Separate communities, largest first. */
    public List<List<String>> communities() {
        Components components = new Components(graph);
        List<List<String>> groups = new ArrayList<>();
        for (int i = 0; i < components.count(); i++) {
            groups.add(new ArrayList<>());
        }
        for (int v = 0; v < graph.V(); v++) {
            groups.get(components.id(v)).add(names.get(v));
        }
        groups.forEach(Collections::sort);
        groups.sort((a, b) -> Integer.compare(b.size(), a.size()));
        return groups;
    }

    public List<String> users() {
        List<String> sorted = new ArrayList<>(names);
        Collections.sort(sorted);
        return sorted;
    }

    public int userCount() {
        return names.size();
    }

    public int friendshipCount() {
        return graph.E();
    }

    // -------------------------------------------------------------- loading

    /** Row "A,B" is a friendship, row "A" is a user without friends, "#" starts a comment. */
    public static SocialNetwork load(Path file) throws IOException {
        SocialNetwork network = new SocialNetwork();
        int row = 0;
        for (String line : Files.readAllLines(file)) {
            row++;
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length > 2) {
                throw new IOException("Row " + row + " has too many columns: " + line);
            }
            try {
                for (String part : parts) {
                    if (!network.hasUser(part)) {
                        network.addUser(part);
                    }
                }
                if (parts.length == 2) {
                    network.addFriendship(parts[0], parts[1]);
                }
            } catch (IllegalArgumentException e) {
                throw new IOException("Row " + row + ": " + e.getMessage(), e);
            }
        }
        return network;
    }

    // -------------------------------------------------------------- helpers

    /** Copies the graph into one with the given vertex count, leaving out edge a-b. */
    private Graph copyWithout(int vertices, int a, int b) {
        Graph copy = new Graph(vertices);
        for (int v = 0; v < graph.V(); v++) {
            for (int w : graph.adj(v)) {
                boolean skipped = (v == a && w == b) || (v == b && w == a);
                if (v < w && !skipped) {
                    copy.addEdge(v, w);
                }
            }
        }
        return copy;
    }

    /** Vertices after the removed one move down by one. */
    private static int shift(int v, int removed) {
        return v > removed ? v - 1 : v;
    }

    private boolean adjacent(int v, int w) {
        for (int x : graph.adj(v)) {
            if (x == w) {
                return true;
            }
        }
        return false;
    }

    private List<String> toNames(List<Integer> path) {
        List<String> result = new ArrayList<>();
        for (int v : path) {
            result.add(names.get(v));
        }
        return result;
    }

    private int idOf(String name) {
        if (!hasUser(name)) {
            throw new IllegalArgumentException("Unknown user: " + name);
        }
        return ids.get(key(name));
    }

    private static String validate(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (name.contains(",")) {
            throw new IllegalArgumentException("Name cannot contain a comma.");
        }
        return name.trim();
    }

    private static String key(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
