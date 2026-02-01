package routing;

/**
 * Interface for A* heuristic functions
 * 
 * All heuristics must be admissible (never overestimate actual cost)
 * and consistent for optimal A* performance
 */
public interface Heuristic {

    /**
     * Estimates the cost from a node to the target
     * 
     * @param nodeId   Current node ID
     * @param targetId Target node ID
     * @param weight   Weight for cost calculation (1.0 = distance, 0.0 = elevation)
     * @return Lower bound estimate of cost to target
     */
    long estimate(int nodeId, int targetId, double weight);

    /**
     * Sets the target node for the search
     * Called once before A* search begins
     * Allows heuristics to precompute target-specific data
     */
    default void setTarget(int targetId) {
    }
}
