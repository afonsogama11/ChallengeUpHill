package com.server.UpHill;

import java.util.*;

/**
 * Main graph storage using an Adjacency List.
 * Methods are synchronized to prevent issues with concurrent client sessions.
 */
public class Graph {

    private final Map<String, List<Edge>> adjacencyMap = new HashMap<>();

    /**
     * Checks if a node exists in the graph.
     * @param name Name of the node to check.
     * @return true if the node exists.
     */
    public synchronized boolean nodeExists(String name) {
        return adjacencyMap.containsKey(name);
    }

    /**
     * Add a new node to the graph if it doesn't already exist.
     * @param name Name of the node.
     * @return message for the client.
     */
    public synchronized String addNode(String name) {
        if (nodeExists(name)) return "ERROR: NODE ALREADY EXISTS";
        adjacencyMap.put(name, new ArrayList<>());
        return "NODE ADDED";
    }

    /**
     * Add directed edge between two existing nodes.
     * @param source Origin node.
     * @param destination Target node.
     * @param weight weight of the connection.
     * @return message for the client.
     */
    public synchronized String addEdge(String source, String destination, int weight) {
        if (!nodeExists(source) || !nodeExists(destination)) return "ERROR: NODE NOT FOUND";
        adjacencyMap.get(source).add(new Edge(destination, weight));
        return "EDGE ADDED";
    }

    /**
     * Remove a node and all associated edges.
     * @param name The name of the node to be deleted.
     * @return message for the client.
     */
    public synchronized String removeNode(String name) {
        if (!nodeExists(name)) return "ERROR: NODE NOT FOUND";

        // Remove the node and its outgoing edges
        adjacencyMap.remove(name);

        // Remove any edges pointing to the deleted node so we don't have dangling refs
        for (List<Edge> edges : adjacencyMap.values()) {
            edges.removeIf(edge -> edge.getDestination().equals(name));
        }
        return "NODE REMOVED";
    }

    /**
     * Remove a specific edge between source and destination.
     * @param source Origin node.
     * @param destination Target node.
     * @return message for the client.
     */
    public synchronized String removeEdge(String source, String destination) {
        if (!nodeExists(source) || !nodeExists(destination)) return "ERROR: NODE NOT FOUND";
        // The lambda predicate to find and remove edges whose destination matches the target.
        adjacencyMap.get(source).removeIf(edge -> edge.getDestination().equals(destination));
        return "EDGE REMOVED";
    }

    /**
     * outgoing edges of a specific node.
     * @param nodeName The node to query.
     * @return A list of edges or an empty list if none exist.
     */
    public synchronized List<Edge> getEdges(String nodeName) {
        return adjacencyMap.getOrDefault(nodeName, Collections.emptyList());
    }

    /** @return A set containing all node names currently in the graph. */
    public synchronized Set<String> getAllNodeNames() {
        return adjacencyMap.keySet();
    }

}
