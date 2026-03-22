import java.util.*;

/**
 * Picks the colour that minimises the number of conflicts with neighbours.
 */
public class MinConflictsUpdater implements ColourUpdater {
    @Override
    public String getName() { return "MinConflicts"; }

    @Override
    public int selectcolour(int agentId, List<Agent> agents,
                           Graph graph, int numcolours, Random random) {
        Set<Integer> neighbors = graph.getNeighbors(agentId);

        // Count how many neighbours use each colour
        int[] conflictCount = new int[numcolours];
        for (int nid : neighbors)
            conflictCount[agents.get(nid).getcolour()]++;

        // Find the minimum conflict count
        int minConflicts = Integer.MAX_VALUE;
        for (int c = 0; c < numcolours; c++)
            if (conflictCount[c] < minConflicts) minConflicts = conflictCount[c];

        // Collect all colours with that minimum
        List<Integer> best = new ArrayList<>();
        for (int c = 0; c < numcolours; c++)
            if (conflictCount[c] == minConflicts) best.add(c);

        return best.get(random.nextInt(best.size()));
    }
}
