import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/*
 * Programming Assignment 6: Graph Algorithms
 * Part A - Adjacency list, BFS (queue) and DFS (recursion)
 * Part B - Number of islands in a grid (DFS on a grid)
 *
 * Student : Rutuja Lokhande
 * Roll No.: 150096725202
 * Class   : Larry Page
 */
public class GraphAssignment {

    // The graph: one list of neighbours for each vertex (no graph library used).
    static List<List<Integer>> adj = new ArrayList<>();

    // When true, bfs() and numIslands() print their dry-run rows.
    static boolean TRACE = false;
    static StringBuilder marked = new StringBuilder();

    // Create an empty graph with n vertices numbered 0 to n - 1.
    static void createGraph(int n) {
        adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
    }

    // ------------------------------------------------------------------
    // Part A, function 1: add an undirected edge (stored in both lists)
    // ------------------------------------------------------------------
    static void addEdge(int u, int v) {
        adj.get(u).add(v);
        adj.get(v).add(u);
    }

    // Helper: print the adjacency list, one vertex per line
    static void printGraph() {
        for (int i = 0; i < adj.size(); i++) {
            System.out.println("   " + i + ": " + adj.get(i));
        }
    }

    // ------------------------------------------------------------------
    // Part A, function 2: Breadth First Search with a queue
    // ------------------------------------------------------------------
    static List<Integer> bfs(int start) {
        boolean[] visited = new boolean[adj.size()];
        List<Integer> answer = new ArrayList<>();
        Queue<Integer> queue = new LinkedList<>();

        visited[start] = true;                 // mark when added to the queue
        queue.add(start);
        int step = 0;
        while (!queue.isEmpty()) {
            int vertex = queue.remove();       // front of the queue
            answer.add(vertex);
            for (int neighbour : adj.get(vertex)) {
                if (!visited[neighbour]) {
                    visited[neighbour] = true;
                    queue.add(neighbour);
                }
            }
            step++;
            if (TRACE) {
                System.out.println("  step " + step + ": removed " + vertex + ", queue is now " + queue
                        + ", answer so far " + answer);
            }
        }
        return answer;
    }

    // ------------------------------------------------------------------
    // Part A, function 3: Depth First Search with recursion
    // ------------------------------------------------------------------
    static List<Integer> dfs(int start) {
        boolean[] visited = new boolean[adj.size()];
        List<Integer> answer = new ArrayList<>();
        dfsHelper(start, visited, answer);
        return answer;
    }

    // Recursive part: mark the vertex, add it to the answer, then go deeper
    static void dfsHelper(int vertex, boolean[] visited, List<Integer> answer) {
        visited[vertex] = true;
        answer.add(vertex);
        for (int neighbour : adj.get(vertex)) {
            if (!visited[neighbour]) {
                dfsHelper(neighbour, visited, answer);
            }
        }
    }

    // ------------------------------------------------------------------
    // Part B: count islands; the grid itself is never changed
    // ------------------------------------------------------------------
    static int numIslands(char[][] grid) {
        if (grid.length == 0) {
            return 0;
        }
        int rows = grid.length;
        int cols = grid[0].length;
        boolean[][] visited = new boolean[rows][cols];    // separate from the grid
        int count = 0;

        for (int r = 0; r < rows; r++) {                  // row by row
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == '1' && !visited[r][c]) {
                    count++;
                    if (TRACE) {
                        marked.setLength(0);
                    }
                    markIsland(grid, visited, r, c);
                    if (TRACE) {
                        System.out.println("  island " + count + ": first found at (" + r + "," + c
                                + "), cells marked: " + marked.toString().trim());
                    }
                }
            }
        }
        return count;
    }

    // Recursive part: mark one land cell, then visit its up, down, left, right cells
    static void markIsland(char[][] grid, boolean[][] visited, int r, int c) {
        visited[r][c] = true;
        if (TRACE) {
            marked.append("(").append(r).append(",").append(c).append(") ");
        }
        int[] dr = {-1, 1, 0, 0};                         // up, down, left, right
        int[] dc = {0, 0, -1, 1};
        for (int d = 0; d < 4; d++) {
            int nr = r + dr[d];
            int nc = c + dc[d];
            boolean inside = nr >= 0 && nr < grid.length && nc >= 0 && nc < grid[0].length;
            if (inside && grid[nr][nc] == '1' && !visited[nr][nc]) {   // inside check comes first
                markIsland(grid, visited, nr, nc);
            }
        }
    }

    // ------------------------------------------------------------------
    // Test runners
    // ------------------------------------------------------------------
    static int passed = 0;
    static int total = 0;

    static void begin(String title) {
        total++;
        System.out.println("Test " + total + " [" + title + "]");
    }

    static void end(boolean ok) {
        if (ok) {
            passed++;
        }
        System.out.println("   Result : " + (ok ? "PASS" : "FAIL"));
        System.out.println();
    }

    static String join(List<Integer> list) {
        StringBuilder sb = new StringBuilder();
        for (int x : list) {
            sb.append(sb.length() > 0 ? " " : "").append(x);
        }
        return sb.toString();
    }

    static void testTraversal(String title, String name, boolean useBfs, int start, String expected) {
        begin(title);
        String actual = join(useBfs ? bfs(start) : dfs(start));
        System.out.println("   " + name + "(" + start + ") : " + actual + "   (expected " + expected + ")");
        end(actual.equals(expected));
    }

    static void sampleGraph() {
        createGraph(6);
        int[][] edges = {{0, 1}, {0, 2}, {1, 3}, {2, 3}, {3, 4}};
        for (int[] e : edges) {
            addEdge(e[0], e[1]);
        }
    }

    static void testIslands(String[] rows, int expected) {
        char[][] grid = new char[rows.length][];
        char[][] copy = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) {
            grid[i] = rows[i].toCharArray();
            copy[i] = rows[i].toCharArray();
        }
        begin("Islands");
        System.out.println("   grid rows : " + String.join(" / ", rows));
        int actual = numIslands(grid);
        boolean unchanged = Arrays.deepEquals(grid, copy);
        System.out.println("   numIslands : " + actual + "   (expected " + expected + ")");
        System.out.println("   grid unchanged : " + unchanged);
        end(actual == expected && unchanged);
    }

    public static void main(String[] args) {
        // Optional: run with the argument "trace" to print the dry-run rows.
        if (args.length > 0 && args[0].equals("trace")) {
            TRACE = true;
            sampleGraph();
            System.out.println("=== Dry run: bfs(0) on the sample graph ===");
            System.out.println("  start: queue is [0]");
            bfs(0);
            System.out.println("=== Dry run: numIslands on the sample grid ===");
            numIslands(new char[][]{"11000".toCharArray(), "11000".toCharArray(),
                    "00100".toCharArray(), "00011".toCharArray()});
            return;
        }

        System.out.println("===== Part A: BFS and DFS =====");
        System.out.println();
        sampleGraph();
        System.out.println("Adjacency list of the sample graph (edges 0-1, 0-2, 1-3, 2-3, 3-4):");
        printGraph();
        System.out.println();

        testTraversal("Graph bfs(0)", "bfs", true, 0, "0 1 2 3 4");
        testTraversal("Graph dfs(0)", "dfs", false, 0, "0 1 3 2 4");
        testTraversal("Graph bfs(3)", "bfs", true, 3, "3 1 2 4 0");
        testTraversal("Graph dfs(3)", "dfs", false, 3, "3 1 0 2 4");

        begin("Graph isolated vertex 5: bfs(5) and dfs(5)");
        String b5 = join(bfs(5));
        String d5 = join(dfs(5));
        System.out.println("   bfs(5) : " + b5 + "   dfs(5) : " + d5 + "   (expected 5 and 5)");
        end(b5.equals("5") && d5.equals("5"));

        createGraph(3);                                  // 3 vertices, no edges
        testTraversal("Graph 3 vertices, no edges: bfs(1)", "bfs", true, 1, "1");

        createGraph(4);                                  // path 0-1-2-3
        addEdge(0, 1);
        addEdge(1, 2);
        addEdge(2, 3);
        begin("Graph path 0-1-2-3: bfs(0) and dfs(0)");
        String bp = join(bfs(0));
        String dp = join(dfs(0));
        System.out.println("   bfs(0) : " + bp + "   dfs(0) : " + dp + "   (expected 0 1 2 3 for both)");
        end(bp.equals("0 1 2 3") && dp.equals("0 1 2 3"));

        System.out.println("===== Part B: Number of islands =====");
        System.out.println();
        testIslands(new String[]{"11110", "11010", "11000", "00000"}, 1);
        testIslands(new String[]{"11000", "11000", "00100", "00011"}, 3);
        testIslands(new String[]{"000", "000"}, 0);
        testIslands(new String[]{"10", "01"}, 2);
        testIslands(new String[]{"101", "111"}, 1);
        testIslands(new String[]{"1"}, 1);

        System.out.println("===== Summary: " + passed + " / " + total + " tests passed =====");
    }
}