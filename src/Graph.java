import java.util.*;

/**
 * Represents the graph topology G(V,E).
 */
public class Graph {
    private final int numVertices;
    private final List<Set<Integer>> adjacencyList;
    private final List<Edge> edges;
    private final Random random;

    public Graph(int numVertices) {
        this(numVertices, new Random());
    }

    public Graph(int numVertices, Random random) {
        this.numVertices = numVertices;
        this.adjacencyList = new ArrayList<>(numVertices);
        this.edges = new ArrayList<>();
        this.random = random;

        for (int i = 0; i < numVertices; i++) {
            adjacencyList.add(new HashSet<>());
        }
    }

    public void addEdge(int v1, int v2) {
        if (v1 < 0 || v1 >= numVertices || v2 < 0 || v2 >= numVertices) {
            throw new IllegalArgumentException("Invalid vertex");
        }

        if (v1 == v2 || adjacencyList.get(v1).contains(v2)) {
            return;
        }

        adjacencyList.get(v1).add(v2);
        adjacencyList.get(v2).add(v1);
        edges.add(new Edge(v1, v2));
    }

    public void removeEdge(int v1, int v2) {
        adjacencyList.get(v1).remove(v2);
        adjacencyList.get(v2).remove(v1);
        edges.removeIf(e ->
                (e.getSource() == v1 && e.getTarget() == v2) ||
                        (e.getSource() == v2 && e.getTarget() == v1));
    }

    public boolean hasEdge(int v1, int v2) {
        return adjacencyList.get(v1).contains(v2);
    }

    public Set<Integer> getNeighbors(int vertex) {
        return new HashSet<>(adjacencyList.get(vertex));
    }

    public int getNumVertices() {
        return numVertices;
    }

    public List<Edge> getEdges() {
        return new ArrayList<>(edges);
    }

    public int getDegree(int vertex) {
        return adjacencyList.get(vertex).size();
    }

    public int getAverageDegree() {
        int totalDegree = 0;
        for (int i = 0; i < numVertices; i++) {
            totalDegree += adjacencyList.get(i).size();
        }
        return totalDegree / numVertices;
    }

    public int getMaxDegree() {
        int max = 0;
        for (int i = 0; i < numVertices; i++)
            max = Math.max(max, adjacencyList.get(i).size());
        return max;
    }

    /**
     *
     * @param numVertices |V| number of vertices
     * @param p edge probability
     * @param random random generator
     * @return
     */
    public static Graph createER(int numVertices, double p, Random random) {
        if (p < 0 || p > 1) { // Ensure it is within the range [0, 1]
            return null;
        }

        Graph graph = new Graph(numVertices, random);
        for (int i = 0; i < numVertices; i++) {
            for (int j = i + 1; j < numVertices; j++) {
                if (random.nextDouble() < p) {
                    graph.addEdge(i, j);
                }
            }
        }
        return graph;
    }
}
