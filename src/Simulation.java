import java.util.*;

public class Simulation {
    private final Graph graph;
    private final List<Agent> agents;
    private final int[] initialcolours;
    private final ColourUpdater updater;
    private final int numcolours;
    private final int maxGenerations;
    private final Random random;

    public Simulation(Graph graph, int n, ColourUpdater updater, int numcolours, int maxGenerations, Random random, long seed) {
        this.graph = graph;
        this.updater = updater;
        this.numcolours = numcolours;
        this.maxGenerations = maxGenerations;
        this.random = random;
        this.agents = new ArrayList<>(n);
        this.initialcolours = new int[n];
        // Randomly assign colours to each node 
        for (int i = 0; i < n; i++) {
            int colour = random.nextInt(numcolours);
            agents.add(new Agent(i, colour));
            initialcolours[i] = colour;
        }
    }

    /**
     * Runs the simulation, returns an array of conflict counts per generation.
      * Stops early if a proper colouring is found (0 conflicts).
     */
    public int[] run() {
        int[] conflictHistory = new int[maxGenerations + 1];
        System.out.println(graph.getAverageDegree());
        for (int gen = 0; gen <= maxGenerations; gen++) {
            updateConflicts();
            int conflicts = countConflicts();
            conflictHistory[gen] = conflicts;
            if (conflicts == 0) {
                return Arrays.copyOf(conflictHistory, gen + 1); // converged, return conflicts up to this point
            }
            updatecolours();
        }
        return conflictHistory; // did not converge
    }

    private void updateConflicts() {
        for (int i = 0; i < agents.size(); i++) {
            boolean conflict = false;
            for (int nid : graph.getNeighbors(i))
                if (agents.get(nid).getcolour() == agents.get(i).getcolour()) {
                    conflict = true; break;
                }
            agents.get(i).setInConflict(conflict);
        }
    }

    private int countConflicts() {
        int count = 0;
        for (Edge e : graph.getEdges())
            if (agents.get(e.getSource()).getcolour() == agents.get(e.getTarget()).getcolour())
                count++;
        return count;
    }

    private void updatecolours() {
        List<Integer> order = new ArrayList<>(agents.size());
        for (int i = 0; i < agents.size(); i++) order.add(i);
        Collections.shuffle(order, random);
        for (int id : order) {
            if (agents.get(id).isInConflict())
                agents.get(id).setcolour(
                        updater.selectcolour(id, agents, graph, numcolours, random)
                );
        }
    }

    public int[] getInitialcolours() {
        return Arrays.copyOf(initialcolours, initialcolours.length);
    }

    public int[] getCurrentcolours() {
        int[] colours = new int[agents.size()];
        for (int i = 0; i < agents.size(); i++) {
            colours[i] = agents.get(i).getcolour();
        }
        return colours;
    }
}