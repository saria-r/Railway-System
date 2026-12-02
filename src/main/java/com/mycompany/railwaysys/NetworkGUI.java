/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.railwaysys;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;

public class NetworkGUI extends JFrame {
    private NetworkOp network;
    private JTextArea networkDisplay;
    private JTable stationTable;
    private DefaultTableModel tableModel;
    private JTextField sourceField, destField, distField;
    private JTextField startPathField, endPathField;
    
    public NetworkGUI() {
        network = new NetworkOp();
        setTitle("Railway Network Manager");
        setSize(900, 600);
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        createMenuBar();
        createMainPanel();
        createBottomPanel();
        
        setVisible(true);
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        JMenuItem importItem = new JMenuItem("Import from File");
        importItem.addActionListener(e -> importFromFile());
        fileMenu.add(importItem);
        
        JMenuItem exportItem = new JMenuItem("Export to File");
        exportItem.addActionListener(e -> exportToFile());
        fileMenu.add(exportItem);
        
        JMenuItem clearItem = new JMenuItem("Clear Network");
        clearItem.addActionListener(e -> clearNetwork());
        fileMenu.add(clearItem);
        
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }
    
    private void createMainPanel() {
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Network"));
        networkDisplay = new JTextArea();
        networkDisplay.setEditable(false);
        leftPanel.add(new JScrollPane(networkDisplay), BorderLayout.CENTER);
        
        
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Controls"));
        
        JPanel controlPanel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Add Station
        JTextField stationNameField = new JTextField(10);
        placeholder(stationNameField, "Station name");
        JButton addStationBtn = new JButton("Add");
        Runnable addStation = () -> {
            String name = stationNameField.getText().trim();
            if (!name.isEmpty()) {
                network.addStation(name);
                updateDisplay();
                stationNameField.setText("");
            }
        };
        addStationBtn.addActionListener(e -> addStation.run());
        stationNameField.addActionListener(e -> addStation.run());
        addLabel(controlPanel, c, 0, "Add Station:");
        addField(controlPanel, c, 0, 1, 5, stationNameField);
        addButton(controlPanel, c, 0, addStationBtn);

        // Row 1: Add Link
        sourceField = new JTextField(5);
        destField = new JTextField(5);
        distField = new JTextField(3);
        placeholder(sourceField, "From");
        placeholder(destField, "To");
        placeholder(distField, "km");
        JButton addLinkBtn = new JButton("Add");
        addLinkBtn.addActionListener(e -> addLink());
        distField.addActionListener(e -> addLink());
        addLabel(controlPanel, c, 1, "Add Link:");
        addField(controlPanel, c, 1, 1, 1, sourceField);
        addSep(controlPanel, c, 1, 2, "->");
        addField(controlPanel, c, 1, 3, 1, destField);
        addSep(controlPanel, c, 1, 4, "km");
        addField(controlPanel, c, 1, 5, 1, distField);
        addButton(controlPanel, c, 1, addLinkBtn);

        // Row 2: Shortest Path
        startPathField = new JTextField(5);
        endPathField = new JTextField(5);
        placeholder(startPathField, "From");
        placeholder(endPathField, "To");
        JButton pathBtn = new JButton("Find");
        pathBtn.addActionListener(e -> findShortestPath());
        endPathField.addActionListener(e -> findShortestPath());
        addLabel(controlPanel, c, 2, "Shortest Path:");
        addField(controlPanel, c, 2, 1, 1, startPathField);
        addSep(controlPanel, c, 2, 2, "to");
        addField(controlPanel, c, 2, 3, 3, endPathField);
        addButton(controlPanel, c, 2, pathBtn);

        // Row 3: Cycle check and sort
        JPanel cyclePanel = new JPanel(new GridLayout(1, 2, 8, 0));
        JButton cycleBtn = new JButton("Check Cycle");
        cycleBtn.addActionListener(e -> {
            boolean hasCycle = network.circle();
            JOptionPane.showMessageDialog(this, 
                "Graph has cycle: " + hasCycle,
                "Cycle Detection", 
                JOptionPane.INFORMATION_MESSAGE);
        });
        cyclePanel.add(cycleBtn);
        JButton sortBtn = new JButton("Sort by Connections");
        sortBtn.addActionListener(e -> showSortedStations());
        cyclePanel.add(sortBtn);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 7; c.weightx = 1;
        controlPanel.add(cyclePanel, c);
        
        rightPanel.add(controlPanel, BorderLayout.NORTH);
        
        
        String[] columns = {"Station", "ID", "Connections"};
        tableModel = new DefaultTableModel(columns, 0);
        stationTable = new JTable(tableModel);
        rightPanel.add(new JScrollPane(stationTable), BorderLayout.CENTER);
        
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private static void placeholder(JTextField field, String text) {
        field.putClientProperty("JTextField.placeholderText", text);
    }

    private static void addLabel(JPanel panel, GridBagConstraints c, int row, String text) {
        c.gridx = 0; c.gridy = row; c.gridwidth = 1; c.weightx = 0;
        panel.add(new JLabel(text), c);
    }

    private static void addField(JPanel panel, GridBagConstraints c, int row, int col, int span, JTextField field) {
        c.gridx = col; c.gridy = row; c.gridwidth = span; c.weightx = 1;
        panel.add(field, c);
    }

    private static void addSep(JPanel panel, GridBagConstraints c, int row, int col, String text) {
        c.gridx = col; c.gridy = row; c.gridwidth = 1; c.weightx = 0;
        panel.add(new JLabel(text, SwingConstants.CENTER), c);
    }

    private static void addButton(JPanel panel, GridBagConstraints c, int row, JButton button) {
        c.gridx = 6; c.gridy = row; c.gridwidth = 1; c.weightx = 0;
        panel.add(button, c);
    }

    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout());
        
        JButton visualizeBtn = new JButton("Visualize Network");
        visualizeBtn.addActionListener(e -> visualizeNetwork());
        bottomPanel.add(visualizeBtn);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> updateDisplay());
        bottomPanel.add(refreshBtn);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void addLink() {
        String source = sourceField.getText().trim();
        String dest = destField.getText().trim();
        String distText = distField.getText().trim();
        
        if (source.isEmpty() || dest.isEmpty() || distText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }
        
        try {
            int d = Integer.parseInt(distText);
            network.addStation(source);
            network.addStation(dest);
            network.link(source, dest, d);
            updateDisplay();
            sourceField.setText("");
            destField.setText("");
            distField.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid distance");
        }
    }
    
    private void findShortestPath() {
        String start = startPathField.getText().trim();
        String end = endPathField.getText().trim();
        
        if (start.isEmpty() || end.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter start and end stations");
            return;
        }
        
        ArrayList<Station> path = network.shortestPath(start, end);
        if (path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No path found!");
        } else {
            StringBuilder sb = new StringBuilder("Path: ");
            for (int i = 0; i < path.size(); i++) {
                sb.append(path.get(i).name);
                if (i < path.size() - 1) sb.append(" -> ");
            }
            sb.append(" Total:");
            sb.append(network.getTotalPath(path));
            JOptionPane.showMessageDialog(this, sb.toString());
        }
    }
    
    private void showSortedStations() {
        ArrayList<Station> sorted = network.sortByConnections();
        StringBuilder sb = new StringBuilder("Stations by connections:\n");
        for (Station s : sorted) {
            sb.append(s.name).append(" (").append(s.adj.size()).append(" connections)\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString());
    }
    
    private void visualizeNetwork() {
        JFrame vizFrame = new JFrame("Network Visualization");
        vizFrame.setSize(600, 500);
        vizFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        NetworkVisualizer visualizer = new NetworkVisualizer(network);
        vizFrame.add(visualizer);
        vizFrame.setVisible(true);
    }
    
    private void importFromFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                network.importFromFile(chooser.getSelectedFile().getPath());
                updateDisplay();
                JOptionPane.showMessageDialog(this, "Network imported successfully!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error importing file: " + e.getMessage());
            }
        }
    }
    
    private void exportToFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                network.exportToFile(chooser.getSelectedFile().getPath());
                JOptionPane.showMessageDialog(this, "Network exported successfully!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error exporting file: " + e.getMessage());
            }
        }
    }
    
    private void clearNetwork() {
        int confirm = JOptionPane.showConfirmDialog(this, "Clear all data?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            network = new NetworkOp();
            updateDisplay();
        }
    }
    
    private void updateDisplay() {
        StringBuilder sb = new StringBuilder();
        for (Station station : network.stations.values()) {
            if (!station.adj.isEmpty()) {
                sb.append(station.name).append(" -> ");
                for (int i = 0; i < station.adj.size(); i++) {
                    Edge edge = station.adj.get(i);
                    sb.append(edge.adj.name).append("(").append(edge.d).append(")");
                    if (i < station.adj.size() - 1) sb.append(", ");
                }
                sb.append("\n");
            }
        }
        networkDisplay.setText(sb.toString());
        tableModel.setRowCount(0);
        for (Station station : network.stations.values()) {
            tableModel.addRow(new Object[]{
                station.name,
                station.id,
                station.adj.size()
            });
        }
    }
}