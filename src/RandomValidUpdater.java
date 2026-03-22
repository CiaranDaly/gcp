import java.util.*;

/**
 * Picks a random colour that no neighbour currently uses.
 * Falls back to a random colour if all are taken.
 */
public class RandomValidUpdater implements ColourUpdater {
    @Override
    public String getName() { return "RandomValid"; }

    @Override
    public int selectcolour(int agentId, List<Agent> agents,
                           Graph graph, int numcolours, Random random) {
        Set<Integer> neighborcolours = new HashSet<>();
        for (int nid : graph.getNeighbors(agentId))
            neighborcolours.add(agents.get(nid).getcolour());

        List<Integer> free = new ArrayList<>();
        for (int c = 0; c < numcolours; c++)
            if (!neighborcolours.contains(c)) free.add(c);

        if (!free.isEmpty())
            return free.get(random.nextInt(free.size()));

        return random.nextInt(numcolours);
    }
}
