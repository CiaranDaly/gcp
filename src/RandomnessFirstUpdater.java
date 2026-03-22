import java.util.*;

/**
 * Pick a random colour with probability p.
 * Otherwise it applies a greedy or min-conflict 
 */
public class RandomnessFirstUpdater implements ColourUpdater {
    private final double p;

    public RandomnessFirstUpdater(double p) {
        if (p < 0 || p > 1) throw new IllegalArgumentException("p must be in [0,1]");
        this.p = p;
    }

    @Override
    public String getName() {
        return String.format("RandomnessFirst(p=%.2f)", p);
    }

    @Override
    public int selectcolour(int agentId, List<Agent> agents,
                           Graph graph, int numcolours, Random random) {
        if (random.nextDouble() < p) {
            return random.nextInt(numcolours);
        }

        Set<Integer> neighbors = graph.getNeighbors(agentId);
        int[] conflictCount = new int[numcolours];
        for (int nid : neighbors) {
            conflictCount[agents.get(nid).getcolour()]++;
        }

        for (int c = 0; c < numcolours; c++) {
            if (conflictCount[c] == 0) return c;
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
