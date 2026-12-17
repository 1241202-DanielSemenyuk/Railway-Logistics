package graph;

/**
 * DTO representing the centrality analysis results for a specific station.
 * Stores normalized metrics [0,1] and the final HubScore.
 * Implements Comparable to allow sorting by HubScore (descending).
 */
public class HubResult implements Comparable<HubResult> {

    private final Station station;
    private final double degree;            // Normalized Degree [0,1]
    private final double strength;          // Normalized Strength [0,1]
    private final double betweenness;       // Normalized Betweenness [0,1]
    private final double harmonicCloseness; // Normalized Harmonic Closeness [0,1]
    private final double hubScore;          // Final Score [0,1]

    /**
     * Creates a result object with normalized metrics.
     *
     * @param station           The station analyzed
     * @param degree            Normalized degree
     * @param strength          Normalized strength
     * @param betweenness       Normalized betweenness
     * @param harmonicCloseness Normalized harmonic closeness
     * @param hubScore          Calculated hub score
     */
    public HubResult(Station station, double degree, double strength,
                     double betweenness, double harmonicCloseness, double hubScore) {
        this.station = station;
        this.degree = degree;
        this.strength = strength;
        this.betweenness = betweenness;
        this.harmonicCloseness = harmonicCloseness;
        this.hubScore = hubScore;
    }

    public Station getStation() {
        return station;
    }

    public double getDegree() {
        return degree;
    }

    public double getStrength() {
        return strength;
    }

    public double getBetweenness() {
        return betweenness;
    }

    public double getHarmonicCloseness() {
        return harmonicCloseness;
    }

    public double getHubScore() {
        return hubScore;
    }

    @Override
    public int compareTo(HubResult other) {
        // Sort by HubScore descending
        return Double.compare(other.hubScore, this.hubScore);
    }

    @Override
    public String toString() {
        return String.format(
                "Station: %-20s | Score: %.4f | Deg(N): %.4f | Str(N): %.4f | Betw(N): %.4f | Harm(N): %.4f",
                station.getName(), hubScore, degree, strength, betweenness, harmonicCloseness);
    }
}
