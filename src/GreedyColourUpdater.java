import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class GreedyColourUpdater implements ColourUpdater {
    @Override
    public String getName() { return "Greedy"; }

    @Override
    public int selectcolour(int agentId, List<Agent> agents,
                           Graph graph, int numcolours, Random random) {
        Set<Integer> neighborcolours = new HashSet<>();
        for (int nid : graph.getNeighbors(agentId))
            neighborcolours.add(agents.get(nid).getcolour());

        for (int c = 0; c < numcolours; c++)
            if (!neighborcolours.contains(c)) return c;

        // All colours conflicted so pick random 
        return random.nextInt(numcolours);
    }
}