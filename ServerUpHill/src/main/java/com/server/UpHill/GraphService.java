package com.server.UpHill;

import java.util.*;

/**
 * Service class that handles graph algorithms.
 */
public class GraphService {

    /**
     * Helper for PriorityQueue sorting
     * "Comparable" to allow the queue to prioritize the shortest distance.
     */
    private static class NodeDistance implements Comparable<NodeDistance> {
        String name;
        int dist;

        NodeDistance(String name, int dist) {
            this.name = name;
            this.dist = dist;
        }

        @Override
        public int compareTo(NodeDistance o) {
            return Integer.compare(this.dist, o.dist);
        }
    }

    /**
     * Core of the Dijkstra algorithm
     * @param graph graph data structure.
     * @param source Starting node name.
     * @return A map where keys are node names and values are the shortest distances.
     */
    private Map<String, Integer> calculateDistances(Graph graph, String source) {
        Map<String, Integer> distances = new HashMap<>();

        // Start everything at "infinity"
        for (String node : graph.getAllNodeNames()) {
            distances.put(node, Integer.MAX_VALUE);
        }
        distances.put(source, 0);

        PriorityQueue<NodeDistance> queue = new PriorityQueue<>();
        queue.add(new NodeDistance(source, 0));

        while (!queue.isEmpty()) {
            NodeDistance entryFromPool = queue.poll();
            String currentNode = entryFromPool.name;

            // if already found a better path, skip
            if (entryFromPool.dist > distances.get(currentNode)) continue;

            for (Edge edge : graph.getEdges(currentNode)) {
                String neighbor = edge.getDestination();
                int newDist = distances.get(currentNode) + edge.getWeight();
                // update distance if a shorter path is discovered
                if (newDist < distances.get(neighbor)) {
                    distances.put(neighbor, newDist);
                    queue.add(new NodeDistance(neighbor, newDist));
                }
            }
        }
        return distances;
    }

    /**
     * Finds the shortest distance between two nodes
     * @param graph graph data structur.
     * @param source name of the starting node.
     * @param destination  ame of the target node to find the distance to.
     * @return a representing the shortest distance.
     */
    public String shortestPath(Graph graph, String source, String destination) {
        if (!graph.nodeExists(source) || !graph.nodeExists(destination)) return "ERROR: NODE NOT FOUND";
        if (source.equals(destination)) return "0";

        Map<String, Integer> dists = calculateDistances(graph, source);
        return String.valueOf(dists.get(destination));
    }

    /**
     * Finds all nodes whose shortest path from the source is strictly less than the specified weight limit.
     *  @param graph graph data structur.
     * @param weightLimit The maximum distance.
     * @param source The name of the starting node.
     * @return A comma-separated string of node names sorted alphabetically, or an error message.
     */
    public String closerThan(Graph graph, int weightLimit, String source) {
        if (!graph.nodeExists(source)) return "ERROR: NODE NOT FOUND";

        Map<String, Integer> dists = calculateDistances(graph, source);
        List<String> result = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : dists.entrySet()) {
            String node = entry.getKey();
            int d = entry.getValue();

            // Filter´s: not the source, within limit, and reachable
            if (!node.equals(source) && d < weightLimit && d != Integer.MAX_VALUE) {
                result.add(node);
            }
        }

        Collections.sort(result); // Alphabetical sort
        return String.join(",", result);
    }
}