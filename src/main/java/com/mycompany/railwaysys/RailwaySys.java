/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.railwaysys;

import com.formdev.flatlaf.FlatDarkLaf;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.SwingUtilities;

/**
 *
 * @author saria
 */
public class RailwaySys {

    public static void main(String[] args) {
        NetworkOp n = new NetworkOp();
        /*try {
            n.importFromFile("network.txt");
            n.exportToConsole();
            System.out.println("Has cycle: " + n.circle());
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }*/
        FlatDarkLaf.setup();
        SwingUtilities.invokeLater(() -> new NetworkGUI());
    }
}
