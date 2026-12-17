package UI;

import Controller.HubCentralityController;
import graph.HubResult;

import java.util.List;
import java.util.Locale;

/**
 * UI for USEI13 - Rail Hub Centrality Analysis.
 */
public class HubCentralityUI implements Runnable {

    private final HubCentralityController controller;

    public HubCentralityUI() {
        this.controller = new HubCentralityController();
    }

    @Override
    public void run() {
        System.out.println("\n--- USEI13 - Rail Hub Centrality Analysis ---");
        System.out.println("Calculating metrics (this may take a moment)...");

        List<HubResult> results = controller.getHubCentralityRanking();

        if (results.isEmpty()) {
            System.out.println("No data available or network is empty.");
            return;
        }

        printTable(results);
    }

    private void printTable(List<HubResult> results) {
        System.out.println("\nTop Hubs (Sorted by HubScore):");
        System.out.println("Score Formula: 0.35*Betw + 0.35*Harm + 0.30*Str");
        System.out.println("----------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-25s | %-8s | %-8s | %-8s | %-8s | %-8s%n",
                "Rank", "Station Name", "Score", "Deg(N)", "Str(N)", "Betw(N)", "Harm(N)");
        System.out.println("----------------------------------------------------------------------------------------------------------------");

        int rank = 1;
        for (HubResult r : results) {
            System.out.printf(Locale.US,
                    "%-6d | %-25s | %-8.4f | %-8.3f | %-8.3f | %-8.3f | %-8.3f%n",
                    rank++,
                    truncate(r.getStation().getName(), 25),
                    r.getHubScore(),
                    r.getDegree(),
                    r.getStrength(),
                    r.getBetweenness(),
                    r.getHarmonicCloseness()
            );
        }
        System.out.println("----------------------------------------------------------------------------------------------------------------");
    }


    private String truncate(String str, int width) {
        if (str.length() > width) {
            return str.substring(0, width - 3) + "...";
        }
        return str;
    }
}
