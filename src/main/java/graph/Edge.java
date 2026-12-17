package graph;

import java.util.Objects;

/**
 * Represents an edge in a graph.
 *
 * @param <V> type of the vertices
 * @param <E> type of the edge weight
 */
public class Edge<V, E> {

    /** Origin vertex */
    private V vOrig;

    /** Destination vertex */
    private V vDest;

    /** Edge weight */
    private E weight;

    /**
     * Creates an edge between two vertices.
     *
     * @param vOrig origin vertex
     * @param vDest destination vertex
     * @param weight edge weight
     */
    public Edge(V vOrig, V vDest, E weight) {
        this.vOrig = vOrig;
        this.vDest = vDest;
        this.weight = weight;
    }

    /**
     * Returns the origin vertex.
     *
     * @return origin vertex
     */
    public V getVOrig() {
        return vOrig;
    }

    /**
     * Returns the destination vertex.
     *
     * @return destination vertex
     */
    public V getVDest() {
        return vDest;
    }

    /**
     * Returns the edge weight.
     *
     * @return edge weight
     */
    public E getWeight() {
        return weight;
    }

    /**
     * Checks if two edges are equal.
     * Two edges are equal if they have the same origin and destination.
     *
     * @param o object to compare
     * @return true if edges are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Edge<?, ?> edge = (Edge<?, ?>) o;
        return Objects.equals(vOrig, edge.vOrig) &&
                Objects.equals(vDest, edge.vDest);
    }

    /**
     * Returns the hash code of the edge.
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(vOrig, vDest);
    }

    /**
     * Returns a string representation of the edge.
     *
     * @return string representation
     */
    @Override
    public String toString() {
        return String.format(
                "Edge{from=%s, to=%s, weight=%s}",
                vOrig, vDest, weight
        );
    }
}
