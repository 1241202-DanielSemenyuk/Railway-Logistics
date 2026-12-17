package Controller;

import graph.Graph;
import graph.Line;
import graph.MinimalBackboneNetwork;
import graph.Station;

import java.io.File;
import java.io.IOException;

/**
 * Controller for USEI12 - Minimal Backbone Network.
 */
public class MinimalBackboneController {

    private final Graph<Station, Line> railNetwork;

    public MinimalBackboneController(Graph<Station, Line> railNetwork) {
        this.railNetwork = railNetwork;
    }

    /**
     * Executes the minimal backbone logic and saves the result to an SVG file.
     *
     * @param outputFileName The path where the SVG file should be saved (e.g., "output/backbone.svg").
     * @return true if successful, false otherwise.
     */
    public boolean generateMinimalBackbone(String outputFileName) {
        System.out.println("Computing Minimal Backbone Network (MST)...");

        MinimalBackboneNetwork backboneAlg = new MinimalBackboneNetwork(railNetwork);

        // 1. Compute the MST
        Graph<Station, Line> mst = backboneAlg.computeMST();
        System.out.println("MST Computed. Vertices: " + mst.numVertices() + ", Edges: " + mst.numEdges());

        // 2. Generate DOT content
        String dotContent = backboneAlg.generateDOT(mst);

        // 3. Generate SVG
        File outputFile = new File(outputFileName);

        try {
            backboneAlg.generateSVG(dotContent, outputFileName);
            System.out.println("SVG successfully generated at: " + outputFile.getAbsolutePath());
            return true;
        } catch (IOException e) {
            System.err.println("Error generating SVG: " + e.getMessage());
            return false;
        }
    }
}
