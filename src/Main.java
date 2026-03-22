import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Main {

    static final int MAX_GENS = 1000;
    static final long[] SEEDS = {42, 46, 48, 50, 52};

    static final int N = 100;
    static final double ER_P = 0.2;
//    static final double ER_P = 0.05;
    static final long GRAPH_SEED = 42;
//    static final long GRAPH_SEED = 46;
//    static final long GRAPH_SEED = 48;

    static final String RUN_PREFIX = "run";

    public static void main(String[] args) {
        double p = 0.05;
        ColourUpdater updater = new GreedyColourUpdater();
//        ColourUpdater updater = new RandomnessFirstUpdater(p);
//          ColourUpdater updater = new MemoryZeroUpdater(p);
//        ColourUpdater updater = new MinConflictsUpdater();
        int[] colours = new int[]{3, 4, 5, 6, 7, 8, 9, 10};

        GraphFactory factory = () -> Graph.createER(N, ER_P, new Random(GRAPH_SEED));

        for (int c : colours) {
            String runPrefix = RUN_PREFIX + "_c" + c;
            runSim(runPrefix, factory, N, c, updater);
        }
    }

    static void runSim(String runPrefix, GraphFactory factory,
                                               int n, int numcolours, ColourUpdater updater) {
        System.out.printf("%s \n updater=%s \n colours=%d \n seeds=%d%n",
                runPrefix, updater.getName(), numcolours, SEEDS.length);

        int[][] histories = new int[SEEDS.length][];
        int converged = 0;
        int totalGenToConverge = 0;

        Path outDir = Paths.get("visualiser", "data");
        try {
            Files.createDirectories(outDir);

            for (int i = 0; i < SEEDS.length; i++) {
                long seed = SEEDS[i];
                Graph graph = factory.create();
                Simulation sim = new Simulation(
                        graph,
                        n,
                        updater,
                        numcolours,
                        MAX_GENS,
                        new Random(seed),
                        seed
                );

                int[] history = sim.run();
                histories[i] = history;

                int last = history[history.length - 1];
                if (last == 0) {
                    converged++;
                    totalGenToConverge += (history.length - 1);
                }

                String runName = runPrefix + "_seed" + seed;
                writeConflictsCsv(outDir.resolve(runName + "_conflicts.csv"), history);
                writeTopologyJson(outDir.resolve(runName + "_initial.json"), graph, sim.getInitialcolours(), "initial", numcolours, updater.getName());
                writeTopologyJson(outDir.resolve(runName + "_final.json"), graph, sim.getCurrentcolours(), "final", numcolours, updater.getName());
            }

            writeAcrossSeedsCsv(outDir.resolve(runPrefix + "_across_seeds_conflicts.csv"), histories, SEEDS);

            System.out.printf("Converged: %d/%d seeds", converged, SEEDS.length);
            if (converged > 0) {
                System.out.printf(" | Avg gen to converge: %.1f", (double) totalGenToConverge / converged);
            }
            System.out.println();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    static void writeConflictsCsv(Path csvPath, int[] history) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("generation,conflicts\n");
        for (int g = 0; g < history.length; g++) {
            sb.append(g).append(',').append(history[g]).append('\n');
        }
        Files.writeString(csvPath, sb.toString());
    }

    static void writeAcrossSeedsCsv(Path csvPath, int[][] histories, long[] seeds) throws IOException {
        int maxLen = 0;
        for (int[] h : histories) {
            if (h != null && h.length > maxLen) maxLen = h.length;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("generation,avg_conflicts,std_conflicts,active_runs\n");

        for (int g = 0; g < maxLen; g++) {
            double sum = 0.0;
            double sumSq = 0.0;
            int active = 0;

            for (int[] h : histories) {
                if (h == null) continue;
                int value = (g < h.length) ? h[g] : 0;
                sum += value;
                sumSq += value * value;
                active++;
            }

            double mean = active > 0 ? sum / active : 0.0;
            double variance = active > 0 ? (sumSq / active) - (mean * mean) : 0.0;
            if (variance < 0) variance = 0;
            double std = Math.sqrt(variance);

            sb.append(g).append(',')
              .append(String.format(Locale.US, "%.6f", mean)).append(',')
              .append(String.format(Locale.US, "%.6f", std)).append(',')
              .append(active).append('\n');
        }

        Files.writeString(csvPath, sb.toString());
    }

    static void writeTopologyJson(Path jsonPath, Graph graph, int[] colours,
                                  String stage, int numcolours, String updaterName) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"meta\": {\n");
        sb.append("    \"stage\": \"").append(stage).append("\",\n");
        sb.append("    \"numVertices\": ").append(graph.getNumVertices()).append(",\n");
        sb.append("    \"numEdges\": ").append(graph.getEdges().size()).append(",\n");
        sb.append("    \"maxDegree\": ").append(graph.getMaxDegree()).append(",\n");
        sb.append("    \"numcolours\": ").append(numcolours).append(",\n");
        sb.append("    \"updater\": \"").append(updaterName).append("\"\n");
        sb.append("  },\n");

        sb.append("  \"nodes\": [\n");
        for (int i = 0; i < graph.getNumVertices(); i++) {
            sb.append("    {\"id\": ").append(i)
              .append(", \"colour\": ").append(colours[i]).append("}");
            if (i < graph.getNumVertices() - 1) sb.append(',');
            sb.append('\n');
        }
        sb.append("  ],\n");

        List<Edge> edges = graph.getEdges();
        sb.append("  \"edges\": [\n");
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            sb.append("    {\"source\": ").append(e.getSource())
              .append(", \"target\": ").append(e.getTarget()).append("}");
            if (i < edges.size() - 1) sb.append(',');
            sb.append('\n');
        }
        sb.append("  ]\n");
        sb.append("}\n");

        Files.writeString(jsonPath, sb.toString());
    }

    @FunctionalInterface
    interface GraphFactory { Graph create(); }
}
