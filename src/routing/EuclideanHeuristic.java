package routing;

import graph.Graph;
import graph.Node;

/**
 * Euclidean distance heuristic for A* search
 * 
 * Uses straight-line (great circle) distance as lower bound
 * Admissible but not very tight - provides basic speedup
 */
public class EuclideanHeuristic implements Heuristic {

    private final Graph graph;

    private static final double EARTH_RADIUS_CM = 637100000.0;

    public EuclideanHeuristic(Graph graph) {
        this.graph = graph;
    }

    @Override
    public long estimate(int nodeId, int targetId, double weight) {
        Node from = graph.getNode(nodeId);
        Node to = graph.getNode(targetId);

        double lat1 = Math.toRadians(from.getLatitude());
        double lat2 = Math.toRadians(to.getLatitude());
        double lon1 = Math.toRadians(from.getLongitude());
        double lon2 = Math.toRadians(to.getLongitude());

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(lat1) * Math.cos(lat2) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distanceCm = EARTH_RADIUS_CM * c;

        return (long) (weight * distanceCm);
    }
}
