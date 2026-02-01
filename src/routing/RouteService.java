package routing;

import graph.Graph;
import graph.Node;
import java.util.List;

/**
 * Service for computing bicycle routes with multiple algorithms
 * Supports: Dijkstra, A* (Euclidean), A* (ALT)
 */
public class RouteService {

    private final Graph graph;
    private final DijkstraWithPath dijkstra;
    private final AStar astarEuclidean;
    private final AStar astarALT;
    private final LandmarkProcessor landmarks;
    private final ALTHeuristic altHeuristic;
    private boolean altPreprocessed = false;

    public static final String ALGO_DIJKSTRA = "dijkstra";
    public static final String ALGO_ASTAR = "astar";
    public static final String ALGO_ALT = "alt";

    public RouteService(Graph graph) {
        this.graph = graph;
        this.dijkstra = new DijkstraWithPath(graph);
        this.astarEuclidean = new AStar(graph, new EuclideanHeuristic(graph));

        this.landmarks = new LandmarkProcessor(graph, 16);
        this.altHeuristic = new ALTHeuristic(graph, landmarks);
        this.astarALT = new AStar(graph, altHeuristic);
    }

    public void preprocessALT() {
        if (!altPreprocessed) {
            landmarks.preprocess(1.0);
            altPreprocessed = true;
        }
    }

    public boolean isALTReady() {
        return altPreprocessed;
    }

    /**
     * Computes a route using specified algorithm
     * 
     * @param sourceId    Source node ID
     * @param targetId    Target node ID
     * @param sliderValue Slider value from 0.0 (elevation) to 1.0 (distance)
     * @param algorithm   Algorithm to use: "dijkstra", "astar", or "alt"
     * @return JSON response with route data
     */
    public String computeRoute(int sourceId, int targetId, double sliderValue, String algorithm) {
        long startTime = System.currentTimeMillis();

        RouteResult distanceRoute = dijkstra.computeRoute(sourceId, targetId, 1.0);
        RouteResult elevationRoute = dijkstra.computeRoute(sourceId, targetId, 0.0);

        if (distanceRoute == null || elevationRoute == null) {
            return "{\"error\":\"No route found\"}";
        }

        long maxDistance = Math.max(distanceRoute.totalDistance, elevationRoute.totalDistance);
        long maxElevation = Math.max(distanceRoute.totalElevationGain, elevationRoute.totalElevationGain);

        double rescaledWeight;

        if (maxDistance > 0 && maxElevation > 0) {
            double factor = (double) maxDistance / maxElevation;

            if (sliderValue >= 1.0) {
                rescaledWeight = 1.0;
            } else if (sliderValue <= 0.0) {
                rescaledWeight = 0.0;
            } else {
                rescaledWeight = sliderValue / ((1.0 - sliderValue) * factor + sliderValue);
            }
        } else {
            rescaledWeight = sliderValue;
        }

        RouteResult actualRoute;
        String usedAlgorithm;

        switch (algorithm.toLowerCase()) {
            case ALGO_ALT:
                if (altPreprocessed) {
                    altHeuristic.setTarget(targetId);
                    actualRoute = computeRouteWithAStar(astarALT, sourceId, targetId, rescaledWeight);
                    usedAlgorithm = "ALT (16 landmarks)";
                } else {
                    actualRoute = computeRouteWithAStar(astarEuclidean, sourceId, targetId, rescaledWeight);
                    usedAlgorithm = "A* Euclidean (ALT not ready)";
                }
                break;
            case ALGO_ASTAR:
                actualRoute = computeRouteWithAStar(astarEuclidean, sourceId, targetId, rescaledWeight);
                usedAlgorithm = "A* Euclidean";
                break;
            case ALGO_DIJKSTRA:
            default:
                actualRoute = dijkstra.computeRoute(sourceId, targetId, rescaledWeight);
                usedAlgorithm = "Dijkstra";
                break;
        }

        if (actualRoute == null) {
            return "{\"error\":\"No route found\"}";
        }

        long queryTime = System.currentTimeMillis() - startTime;

        String geojson = buildGeoJSON(actualRoute.path);

        return String.format(
                "{\"distanceCm\":%d,\"elevationGainCm\":%d,\"algorithm\":\"%s\",\"queryTimeMs\":%d,\"geojson\":%s}",
                actualRoute.totalDistance,
                actualRoute.totalElevationGain,
                usedAlgorithm,
                queryTime,
                geojson);
    }

    public String computeRoute(int sourceId, int targetId, double sliderValue) {
        return computeRoute(sourceId, targetId, sliderValue, ALGO_DIJKSTRA);
    }

    private RouteResult computeRouteWithAStar(AStar astar, int sourceId, int targetId, double weight) {
        return astar.computeRoute(sourceId, targetId, weight);
    }

    private String buildGeoJSON(List<Integer> path) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"type\":\"LineString\",\"coordinates\":[");

        for (int i = 0; i < path.size(); i++) {
            Node node = graph.getNode(path.get(i));
            sb.append("[")
                    .append(node.getLongitude())
                    .append(",")
                    .append(node.getLatitude())
                    .append("]");

            if (i < path.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]}");
        return sb.toString();
    }

    public static class RouteResult {
        public final List<Integer> path;
        public final long totalDistance;
        public final long totalElevationGain;

        public RouteResult(List<Integer> path, long totalDistance, long totalElevationGain) {
            this.path = path;
            this.totalDistance = totalDistance;
            this.totalElevationGain = totalElevationGain;
        }
    }
}
