import java.util.List;
import java.util.Random;

public interface ColourUpdater {
    String getName();
    // Returns new colour for agentId given its neighbors colour
    int selectcolour(int agentId, List<Agent> agents, Graph graph, int numcolours, Random random);
}