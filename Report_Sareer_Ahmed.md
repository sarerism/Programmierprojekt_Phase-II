# Individual Technical Report - Phase III (ALT)

**Name:** Sareer Ahmed
**Matriculation Number:** 3801934

## 1. Introduction
The objective of Phase III was to implement the **ALT (A* + Landmarks + Triangle Inequality)** algorithm to accelerate the routing query times compared to the standard Dijkstra implementation from Phase I/II. This report details the methodology, implementation, and performance results of the integration into the bicycle route planner.

## 2. Methodology: ALT Algorithm
The ALT algorithm improves upon Dijkstra's algorithm by using A* search with a highly accurate heuristic function derived from landmarks and the triangle inequality.

### 2.1 A* Search
Unlike Dijkstra, which explores nodes uniformly in all directions based on distance from the source `g(n)`, A* directs the search towards the target by minimizing `f(n) = g(n) + h(n)`, where `h(n)` is an estimated lower bound of the distance to the target. A tighter lower bound results in fewer nodes being explored.

### 2.2 Landmarks and Triangle Inequality
The core of ALT is the heuristic computation. We preselect a set of landmark nodes `L`. For any node `v` and target `t`, the triangle inequality implies:
`dist(L, t) <= dist(L, v) + dist(v, t)`  =>  `dist(v, t) >= dist(L, t) - dist(L, v)`
`dist(v, L) <= dist(v, t) + dist(t, L)`  =>  `dist(v, t) >= dist(v, L) - dist(t, L)`

Combining these, we get an admissible (never overestimating) heuristic:
`h(v) = max { max(dist(L, t) - dist(L, v)), max(dist(v, L) - dist(t, L)) }` over all landmarks `L`.

In my implementation, since the graph is effectively undirected for distance (walking/biking back), I simplified this to use forward distances, which is sufficient and admissible.

### 2.3 Landmark Selection
I utilized a **Farthest-Point Strategy** combined with corner inputs. The first landmark is chosen randomly, and subsequent landmarks are chosen to maximize the distance to the nearest existing landmark. This ensures good spatial distribution across the graph, providing better bounds for arbitrary queries.

## 3. Implementation Details
The implementation is structured around the `Heuristic` interface, allowing hot-swapping of algorithms at runtime.

*   **`LandmarkProcessor.java`**: Handles the preprocessing. It selects 16 landmarks and runs 16 one-to-all Dijkstra searches to compute and store the distance vectors.
*   **`ALTHeuristic.java`**: Implements the triangle inequality logic. It maintains efficiency by checking bounds for all 16 landmarks and taking the maximum.
*   **Memory Usage**: We store `k * N` distances. With 16 landmarks and ~300k nodes (BW graph), this requires roughly `16 * 4 bytes * 300,000 ≈ 19 MB` of additional memory, which is negligible compared to the graph size.

## 4. Performance Results
The algorithms were benchmarked on the `bw-bicycle.fmi` graph using 5 random long-distance queries.

| Algorithm      | Average Query Time (ms) | Speedup vs Dijkstra |
|----------------|-------------------------|---------------------|
| Dijkstra       | 780.40 ms               | 1.00x               |
| A* (Euclidean) | 318.80 ms               | 2.45x               |
| **A* (ALT)**   | **167.00 ms**           | **4.67x**           |

The ALT implementation achieves a significant speedup of **4.67x** over Dijkstra and is nearly twice as fast as A* with Euclidean distance.

## 5. Conclusion
The integration of the ALT algorithm successfully reduced query times by a factor of nearly 5. The overhead of preprocessing (~11 seconds) and memory consumption is well justified by the performance gains in real-time query resolution. The web interface now allows seamless switching between algorithms, demonstrating the tangible difference in search speed.
