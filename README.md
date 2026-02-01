# Bicycle Route Planner (Phase III)

This is the Phase III implementation of the web-based bicycle route planner for the programming project at the University of Stuttgart (FMI).

## Overview

A fast Java backend serves route calculations based on distance and elevation. Phase III introduces ALT (A* + Landmarks + Triangle inequality) for high-performance routing. The frontend interacts with the user via a Leaflet map, allowing for start/destination selection, route optimization, and algorithm selection.

## Features

- **High-Performance Routing**:
  - **ALT**: ~4-7x speedup using landmarks and triangle inequality.
  - **A***: ~3x speedup using Euclidean distance heuristic.
  - **Dijkstra**: Classic optimal pathfinding.
- **Custom Optimization**: Slider to balance between shortest distance and minimum elevation gain.
- **Interactive Map**: Click-to-set markers using Leaflet.js with FMI tile servers.
- **Algorithm Selection**: real-time switching between Dijkstra, A*, and ALT.
- **Elevation Awareness**: Handles SRTM data to calculate height profiles.
- **Zero-Dependency**: Built with standard Java libraries (no Spring/Spark) and vanilla JavaScript.

## Setup & Execution

### 1. Build

Compile the project sources:

```bash
./build.sh
```

### 2. Run

Start the server by providing the path to a graph file. The port is optional (defaults to 8080).

```bash
# syntax: ./start-server.sh <graph-file> [port]

./start-server.sh bw-bicycle.fmi 8080
```

### 3. Browse

Open your web browser to:  
[http://localhost:8080](http://localhost:8080)

## Project Structure

- `src/`
  - `server/`: `HttpServer` implementation and request handlers.
  - `routing/`: Routing logic (`DijkstraWithPath`, `RouteService`).
  - `graph/`: Node and Edge data structures.
  - `io/`: Readers for `.fmi` graphs and `.hgt` elevation files.
- `web/`: Frontend assets (`index.html`).
- `bin/`: Compiled output.

## Notes

- **Graph Data**: The server expects `.fmi` graph files.
- **Elevation Data**: To enable elevation features, ensure `.hgt` files are located in an `srtm/` folder adjacent to the graph file.
- **Tile Server**: Configured to use `tiles.fmi.uni-stuttgart.de` as required by project specifications.
