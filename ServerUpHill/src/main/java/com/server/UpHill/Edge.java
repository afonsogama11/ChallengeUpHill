package com.server.UpHill;

/**
 * Represents a weighted directed edge in the graph.
 */
public class Edge {

    private final String destination;
    private final int weight;

    /**
     * New Edge.
     * @param destination The name of the target node.
     * @param weight The numerical weight of the connection.
     */
    public Edge(String destination, int weight){
        this.destination = destination;
        this.weight = weight;
    }


    public String getDestination() {
        return destination;
    }


    public int getWeight() {
        return weight;
    }
}
