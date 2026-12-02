/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.railwaysys;

/**
 *
 * @author saria
 */
public class Edge {
    Station adj;
    int d;
    
    Edge(Station adj, int d) {
        this.adj = adj;
        this.d = d;
    }
}