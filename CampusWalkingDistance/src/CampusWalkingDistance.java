/*
 * Campus Walking Distance
 * Case Study No. 119
 * Course Outcome: CO5 - Tree distance queries and LCA
 * Subject: Data Structures and Algorithms - III
 * Student: Mohammed Saif Salmani
 * Program: B.Tech CSE 2024-28, Semester V
 *
 * A campus map is stored as an unweighted tree. The shortest walk
 * between two locations is the unique path that joins them, and its
 * length is the number of edges on that path:
 *
 *     distance(u, v) = depth[u] + depth[v] - 2 * depth[LCA(u, v)]
 *
 * Locations are numbered from 1 to N. Location 1 is used as the root
 * when parent and depth are computed. The distance does not depend on
 * which location is chosen as the root.
 *
 * Parent and depth are filled by iterative BFS so a long chain cannot
 * overflow the call stack. LCA queries use binary lifting: after an
 * O(N log N) table is built, each query is O(log N). That is the right
 * tradeoff when the same tree must answer many pairs.
 *
 * Sample input (distance of the last pair is 3):
 *   7
 *   1 2
 *   1 3
 *   2 4
 *   2 5
 *   3 6
 *   5 7
 *   1
 *   4 7
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;

/**
 * Console application for Case Study 119.
 * Reads one unweighted tree and any number of endpoint queries,
 * then prints the walking distance of each pair.
 */
public class CampusWalkingDistance {

    /** Largest campus the program will accept. Keeps the lift table modest. */
    private static final int MAX_N = 200000;

    /** Largest number of queries accepted in one run. */
    private static final int MAX_Q = 200000;

    /** Full parent, depth, and lifting tables are printed only for small trees. */
    private static final int DETAIL_LIMIT = 20;

    private final BufferedReader reader;

    /** Number of locations, numbered 1 through n. Index 0 is unused. */
    private int n;

    /** Number of ancestor columns. Column k stores the ancestor 2^k steps up. */
    private int maxLog;

    /** adj[v] holds the locations directly connected to v. */
    private ArrayList<Integer>[] adjacency;

    /** parent[v] is the next location toward the root. parent[root] = root. */
    private int[] parent;

    /** depth[v] is the number of edges from the root to v. depth[root] = 0. */
    private int[] depth;

    /** up[v][k] is the ancestor of v that is 2^k edges closer to the root. */
    private int[][] up;

    /** Undirected edges already accepted, encoded as a single long. */
    private final HashSet<Long> usedEdges = new HashSet<Long>();

    /** Edges in the order the user entered them, for the confirmation listing. */
    private final ArrayList<int[]> acceptedEdges = new ArrayList<int[]>();

    /** Thrown when stdin ends before a complete request has been read. */
    private static class EndOfInputException extends RuntimeException {
    }

    public CampusWalkingDistance() {
        this.reader = new BufferedReader(new InputStreamReader(System.in));
    }

    public static void main(String[] args) {
        try {
            int status = new CampusWalkingDistance().run();
            System.exit(status);
        } catch (Exception ex) {
            System.out.println();
            System.out.println("The program stopped because of an unexpected error:");
            System.out.println(ex.toString());
            System.exit(1);
        }
    }

    /**
     * Runs the four objectives in order: read the tree, precompute parent
     * and depth, build the LCA table, then answer every distance query.
     *
     * @return 0 when distances were produced, 1 when the input was rejected
     */
    private int run() throws IOException {
        try {
            printWelcome();
            if (!readAndBuildTree()) {
                printStopped();
                return 1;
            }
            buildBinaryLiftingTable();
            printStructure();
            int queryCount = answerQueries();
            printAnalysis(queryCount);
            printGoodbye();
            return 0;
        } catch (EndOfInputException ex) {
            return 1;
        }
    }

    private void printWelcome() {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("                  CASE STUDY NO. 119");
        System.out.println("               CAMPUS WALKING DISTANCE");
        System.out.println("============================================================");
        System.out.println("Subject        : Data Structures and Algorithms - III");
        System.out.println("Student        : Mohammed Saif Salmani");
        System.out.println("Program        : B.Tech CSE 2024-28, Semester V");
        System.out.println("Course outcome : CO5 | Tree distance queries and LCA");
        System.out.println("============================================================");
        System.out.println();
        System.out.println("The campus is modeled as an unweighted tree.");
        System.out.println("Locations (vertices) are numbered from 1 to N.");
        System.out.println("Each walking path (edge) has length 1.");
        System.out.println();
        System.out.println("There is exactly one simple route between two locations,");
        System.out.println("so the walking distance is the number of paths on it:");
        System.out.println();
        System.out.println("  distance(u, v) = depth[u] + depth[v] - 2 * depth[LCA(u, v)]");
        System.out.println();
        System.out.println("Parent and depth are computed with breadth-first search.");
        System.out.println("LCA is computed with binary lifting so that every query");
        System.out.println("is answered in O(log N) time after one preprocessing pass.");
        System.out.println();
    }

    /**
     * Reads N and exactly N - 1 undirected edges, then checks that the
     * graph is a tree while filling parent[] and depth[].
     */
    private boolean readAndBuildTree() throws IOException {
        System.out.println("------------------------------------------------------------");
        System.out.println("Step 1 - Campus tree");
        System.out.println("------------------------------------------------------------");
        System.out.println("Enter one integer N, the number of locations.");
        System.out.println("Then enter exactly N - 1 paths. Each path is two location");
        System.out.println("numbers separated by a space, for example: 1 2");
        System.out.println("A tree has no self-loop, no repeated path, and no cycle,");
        System.out.println("and every location must be reachable from location 1.");
        System.out.println();

        int nodeCount = readInt(
                "Enter the number of locations N (1 to " + MAX_N + "):",
                1,
                MAX_N,
                "N");
        allocateGraph(nodeCount);

        if (n == 1) {
            System.out.println();
            System.out.println("A single location needs no paths. This is a valid tree.");
        } else {
            System.out.println();
            System.out.println("A tree with " + n + " locations needs exactly " + (n - 1) + " paths.");
            for (int edgeNumber = 1; edgeNumber <= n - 1; edgeNumber++) {
                readAndStoreEdge(edgeNumber);
            }
        }

        String treeError = computeParentAndDepthByBfs();
        if (treeError != null) {
            System.out.println();
            System.out.println(treeError);
            return false;
        }

        System.out.println();
        System.out.println("The graph is a tree.");
        System.out.println("  Locations : " + n);
        System.out.println("  Paths     : " + (n - 1));
        System.out.println("  Check     : " + (n - 1) + " edges, 1 component, no cycle.");
        return true;
    }

    /**
     * Keeps asking for edge number {@code edgeNumber} until the line is a
     * legal new tree edge. Format mistakes and illegal edges are rejected
     * without consuming a slot, so the user can type that path again.
     */
    private void readAndStoreEdge(int edgeNumber) throws IOException {
        while (true) {
            System.out.println("Path " + edgeNumber + " of " + (n - 1) + ":");
            String line = readRequiredLine();
            int[] endpoints = parsePair(line);
            if (endpoints == null) {
                System.out.println("  Enter exactly two integers, for example: 1 2");
                continue;
            }
            String reason = tryAddEdge(endpoints[0], endpoints[1]);
            if (reason != null) {
                System.out.println("  " + reason);
                continue;
            }
            return;
        }
    }

    /**
     * Adds an undirected edge or explains why it cannot belong to this tree.
     * Returns null when the edge was stored.
     */
    private String tryAddEdge(int u, int v) {
        if (u < 1 || u > n || v < 1 || v > n) {
            int bad = (u < 1 || u > n) ? u : v;
            return "Location " + bad + " is outside 1 to " + n + ". Enter this path again.";
        }
        if (u == v) {
            return "Location " + u + " cannot be connected to itself. A tree has no self-loop.";
        }
        int smaller = Math.min(u, v);
        int larger = Math.max(u, v);
        // Pack the undirected pair into one key. (1, 2) and (2, 1) match.
        long key = smaller * (n + 1L) + larger;
        if (!usedEdges.add(key)) {
            return "The path between " + smaller + " and " + larger
                    + " was entered more than once. A tree has no duplicate path.";
        }
        adjacency[u].add(v);
        adjacency[v].add(u);
        acceptedEdges.add(new int[] {u, v});
        return null;
    }

    /**
     * Roots the tree at location 1 and fills parent and depth with iterative BFS.
     * Also checks connectivity and cycles. Returns an error message, or null
     * when the graph is a tree.
     *
     * A parent link is not a cycle: every undirected edge is stored at both
     * ends, so the search always sees the parent again. A self-loop is checked
     * separately because a self-loop at the root would look like that parent link.
     * Duplicate edges are rejected before this search for the same reason:
     * a second copy of the parent edge would also look like the tree edge.
     */
    private String computeParentAndDepthByBfs() {
        boolean[] visited = new boolean[n + 1];
        boolean[] cycleFound = new boolean[1];
        bfsComponent(1, true, visited, cycleFound);

        ArrayList<Integer> unreached = new ArrayList<Integer>();
        for (int location = 2; location <= n; location++) {
            if (!visited[location]) {
                unreached.add(location);
            }
        }

        int components = 1;
        for (int i = 0; i < unreached.size(); i++) {
            int start = unreached.get(i);
            if (!visited[start]) {
                components++;
                bfsComponent(start, false, visited, cycleFound);
            }
        }

        if (unreached.isEmpty() && !cycleFound[0]) {
            return null;
        }

        StringBuilder message = new StringBuilder();
        message.append("Not a tree: distances were not calculated.\n");
        if (!unreached.isEmpty()) {
            message.append("The map is disconnected. Location 1 cannot reach: ");
            message.append(formatLocations(unreached));
            message.append(".\n");
            message.append("Components found: ").append(components).append(".\n");
        }
        if (cycleFound[0]) {
            message.append("A cycle was detected while searching the map.\n");
        }
        message.append("A campus tree must be connected and must not contain a cycle.\n");
        message.append("With exactly N - 1 paths and no duplicate edges, a disconnected\n");
        message.append("map and a cycle occur together. Remove the extra loop so that\n");
        message.append("every location has one route back to location 1.");
        return message.toString();
    }

    /**
     * Iterative BFS of one component. When {@code recordDepth} is true, this
     * is the main tree and parent[] and depth[] are stored for later queries.
     * The one-element array lets the caller see whether a back edge was found
     * without using a custom result object.
     */
    private void bfsComponent(int start, boolean recordDepth, boolean[] visited, boolean[] cycleFound) {
        int[] bfsParent = new int[n + 1];
        ArrayDeque<Integer> queue = new ArrayDeque<Integer>();

        visited[start] = true;
        bfsParent[start] = start;
        if (recordDepth) {
            parent[start] = start;
            depth[start] = 0;
        }
        queue.add(start);

        while (!queue.isEmpty()) {
            int current = queue.removeFirst();
            ArrayList<Integer> neighbours = adjacency[current];
            for (int i = 0; i < neighbours.size(); i++) {
                int next = neighbours.get(i);
                if (next == current) {
                    cycleFound[0] = true;
                    continue;
                }
                if (!visited[next]) {
                    visited[next] = true;
                    bfsParent[next] = current;
                    if (recordDepth) {
                        parent[next] = current;
                        depth[next] = depth[current] + 1;
                    }
                    queue.add(next);
                } else if (next != bfsParent[current]) {
                    // next is already visited and is not the parent, so this
                    // edge closes a cycle.
                    cycleFound[0] = true;
                }
            }
        }
    }

    /** Fills up[v][k], the 2^k-th ancestor of every location. */
    private void buildBinaryLiftingTable() {
        maxLog = computeMaxLog(n);
        up = new int[n + 1][maxLog];

        for (int location = 1; location <= n; location++) {
            if (parent[location] == 0) {
                throw new IllegalStateException("Parent of location " + location + " was not computed.");
            }
            up[location][0] = parent[location];
        }

        // up[v][k] = the 2^(k-1)-th ancestor of the 2^(k-1)-th ancestor of v.
        for (int level = 1; level < maxLog; level++) {
            for (int location = 1; location <= n; location++) {
                int mid = up[location][level - 1];
                up[location][level] = up[mid][level - 1];
            }
        }
    }

    /**
     * Smallest column count whose jumps can cover any depth in this tree.
     * Column k represents a jump of 2^k edges. The highest depth is at most
     * n - 1, and the sum of 2^0 ... 2^(maxLog-1) is at least n - 1.
     */
    private int computeMaxLog(int nodeCount) {
        int log = 1;
        while (log < 30 && (1 << log) <= nodeCount) {
            log++;
        }
        return log;
    }

    private void printStructure() {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("Step 2 - Precomputation");
        System.out.println("------------------------------------------------------------");
        System.out.println("Root used for parent and depth : location 1");
        System.out.println("Any location could be the root. Distances would stay the same.");
        System.out.println("Search used                    : iterative BFS");
        if (maxLog == 1) {
            System.out.println("Ancestor table columns         : 1  (jump of 2^0)");
        } else {
            System.out.println("Ancestor table columns         : " + maxLog
                    + "  (jumps of 2^0 up to 2^" + (maxLog - 1) + ")");
        }
        System.out.println();

        if (n > DETAIL_LIMIT) {
            int maxDepth = 0;
            for (int location = 1; location <= n; location++) {
                if (depth[location] > maxDepth) {
                    maxDepth = depth[location];
                }
            }
            System.out.println("The tree has more than " + DETAIL_LIMIT + " locations,");
            System.out.println("so the full tables are not printed.");
            System.out.println("Maximum depth from location 1: " + maxDepth);
            return;
        }

        System.out.println("Accepted paths, in the order entered:");
        if (acceptedEdges.isEmpty()) {
            System.out.println("  (none)");
        }
        for (int i = 0; i < acceptedEdges.size(); i++) {
            int[] edge = acceptedEdges.get(i);
            System.out.println("  " + edge[0] + " -- " + edge[1]);
        }
        System.out.println();
        System.out.println("Adjacency list (each undirected path is stored at both ends):");
        for (int location = 1; location <= n; location++) {
            System.out.print("  " + location + " -> ");
            ArrayList<Integer> neighbours = adjacency[location];
            if (neighbours.isEmpty()) {
                System.out.println("(none)");
                continue;
            }
            for (int i = 0; i < neighbours.size(); i++) {
                if (i > 0) {
                    System.out.print(", ");
                }
                System.out.print(neighbours.get(i));
            }
            System.out.println();
        }

        System.out.println();
        System.out.println("Parent and depth (objective 2):");
        System.out.println("  Location | Parent | Depth");
        System.out.println("  ---------+--------+------");
        for (int location = 1; location <= n; location++) {
            System.out.printf("  %8d | %6d | %5d%n", location, parent[location], depth[location]);
        }

        System.out.println();
        System.out.println("Binary lifting table up[v][k] = ancestor 2^k steps above v:");
        System.out.print("  Location |");
        for (int level = 0; level < maxLog; level++) {
            System.out.printf(" 2^%-2d |", level);
        }
        System.out.println();
        for (int location = 1; location <= n; location++) {
            System.out.printf("  %8d |", location);
            for (int level = 0; level < maxLog; level++) {
                System.out.printf(" %4d |", up[location][level]);
            }
            System.out.println();
        }
    }

    /**
     * Reads Q endpoint pairs and prints a distance for each pair.
     *
     * @return the number of queries answered
     */
    private int answerQueries() throws IOException {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("Step 3 - Walking-distance queries");
        System.out.println("------------------------------------------------------------");
        System.out.println("Enter Q, then Q lines. Each line is a pair of locations.");
        System.out.println("The two locations may be the same. That distance is 0.");
        System.out.println();

        int queryCount = readInt(
                "Enter the number of queries Q (0 to " + MAX_Q + "):",
                0,
                MAX_Q,
                "Q");

        if (queryCount == 0) {
            System.out.println();
            System.out.println("No queries were requested.");
            return 0;
        }

        System.out.println();
        int[] from = new int[queryCount];
        int[] to = new int[queryCount];
        int[] ancestor = new int[queryCount];
        int[] distance = new int[queryCount];

        for (int query = 1; query <= queryCount; query++) {
            int[] pair = readQuery(query, queryCount);
            int u = pair[0];
            int v = pair[1];
            int[] answer = ancestorAndDistance(u, v);
            from[query - 1] = u;
            to[query - 1] = v;
            ancestor[query - 1] = answer[0];
            distance[query - 1] = answer[1];
        }

        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("Results");
        System.out.println("------------------------------------------------------------");
        for (int i = 0; i < queryCount; i++) {
            printOneResult(i + 1, from[i], to[i], ancestor[i], distance[i]);
        }

        System.out.println("Distance summary");
        System.out.println("----------------");
        for (int i = 0; i < queryCount; i++) {
            System.out.println("Pair (" + from[i] + ", " + to[i] + ") -> " + distance[i]);
        }
        return queryCount;
    }

    /** LCA plus the depth formula, both from the same ancestor. */
    private int[] ancestorAndDistance(int u, int v) {
        int ancestor = lowestCommonAncestor(u, v);
        int distance = depth[u] + depth[v] - 2 * depth[ancestor];
        if (distance < 0) {
            throw new IllegalStateException("Negative distance means the LCA was wrong.");
        }
        return new int[] {ancestor, distance};
    }

    /**
     * Lowest common ancestor of u and v after binary lifting.
     * The root's parent is the root itself, so jumps never leave the tree.
     */
    private int lowestCommonAncestor(int u, int v) {
        if (depth[u] < depth[v]) {
            int swap = u;
            u = v;
            v = swap;
        }

        // Bring u up to the same depth as v. The depth gap is a sum of powers of two.
        int depthGap = depth[u] - depth[v];
        for (int level = 0; level < maxLog; level++) {
            if ((depthGap & (1 << level)) != 0) {
                u = up[u][level];
            }
        }

        if (u == v) {
            // One location is an ancestor of the other, or both are the same location.
            return u;
        }

        // Lift both while the jumps stay strictly below the LCA.
        for (int level = maxLog - 1; level >= 0; level--) {
            if (up[u][level] != up[v][level]) {
                u = up[u][level];
                v = up[v][level];
            }
        }
        return up[u][0];
    }

    private void printOneResult(int index, int u, int v, int ancestor, int distance) {
        System.out.println("Query " + index);
        System.out.println("  From location              : " + u);
        System.out.println("  To location                : " + v);
        System.out.println("  Lowest common ancestor     : " + ancestor);
        System.out.println("  depth[" + u + "] = " + depth[u]
                + ", depth[" + v + "] = " + depth[v]
                + ", depth[LCA] = " + depth[ancestor]);
        System.out.println("  distance(" + u + ", " + v + ") = "
                + depth[u] + " + " + depth[v] + " - 2 * " + depth[ancestor]
                + " = " + distance);
        System.out.println("  Shortest walking distance  : " + distance
                + (distance == 1 ? " path" : " paths"));
        System.out.println();
    }

    private void printAnalysis(int queryCount) {
        System.out.println("------------------------------------------------------------");
        System.out.println("Algorithm note");
        System.out.println("------------------------------------------------------------");
        System.out.println("This run used N = " + n + ", Q = " + queryCount
                + ", and " + maxLog + (maxLog == 1 ? " lifting column." : " lifting columns."));
        System.out.println("Binary lifting is used because the tree does not change");
        System.out.println("and more than one pair may be asked.");
        System.out.println("  Build the adjacency list     : O(N)");
        System.out.println("  BFS for parent and depth     : O(N)");
        System.out.println("  Binary lifting table         : O(N log N) time and space");
        System.out.println("  Each LCA and each distance   : O(log N)");
        System.out.println("  All queries together         : O(N log N + Q log N)");
        System.out.println("A fresh BFS for every query would take O(N) per query,");
        System.out.println("which is O(N * Q) for the whole run.");
        System.out.println("Assumptions: the map is a static unweighted tree, the");
        System.out.println("distance is an edge count, and locations are numbered 1 to N.");
        System.out.println();
    }

    private void printGoodbye() {
        System.out.println("------------------------------------------------------------");
        System.out.println("Finished. Thank you.");
        System.out.println("The distances above are shortest walks, measured in paths.");
        System.out.println("------------------------------------------------------------");
        System.out.println();
    }

    private void printStopped() {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println("Stopped. The campus map must be a tree before distances");
        System.out.println("can be calculated. Please run the program again.");
        System.out.println("------------------------------------------------------------");
        System.out.println();
    }

    private int[] readQuery(int index, int total) throws IOException {
        while (true) {
            System.out.println("Query " + index + " of " + total + " (two locations):");
            String line = readRequiredLine();
            int[] endpoints = parsePair(line);
            if (endpoints == null) {
                System.out.println("  Enter exactly two integers, for example: 4 7");
                continue;
            }
            int u = endpoints[0];
            int v = endpoints[1];
            if (u < 1 || u > n || v < 1 || v > n) {
                System.out.println("  Both locations must be between 1 and " + n + ".");
                System.out.println("  This query was rejected. Enter it again.");
                continue;
            }
            return endpoints;
        }
    }

    /**
     * Reads one integer on its own line, inside the inclusive range.
     * The prompt is repeated when the line is empty, not an integer,
     * or outside the range. Input is not echoed; the terminal shows
     * what the user types.
     */
    private int readInt(String prompt, int min, int max, String name) throws IOException {
        while (true) {
            System.out.println(prompt);
            String line = readRequiredLine();
            if (line.length() == 0) {
                System.out.println("  Input was empty. Enter an integer for " + name + ".");
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts.length != 1) {
                System.out.println("  Enter a single integer for " + name + ". Received: \"" + line + "\".");
                continue;
            }
            try {
                long value = Long.parseLong(parts[0]);
                if (value < min || value > max) {
                    System.out.println("  " + name + " must be between " + min + " and " + max
                            + ". You entered " + value + ".");
                    continue;
                }
                return (int) value;
            } catch (NumberFormatException ex) {
                System.out.println("  \"" + line + "\" is not an integer. Enter an integer for " + name + ".");
            }
        }
    }

    /**
     * Parses a line that must contain exactly two integers.
     * Returns null when the line is not of that form.
     */
    private int[] parsePair(String line) {
        if (line.length() == 0) {
            return null;
        }
        String[] parts = line.split("\\s+");
        if (parts.length != 2) {
            return null;
        }
        try {
            long first = Long.parseLong(parts[0]);
            long second = Long.parseLong(parts[1]);
            if (first < Integer.MIN_VALUE || first > Integer.MAX_VALUE
                    || second < Integer.MIN_VALUE || second > Integer.MAX_VALUE) {
                return null;
            }
            return new int[] {(int) first, (int) second};
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String readRequiredLine() throws IOException {
        String line = reader.readLine();
        if (line == null) {
            System.out.println();
            System.out.println("Input ended before the program finished.");
            System.out.println("Exiting gracefully.");
            throw new EndOfInputException();
        }
        return line.trim();
    }

    @SuppressWarnings("unchecked")
    private void allocateGraph(int nodeCount) {
        this.n = nodeCount;
        // Index 0 is unused so location numbers and array indexes match.
        this.adjacency = new ArrayList[nodeCount + 1];
        for (int location = 1; location <= nodeCount; location++) {
            adjacency[location] = new ArrayList<Integer>();
        }
        this.parent = new int[nodeCount + 1];
        this.depth = new int[nodeCount + 1];
        this.usedEdges.clear();
        this.acceptedEdges.clear();
    }

    private String formatLocations(ArrayList<Integer> locations) {
        StringBuilder text = new StringBuilder();
        int shown = Math.min(locations.size(), 12);
        for (int i = 0; i < shown; i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(locations.get(i));
        }
        if (locations.size() > shown) {
            text.append(", ...");
        }
        return text.toString();
    }
}
