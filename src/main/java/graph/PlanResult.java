package graph;

import java.util.*;


/**
 * Represents the result of computing a directed upgrade plan for stations.
 *
 * <p>It contains either a topological order of stations (if no cycles exist)
 * or the strongly connected components that form cycles (if cycles exist).</p>
 */
public final class PlanResult {

    /** List of stations in topological order (valid only if no cycles exist) */
    private final List<Station> topologicalOrder;

    /** List of strongly connected components (cycles) if any exist */
    private final List<Set<Station>> cycles;

    /**
     * Constructs a PlanResult.
     *
     * @param topologicalOrder list of stations in upgrade order (empty if cycles exist)
     * @param cycles list of sets of stations involved in cycles (empty if no cycles)
     */
    public PlanResult(List<Station> topologicalOrder, List<Set<Station>> cycles) {
        this.topologicalOrder = topologicalOrder;
        this.cycles = cycles;
    }

    /** @return the topological order of stations */
    public List<Station> getTopologicalOrder() {
        return topologicalOrder;
    }

    /** @return the strongly connected components representing cycles */
    public List<Set<Station>> getCycles() {
        return cycles;
    }

    /** @return true if at least one cycle exists */
    public boolean hasCycles() {
        return cycles != null && !cycles.isEmpty();
    }

}

