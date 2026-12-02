# RailwaySys

A Java Swing desktop app for building and exploring a railway network. Stations are nodes and one-way links between them are weighted edges (distance in km). The app can find shortest routes, detect cycles and draw the network as a graph. It uses the [FlatLaf](https://www.formdev.com/flatlaf/) dark theme.

![Railway Network Manager with the network visualization window and a shortest-path result](GUI.png)

*The main window (right) with a shortest-path result from A to C, and the network visualization window (left).*

## Features

- **Add stations and links.** Create stations and connect them with directed links of a given distance.
- **Shortest path.** Find the shortest route between two stations with Dijkstra's algorithm, along with the total distance.
- **Cycle detection.** Check whether the network contains a cycle, using a BFS from each station.
- **Sort by connections.** List stations ordered by how many outgoing connections they have.
- **Import and export.** Load a network from a text file or save the current one to a file.
- **Visualization.** Draw the network as a graph with arrows and distance labels. Click a station to see its details and outgoing connections.

## Requirements

- Java 17 or newer
- Maven 3.x (or an IDE with Maven support, such as NetBeans or IntelliJ IDEA)

## Getting started

```bash
git clone https://github.com/saria-r/Railway-System.git
cd Railway-System
mvn clean compile exec:java
```

You can also open the project in NetBeans and press **Run**. Maven downloads FlatLaf automatically on the first build.

## Network file format

Each line lists a source station, then `->`, then a comma-separated list of destinations with their distance in parentheses:

```
A -> B(5)
B -> C(10)
C -> A(3)
```

A sample network is included in [`network.txt`](network.txt). Load it with **File → Import from File**.

## Project structure

```
src/main/java/com/mycompany/railwaysys/
├── RailwaySys.java         # Entry point; sets up FlatLaf and launches the GUI
├── NetworkGUI.java         # Main window: menus, buttons and output
├── NetworkOp.java          # Network operations: import/export, Dijkstra, cycle check, sorting
├── NetworkVisualizer.java  # Graph drawing panel
├── Station.java            # Station (node) with its adjacency list
└── Edge.java               # Directed, weighted link between stations
```

## Built with

- Java Swing
- [FlatLaf](https://github.com/JFormDesigner/FlatLaf) for the dark look and feel
- Maven
