/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.railwaysys;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Scanner;

/**
 *
 * @author saria
 */
public class NetworkOp {
    
    public HashMap<String, Station> stations;
    
    public NetworkOp() {
        this.stations = new HashMap<>();
    }
    
    public void addStation(String name) {
        if (!stations.containsKey(name)) {
            stations.put(name, new Station(name));
        }
    }
    
    public void link(String name1, String name2, int d) {
        Station s1 = stations.get(name1);
        Station s2 = stations.get(name2);
        s1.add(s2, d);
    }
    
    public void importFromConsole() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter number of lines: ");
        int n = sc.nextInt();
        sc.nextLine();
        for (int i = 0; i < n; i++) {
            String line = sc.nextLine();
            importdata(line);
        }
    }
    
    public void importFromFile(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    importdata(line);
                }
            }
        }
    }
    
    public void importdata(String line) {
        if (line.trim().isEmpty()) return;
        String[] parts = line.split("->");
        String source = parts[0].trim();
        addStation(source);
        if (parts.length > 1 && !parts[1].trim().isEmpty()) {
            String[] links = parts[1].split(",");
            for (String link : links) {
                link = link.trim();
                String name = link.split("\\(")[0];
                int d = Integer.parseInt(link.split("\\(")[1].replace(")", ""));
                addStation(name);
                link(source, name, d);
            }
        }
    }

    public void exportToConsole() {
        for (Station station : stations.values()) {
            if (!station.adj.isEmpty()) {
                System.out.print(station.name + " -> ");
                for (int i = 0; i < station.adj.size(); i++) {
                    Edge edge = station.adj.get(i);
                    System.out.print(edge.adj.name + "(" + edge.d + ")");
                    if (i < station.adj.size() - 1) {
                        System.out.print(", ");
                    }
                }
                System.out.println();
            }
        }
    }

    public void exportToFile(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Station station : stations.values()) {
                if (!station.adj.isEmpty()) {
                    writer.print(station.name + " -> ");
                    for (int i = 0; i < station.adj.size(); i++) {
                        Edge edge = station.adj.get(i);
                        writer.print(edge.adj.name + "(" + edge.d + ")");
                        if (i < station.adj.size() - 1) {
                            writer.print(", ");
                        }
                    }
                    writer.println();
                }
            }
        }
    }
    
    public boolean circle() {
        for (Station cur : stations.values()) {
            HashMap<Station, Boolean> visited = new HashMap<>();
            Queue<Station> q = new LinkedList<>();
            visited.put(cur, true);
            q.add(cur);
            while (!q.isEmpty()) {
                Station node = q.poll();
                for (Edge e : node.adj) {
                    if (e.adj.equals(cur)) {
                        return true;
                    }
                    if (!visited.containsKey(e.adj)) {
                        visited.put(e.adj, true);
                        q.add(e.adj);
                    }
                }
            }
        }
        return false;
    }
    
    public ArrayList<Station> shortestPath(String st, String ed) {
        Station start = stations.get(st);
        Station end = stations.get(ed);
        HashMap<Station, Integer> d = new HashMap<>();
        HashMap<Station, Station> p = new HashMap<>();
        PriorityQueue<StationDistance> pq = new PriorityQueue<>();
        for (Station s : stations.values()) {
            d.put(s, Integer.MAX_VALUE);
        }
        d.put(start, 0);
        pq.add(new StationDistance(start, 0));
        while (!pq.isEmpty()) {
            StationDistance cr = pq.poll();
            Station currentStation = cr.station;
            int crd = cr.d;
            if (crd > d.get(currentStation)) continue;
            if (currentStation.equals(end)) break;

            for (Edge edge : currentStation.adj) {
                Station neighbor = edge.adj;
                int newDist = crd + edge.d;

                if (newDist < d.get(neighbor)) {
                    d.put(neighbor, newDist);
                    p.put(neighbor, currentStation);
                    pq.add(new StationDistance(neighbor, newDist));
                }
            }
        }

        ArrayList<Station> path = new ArrayList<>();
        if (d.get(end) == Integer.MAX_VALUE) {
            return path;
        }
        Station current = end;
        while (current != null) {
            path.add(0, current);
            current = p.get(current);
        }
        return path;
    }
    
    private static class StationDistance implements Comparable<StationDistance> {
        Station station;
        int d;
        StationDistance(Station station, int d) {
            this.station = station;
            this.d = d;
        }
        @Override
        public int compareTo(StationDistance other) {
            return Integer.compare(this.d, other.d);
        }
    }
    
    public int getTotalPath(ArrayList<Station> path) {
        if (path.size() < 2) return 0;
        int tot = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            Station cr = path.get(i);
            Station nxt = path.get(i + 1);
            for (Edge edge : cr.adj) {
                if (edge.adj.equals(nxt)) {
                    tot += edge.d;
                    break;
                }
            }
        }
        return tot;
    }
    
    public ArrayList<Station> sortByConnections() {
        ArrayList<Station> sorted = new ArrayList<>(stations.values());
        Collections.sort(sorted);
        return sorted;
    }
}