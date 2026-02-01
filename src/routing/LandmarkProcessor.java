package routing;

import graph.Graph;
import graph.Node;

/**
 * Landmark preprocessing for ALT algorithm
 * 
 * Selects landmarks and computes distances from/to all landmarks
 * Uses "farthest" selection strategy for good coverage.
 */
public class LandmarkProcessor {

    private final Graph graph;
    private final int numLandmarks;
    private int[] landmarkIds;
    private long[][] distFromLandmark;
    private long[][] distToLandmark;

    /**
     * Creates a landmark processor
     * 
     * @param graph        The graph
     * @param numLandmarks Number of landmarks to select (16 recommended)
     */
    public LandmarkProcessor(Graph graph, int numLandmarks) {
        this.graph = graph;
        this.numLandmarks = numLandmarks;
        this.landmarkIds = new int[numLandmarks];
        this.distFromLandmark = new long[numLandmarks][];
        this.distToLandmark = new long[numLandmarks][];
    }

    /**
     * Preprocesses landmarks using farthest selection strategy
     * 
     * @param weight Weight for cost calculation
     */
    public void preprocess(double weight) {
        System.out.println("Preprocessing " + numLandmarks + " landmarks...");
        long startTime = System.currentTimeMillis();

        selectLandmarks(weight);
        computeDistances(weight);

        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("Landmark preprocessing completed in " + elapsed + " ms");
    }

    /**
     * Selects landmarks using farthest-point strategy
     * Starts with corner nodes, then picks farthest from existing landmarks
     */
    private void selectLandmarks(double weight) {
        int nodeCount = graph.getNodeCount();
        boolean[] isLandmark = new boolean[nodeCount];

        int[] corners = findCornerNodes();
        int landmarkCount = 0;

        for (int i = 0; i < Math.min(4, numLandmarks); i++) {
            landmarkIds[landmarkCount] = corners[i];
            isLandmark[corners[i]] = true;
            landmarkCount++;
        }

        while (landmarkCount < numLandmarks) {
            int farthest = findFarthestNode(isLandmark, weight);
            landmarkIds[landmarkCount] = farthest;
            isLandmark[farthest] = true;
            landmarkCount++;
            System.out.println("  Selected landmark " + landmarkCount + ": node " + farthest);
        }
    }

    /**
     * Finds the four corner nodes (N, S, E, W extremes)
     */
    private int[] findCornerNodes() {
        int north = 0, south = 0, east = 0, west = 0;
        double maxLat = Double.MIN_VALUE, minLat = Double.MAX_VALUE;
        double maxLon = Double.MIN_VALUE, minLon = Double.MAX_VALUE;

        for (int i = 0; i < graph.getNodeCount(); i++) {
            Node node = graph.getNode(i);
            double lat = node.getLatitude();
            double lon = node.getLongitude();

            if (lat > maxLat) {
                maxLat = lat;
                north = i;
            }
            if (lat < minLat) {
                minLat = lat;
                south = i;
            }
            if (lon > maxLon) {
                maxLon = lon;
                east = i;
            }
            if (lon < minLon) {
                minLon = lon;
                west = i;
            }
        }

        return new int[] { north, south, east, west };
    }

    /**
     * Finds the node farthest from all current landmarks
     */
    private int findFarthestNode(boolean[] isLandmark, double weight) {
        int nodeCount = graph.getNodeCount();
        long maxMinDist = -1;
        int farthestNode = 0;

        for (int v = 0; v < nodeCount; v++) {
            if (isLandmark[v])
                continue;

            long minDistToLandmark = Long.MAX_VALUE;
            Node nodeV = graph.getNode(v);

            for (int l = 0; l < numLandmarks; l++) {
                if (landmarkIds[l] == 0 && l > 0)
                    continue;
                Node landmark = graph.getNode(landmarkIds[l]);

                double dLat = nodeV.getLatitude() - landmark.getLatitude();
                double dLon = nodeV.getLongitude() - landmark.getLongitude();
                long approxDist = (long) ((dLat * dLat + dLon * dLon) * 1e10);

                minDistToLandmark = Math.min(minDistToLandmark, approxDist);
            }

            if (minDistToLandmark > maxMinDist) {
                maxMinDist = minDistToLandmark;
                farthestNode = v;
            }
        }

        return farthestNode;
    }

    /**
     * Computes distances from/to all landmarks using Dijkstra
     */
    private void computeDistances(double weight) {
        int nodeCount = graph.getNodeCount();
        Dijkstra dijkstra = new Dijkstra(graph);

        for (int l = 0; l < numLandmarks; l++) {
            int landmarkId = landmarkIds[l];
            System.out.println("  Computing distances for landmark " + (l + 1) + "/" + numLandmarks);

            dijkstra.oneToAll(landmarkId, weight);
            distFromLandmark[l] = dijkstra.getAllDistances().clone();

            distToLandmark[l] = distFromLandmark[l];
        }
    }

    public int getNumLandmarks() {
        return numLandmarks;
    }

    public long getDistFromLandmark(int landmarkIndex, int nodeId) {
        return distFromLandmark[landmarkIndex][nodeId];
    }

    public long getDistToLandmark(int landmarkIndex, int nodeId) {
        return distToLandmark[landmarkIndex][nodeId];
    }

    public long estimateMemoryUsage() {
        long nodeCount = graph.getNodeCount();
        return 2L * numLandmarks * nodeCount * 8;
    }
}
