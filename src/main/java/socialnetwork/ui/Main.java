package socialnetwork.ui;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import socialnetwork.model.SocialNetwork;

/** Console menu. All input and output happens here. */
public final class Main {
    private static final String MENU = """

        === SOCIAL NETWORK ANALYZER ===
         1  Add user               7  Shortest path (BFS)
         2  Remove user            8  Compare BFS and DFS
         3  Add friendship         9  Communities
         4  Remove friendship     10  List all users
         5  Friends of a user     11  Statistics
         6  Mutual friends         0  Exit""";

    private final Scanner in = new Scanner(System.in);
    private final SocialNetwork network;

    private Main(SocialNetwork network) {
        this.network = network;
    }

    public static void main(String[] args) {
        Path file = Path.of(args.length > 0 ? args[0] : "data/network.csv");
        SocialNetwork network;
        try {
            network = SocialNetwork.load(file);
            System.out.printf("Loaded %d users and %d friendships from %s%n",
                network.userCount(), network.friendshipCount(), file);
        } catch (IOException e) {
            System.out.println("Could not load " + file + " (" + e.getMessage()
                + "). Starting with an empty network.");
            network = new SocialNetwork();
        }
        new Main(network).run();
    }

    private void run() {
        while (true) {
            System.out.println(MENU);
            String choice = ask("Choice");
            if (choice == null || choice.equals("0")) {
                System.out.println("Goodbye.");
                return;
            }
            try {
                handle(choice);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void handle(String choice) {
        switch (choice) {
            case "1" -> {
                String name = ask("Name");
                network.addUser(name);
                System.out.println("Added " + name + ".");
            }
            case "2" -> {
                String name = ask("Name");
                network.removeUser(name);
                System.out.println("Removed " + name + " and all of their friendships.");
            }
            case "3" -> System.out.println(network.addFriendship(ask("First user"), ask("Second user"))
                ? "Friendship added." : "They are already friends.");
            case "4" -> System.out.println(network.removeFriendship(ask("First user"), ask("Second user"))
                ? "Friendship removed." : "They are not friends.");
            case "5" -> printList("Friends", network.friendsOf(ask("User")));
            case "6" -> printList("Mutual friends", network.mutualFriends(ask("First user"), ask("Second user")));
            case "7" -> {
                String from = ask("From");
                String to = ask("To");
                printPath("Shortest path", network.shortestPath(from, to));
            }
            case "8" -> {
                String from = ask("From");
                String to = ask("To");
                printPath("BFS", network.shortestPath(from, to));
                printPath("DFS", network.depthFirstPath(from, to));
            }
            case "9" -> printCommunities();
            case "10" -> printList("Users", network.users());
            case "11" -> System.out.printf("Users: %d, friendships: %d, communities: %d%n",
                network.userCount(), network.friendshipCount(), network.communities().size());
            default -> System.out.println("Invalid choice, please enter a number from 0 to 11.");
        }
    }

    private void printCommunities() {
        int number = 1;
        for (List<String> group : network.communities()) {
            System.out.printf("Community %d (%d): %s%n", number++, group.size(), String.join(", ", group));
        }
    }

    private static void printList(String title, List<String> items) {
        System.out.println(title + " (" + items.size() + "): "
            + (items.isEmpty() ? "none" : String.join(", ", items)));
    }

    private static void printPath(String title, List<String> path) {
        System.out.println(title + ": " + (path.isEmpty() ? "no connection between these users"
            : String.join(" -> ", path) + "  [" + (path.size() - 1) + " steps]"));
    }

    /** Returns the trimmed answer, or null when the input has ended. */
    private String ask(String label) {
        System.out.print(label + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }
}
