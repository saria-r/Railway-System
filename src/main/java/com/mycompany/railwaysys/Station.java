/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.railwaysys;
import java.util.ArrayList;

/**
 *
 * @author saria
 */
public class Station implements Comparable<Station> {
    String name;
    int id;
    ArrayList<Edge> adj;
    private static int nextId = 1;
    
    public Station(String name) {
        this.name = name;
        this.id = nextId++;
        this.adj = new ArrayList<>();
    }
    
    public void add(Station adj, int len) {
        this.adj.add(new Edge(adj, len));
    }
    
    @Override
    public int compareTo(Station other) {
        return Integer.compare(other.adj.size(), this.adj.size());
    }
}