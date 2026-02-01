package routing;

import graph.Graph;

/**
 * ALT heuristic using triangle inequality with landmarks
 * 
 * For each landmark L and target T, the lower bound is:
 * h(v) = max over all L of: max(|dist(L,v) - dist(L,T)|, |dist(v,L) -
 * dist(T,L)|)
 * 
 * This provides much tighter bounds than Euclidean distance
 */
public class ALTHeuristic implements Heuristic {

    private final LandmarkProcessor landmarks;

    private int cachedTargetId = -1;
    private long[] distFromLandmarkToTarget;
    private long[] distToLandmarkFromTarget;

    public ALTHeuristic(Graph graph, LandmarkProcessor landmarks) {
        this.landmarks = landmarks;
        this.distFromLandmarkToTarget = new long[landmarks.getNumLandmarks()];
        this.distToLandmarkFromTarget = new long[landmarks.getNumLandmarks()];
    }

    @Override
    public void setTarget(int targetId) {
        if (targetId == cachedTargetId) {
            return;
        }

        cachedTargetId = targetId;
        for (int l = 0; l < landmarks.getNumLandmarks(); l++) {
            distFromLandmarkToTarget[l] = landmarks.getDistFromLandmark(l, targetId);
            distToLandmarkFromTarget[l] = landmarks.getDistToLandmark(l, targetId);
        }
    }

    @Override
    public long estimate(int nodeId, int targetId, double weight) {
        if (targetId != cachedTargetId) {
            setTarget(targetId);
        }

        long maxBound = 0;

        for (int l = 0; l < landmarks.getNumLandmarks(); l++) {
            long distLandmarkToNode = landmarks.getDistFromLandmark(l, nodeId);
            long distLandmarkToTarget = distFromLandmarkToTarget[l];

            if (distLandmarkToNode != Long.MAX_VALUE && distLandmarkToTarget != Long.MAX_VALUE) {
                long bound = distLandmarkToTarget - distLandmarkToNode;
                if (bound > 0) {
                    maxBound = Math.max(maxBound, bound);
                }
            }
        }

        return maxBound;
    }
}
