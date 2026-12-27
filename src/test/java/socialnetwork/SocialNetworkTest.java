package socialnetwork;

import static org.junit.jupiter.api.Assertions.*;

import edu.princeton.cs.algs4.BreadthFirstPaths;
import edu.princeton.cs.algs4.CC;
import edu.princeton.cs.algs4.Graph;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import socialnetwork.algorithms.BreadthFirstSearch;
import socialnetwork.algorithms.Components;
import socialnetwork.algorithms.DepthFirstSearchPaths;
import socialnetwork.model.SocialNetwork;

class SocialNetworkTest {
    private SocialNetwork net;

    /** A-B-C, A-D-E-C, and F without friends. */
    @BeforeEach
    void setUp() {
        net = new SocialNetwork();
        for (String name : List.of("A", "B", "C", "D", "E", "F")) {
            net.addUser(name);
        }
        net.addFriendship("A", "B");
        net.addFriendship("B", "C");
        net.addFriendship("A", "D");
        net.addFriendship("D", "E");
        net.addFriendship("E", "C");
    }

    @Test void bfsFindsShortestPath() {
        assertEquals(List.of("A", "B", "C"), net.shortestPath("A", "C"));
        assertEquals(2, net.degreesOfSeparation("A", "C"));
    }

    @Test void dfsPathUsesOnlyRealFriendships() {
        List<String> path = net.depthFirstPath("A", "C");
        assertEquals("A", path.get(0));
        assertEquals("C", path.get(path.size() - 1));
        for (int i = 1; i < path.size(); i++) {
            assertTrue(net.friendsOf(path.get(i - 1)).contains(path.get(i)));
        }
    }

    @Test void disconnectedUsersHaveNoPath() {
        assertTrue(net.shortestPath("A", "F").isEmpty());
        assertTrue(net.depthFirstPath("A", "F").isEmpty());
        assertEquals(-1, net.degreesOfSeparation("A", "F"));
    }

    @Test void pathToSelfHasZeroSteps() {
        assertEquals(List.of("A"), net.shortestPath("A", "A"));
        assertEquals(0, net.degreesOfSeparation("A", "A"));
    }

    @Test void mutualFriends() {
        assertEquals(List.of("B"), net.mutualFriends("A", "C"));
        assertTrue(net.mutualFriends("A", "F").isEmpty());
    }

    @Test void isolatedUserIsOwnCommunity() {
        assertEquals(List.of(List.of("A", "B", "C", "D", "E"), List.of("F")), net.communities());
    }

    @Test void removingUserKeepsOtherFriendships() {
        net.removeUser("B");
        assertEquals(5, net.userCount());
        assertEquals(3, net.friendshipCount());
        assertEquals(List.of("A", "D", "E", "C"), net.shortestPath("A", "C"));
    }

    @Test void removingFriendship() {
        assertTrue(net.removeFriendship("B", "A"));
        assertFalse(net.removeFriendship("A", "B"));
        assertEquals(3, net.degreesOfSeparation("A", "C"));
    }

    @Test void duplicateFriendshipIsIgnored() {
        assertFalse(net.addFriendship("B", "A"));
        assertEquals(5, net.friendshipCount());
    }

    @Test void invalidInputIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> net.addUser("a"));
        assertThrows(IllegalArgumentException.class, () -> net.addUser("  "));
        assertThrows(IllegalArgumentException.class, () -> net.addUser(null));
        assertThrows(IllegalArgumentException.class, () -> net.addFriendship("A", "A"));
        assertThrows(IllegalArgumentException.class, () -> net.friendsOf("Nobody"));
    }

    @Test void emptyNetwork() {
        SocialNetwork empty = new SocialNetwork();
        assertTrue(empty.communities().isEmpty());
        assertEquals(0, empty.friendshipCount());
    }

    @Test void datasetMeetsMinimumSize() throws IOException {
        SocialNetwork data = SocialNetwork.load(Path.of("data", "network.csv"));
        assertTrue(data.userCount() >= 30);
        assertTrue(data.friendshipCount() >= 60);
        assertEquals(5, data.communities().size());
    }

    @Test void badCsvRowIsReported(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("bad.csv"), "A,B\nA,B,C\n");
        assertTrue(assertThrows(IOException.class, () -> SocialNetwork.load(file))
            .getMessage().contains("Row 2"));
    }

    /** Checks our own algorithms against the algs4 library on 50 random graphs. */
    @Test void ownAlgorithmsAgreeWithAlgs4() {
        Random random = new Random(42);
        for (int round = 0; round < 50; round++) {
            int n = 2 + random.nextInt(60);
            Graph graph = new Graph(n);
            for (int i = 0; i < n; i++) {
                graph.addEdge(random.nextInt(n), random.nextInt(n));
            }
            BreadthFirstSearch bfs = new BreadthFirstSearch(graph, 0);
            DepthFirstSearchPaths dfs = new DepthFirstSearchPaths(graph, 0);
            BreadthFirstPaths libraryBfs = new BreadthFirstPaths(graph, 0);
            Components components = new Components(graph);
            CC libraryCc = new CC(graph);
            assertEquals(libraryCc.count(), components.count());
            for (int v = 0; v < n; v++) {
                assertEquals(libraryBfs.hasPathTo(v) ? libraryBfs.distTo(v) : -1, bfs.distanceTo(v));
                assertEquals(libraryBfs.hasPathTo(v), !dfs.pathTo(v).isEmpty());
                assertEquals(libraryCc.connected(0, v), components.id(0) == components.id(v));
            }
        }
    }
}
