import java.util.*;

/**
 * Take any conflict-free colour if one exists,
 *  else choose random with probability p or min-conflicts with probability 1-p.
 */
public class MemoryZeroUpdater implements ColourUpdater {
    private final double p;

    public MemoryZeroUpdater(double p) {
        if (p < 0 || p > 1) throw new IllegalArgumentException("p must be in [0,1]");
        this.p = p;
    }

    @Override
    public String getName() {
        return String.format("Memory0(p=%.2f)", p);
    }

    @Override
    public int selectcolour(int agentId, List<Agent> agents,
                           Graph graph, int numcolours, Random random) {
        Set<Integer> neighbors = graph.getNeighbors(agentId);
        int[] conflictCount = new int[numcolours];
        for (int nid : neighbors) {
            conflictCount[agents.get(nid).getcolour()]++;
        }

        for (int c = 0; c < numcolours; c++) {
            if (conflictCount[c] == 0) return c;
        }

        if (random.nextDouble() < p) {
            return random.nextInt(numcolours);
        }

        int min = Integer.MAX_VALUE;
        for (int c = 0; c < numcolours; c++) {
            if (conflictCount[c] < min) min = conflictCount[c];
        }

        List<Integer> best = new ArrayList<>();
        for (int c = 0; c < numcolours; c++) {
            if (conflictCount[c] == min) best.add(c);
        }

        return best.get(random.nextInt(best.size()));
    }
}
