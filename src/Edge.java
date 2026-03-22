/**
 * Represents an edge between two vertices in the graph
 */
public class Edge {
    private final int source;
    private final int target;
    
    public Edge(int source, int target) {
        this.source = source;
        this.target = target;
    }
    
    public int getSource() {
        return source;
    }
    
    public int getTarget() {
        return target;
    }
    
    @Override
    public String toString() {
        return String.format("(%d, %d)", source, target);
    }
}
