package routing;

import graph.Edge;
import graph.Graph;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * A* search algorithm with pluggable heuristics
 * 
 * Uses f(n) = g(n) + h(n) where:
 * - g(n) = actual cost from source to n
 * - h(n) = heuristic estimate from n to target
 */
public class AStar {

    private final Graph graph;
    private final Heuristic heuristic;
    private int visitedCount = 0;

    /**
     * Entry in the priority queue for A* algorithm
     * Ordered by f = g + h (total estimated cost)
     */
    private static class AStarEntry implements Comparable<AStarEntry> {
        final int nodeId;
        final long gCost;
        final long fCost;

        AStarEntry(int nodeId, long gCost, long fCost) {
            this.nodeId = nodeId;
            this.gCost = gCost;
            this.fCost = fCost;
        }

        @Override
        public int compareTo(AStarEntry other) {
            return Long.compare(this.fCost, other.fCost);
        }
    }

    public AStar(Graph graph, Heuristic heuristic) {
        this.graph = graph;
        this.heuristic = heuristic;
    }

    /**
     * Computes shortest path from source to target using A*
     * 
     * @param sourceId Source node ID
     * @param targetId Target node ID
     * @param weight   Weight between 0 and 1 (1.0 = distance only, 0.0 = elevation
     *                 only)
     * @return RouteResult containing path and costs, or null if unreachable
     */
    public RouteService.RouteResult computeRoute(int sourceId, int targetId, double weight) {
        int nodeCount = graph.getNodeCount();
        long[] gCosts = new long[nodeCount];
        int[] parents = new int[nodeCount];
        boolean[] visited = new boolean[nodeCount];

        Arrays.fill(gCosts, Long.MAX_VALUE);
        Arrays.fill(parents, -1);

        gCosts[sourceId] = 0;
        long hSource = heuristic.estimate(sourceId, targetId, weight);

        PriorityQueue<AStarEntry> pq = new PriorityQueue<>();
        pq.add(new AStarEntry(sourceId, 0, hSource));

        visitedCount = 0;

        while (!pq.isEmpty()) {
            AStarEntry current = pq.poll();
            int currentNode = current.nodeId;

            if (currentNode == targetId) {
                return reconstructPath(sourceId, targetId, parents, gCosts[targetId], weight);
            }
            if (visited[currentNode]) {
                continue;
            }

            visited[currentNode] = true;
            visitedCount++;

            Edge[] edges = graph.getEdgeArray();
            int edgeStart = graph.getEdgeStart(currentNode);
            int edgeEnd = graph.getEdgeEnd(currentNode);

            for (int i = edgeStart; i < edgeEnd; i++) {
                Edge edge = edges[i];
                int neighbor = edge.getTargetNodeId();

                if (visited[neighbor]) {
                    continue;
                }

                long edgeCost = edge.getCost(weight);

                if (gCosts[currentNode] > Long.MAX_VALUE - edgeCost) {
                    continue;
                }

                long newGCost = gCosts[currentNode] + edgeCost;

                if (newGCost < gCosts[neighbor]) {
                    gCosts[neighbor] = newGCost;
                    parents[neighbor] = currentNode;
                    long hCost = heuristic.estimate(neighbor, targetId, weight);
                    long fCost = newGCost + hCost;
                    pq.add(new AStarEntry(neighbor, newGCost, fCost));
                }
            }
        }

        return null;
    }

    private RouteService.RouteResult reconstructPath(int sourceId, int targetId, int[] parents, long totalCost,
            double weight) {
        List<Integer> path = new ArrayList<>();
        int curr = targetId;

        long elevationGain = 0;

        while (curr != -1) {
            path.add(curr);
            if (curr == sourceId)
                break;

            int parent = parents[curr];
            if (parent != -1) {
                long edgeElevation = 0;
            }
            curr = parent;
        }

        Collections.reverse(path);

        long totalDistance = 0;
        long totalElevation = 0;

        for (int i = 0; i < path.size() - 1; i++) {
            int u = path.get(i);
            int v = path.get(i + 1);

            Edge[] edges = graph.getEdgeArray();
            int start = graph.getEdgeStart(u);
            int end = graph.getEdgeEnd(u);

            for (int k = start; k < end; k++) {
                if (edges[k].getTargetNodeId() == v) {
                    totalDistance += edges[k].getDistance();
                    long gain = edges[k].getElevationGain();
                    if (gain > 0) {
                        totalElevation += gain;
                    }
                    break;
                }
            }
        }

        return new RouteService.RouteResult(path, totalDistance, totalElevation);
    }

    public int getNodesExplored() {
        return visitedCount;
    }
}
