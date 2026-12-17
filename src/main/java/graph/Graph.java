package graph;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Predicate;

/**
 * Generic graph interface.
 * Defines the basic operations supported by a graph structure.
 *
 * @param <V> type of the vertices
 * @param <E> type of the edge weight
 */
public interface Graph<V, E> extends Cloneable {

    /**
     * Indicates whether the graph is directed.
     *
     * @return true if the graph is directed, false otherwise
     */
    boolean isDirected();

    /**
     * Returns the number of vertices in the graph.
     *
     * @return number of vertices
     */
    int numVertices();

    /**
     * Returns all vertices in the graph.
     *
     * @return list of vertices
     */
    ArrayList<V> vertices();

    /**
     * Checks if a vertex exists in the graph.
     *
     * @param vert vertex to check
     * @return true if the vertex exists, false otherwise
     */
    boolean validVertex(V vert);

    /**
     * Returns the key associated with a vertex.
     *
     * @param vert vertex
     * @return vertex key
     */
    int key(V vert);

    /**
     * Returns the vertex with the given key.
     *
     * @param key vertex key
     * @return vertex or null if not found
     */
    V vertex(int key);

    /**
     * Returns the first vertex that satisfies the given predicate.
     *
     * @param p predicate to apply
     * @return matching vertex or null if none found
     */
    V vertex(Predicate<V> p);

    /**
     * Returns the adjacent vertices of a given vertex.
     *
     * @param vert vertex
     * @return collection of adjacent vertices
     */
    Collection<V> adjVertices(V vert);

    /**
     * Returns the number of edges in the graph.
     *
     * @return number of edges
     */
    int numEdges();

    /**
     * Returns all edges in the graph.
     *
     * @return collection of edges
     */
    Collection<Edge<V, E>> edges();

    /**
     * Returns the edge between two vertices.
     *
     * @param vOrig origin vertex
     * @param vDest destination vertex
     * @return edge or null if it does not exist
     */
    Edge<V, E> edge(V vOrig, V vDest);

    /**
     * Returns the edge between two vertices using their keys.
     *
     * @param vOrigKey origin vertex key
     * @param vDestKey destination vertex key
     * @return edge or null if it does not exist
     */
    Edge<V, E> edge(int vOrigKey, int vDestKey);

    /**
     * Returns the out-degree of a vertex.
     *
     * @param vert vertex
     * @return out-degree
     */
    int outDegree(V vert);

    /**
     * Returns the in-degree of a vertex.
     *
     * @param vert vertex
     * @return in-degree
     */
    int inDegree(V vert);

    /**
     * Returns the outgoing edges of a vertex.
     *
     * @param vert vertex
     * @return collection of outgoing edges
     */
    Collection<Edge<V, E>> outgoingEdges(V vert);

    /**
     * Returns the incoming edges of a vertex.
     *
     * @param vert vertex
     * @return collection of incoming edges
     */
    Collection<Edge<V, E>> incomingEdges(V vert);

    /**
     * Adds a vertex to the graph.
     *
     * @param vert vertex to add
     * @return true if added, false otherwise
     */
    boolean addVertex(V vert);

    /**
     * Adds an edge to the graph.
     *
     * @param vOrig origin vertex
     * @param vDest destination vertex
     * @param weight edge weight
     * @return true if added, false otherwise
     */
    boolean addEdge(V vOrig, V vDest, E weight);

    /**
     * Removes a vertex from the graph.
     *
     * @param vert vertex to remove
     * @return true if removed, false otherwise
     */
    boolean removeVertex(V vert);

    /**
     * Removes an edge from the graph.
     *
     * @param vOrig origin vertex
     * @param vDest destination vertex
     * @return true if removed, false otherwise
     */
    boolean removeEdge(V vOrig, V vDest);

    /**
     * Creates a copy of the graph.
     *
     * @return cloned graph
     */
    Graph<V, E> clone();
}
