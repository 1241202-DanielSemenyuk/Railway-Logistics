package UI;

import Controller.MinimalBackboneController;
import graph.Graph;
import graph.Line;
import graph.MapGraph;
import graph.RailNetwork;
import graph.Station;

/**
 * UI for USEI12 - Minimal Backbone Network.
 */
public class MinimalBackboneUI {

    private Graph<Station, Line> railNetwork;

    public MinimalBackboneUI() {
        this.railNetwork = new MapGraph<>(false);
    }

    public MinimalBackboneUI(Graph<Station, Line> railNetwork) {
        this.railNetwork = railNetwork;
    }

    public void run() {
        System.out.println("\n===============================================");
        System.out.println("      USEI12 - Minimal Backbone Network        ");
        System.out.println("===============================================");

        // Fallback: If the graph passed from Bootstrap is empty, use the central RailNetwork singleton.
        if (railNetwork.numVertices() == 0) {
            System.out.println("Network not loaded (Graph is empty). Retrieving data from RailNetwork singleton...");
            this.railNetwork = RailNetwork.getInstance().getUndirectedGraph();
        }

        if (railNetwork.numVertices() == 0) {
            System.out.println("Error: Rail network is still empty.");
            System.out.println("Please check that `stations.csv` and `lines.csv` exist in `src/main/java/graph/` and are formatted correctly.");
            return;
        }

        MinimalBackboneController controller = new MinimalBackboneController(railNetwork);
        String outputPath = "output/minimal_backbone.svg";

        System.out.println("Calculating Minimum Spanning Tree (Kruskal's Algorithm)...");
        System.out.println("Generating visualization (DOT + SVG)...");

        long startTime = System.nanoTime();
        boolean success = controller.generateMinimalBackbone(outputPath);
        long endTime = System.nanoTime();

        if (success) {
            System.out.println("\n[SUCCESS] Minimal Backbone Network generated.");
            System.out.println("Output file: " + outputPath);
            System.out.println("Execution time: " + (endTime - startTime) / 1_000_000 + " ms");
        } else {
            System.out.println("\n[FAILURE] Could not generate the backbone network.");
            System.out.println("-------------------------------------------------------------");
            System.out.println("CRITICAL ERROR: GraphViz ('neato') executable not found or IO error.");
            System.out.println("-------------------------------------------------------------");
        }

        System.out.println("===============================================\n");
    }
}
