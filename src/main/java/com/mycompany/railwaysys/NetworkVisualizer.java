package com.mycompany.railwaysys;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;

public class NetworkVisualizer extends JPanel {
    private NetworkOp network;
    private HashMap<Station, Point> positions;
    private Station selectedStation;
    
    public NetworkVisualizer(NetworkOp network) {
        this.network = network;
        this.positions = new HashMap<>();
        setBackground(new Color(0x2B2D30));
        setPreferredSize(new Dimension(600, 500));
        
        calculatePositions();
        
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }
    
    private void calculatePositions() {
        int angle = 0;
        int radius = 150;
        int centerX = 300;
        int centerY = 250;
        ArrayList<Station> stations = new ArrayList<>(network.stations.values());
        
        if (stations.size() == 1) {
            positions.put(stations.get(0), new Point(centerX, centerY));
        } else {
            for (int i = 0; i < stations.size(); i++) {
                double rad = Math.toRadians(angle);
                int x = centerX + (int)(radius * Math.cos(rad));
                int y = centerY + (int)(radius * Math.sin(rad));
                positions.put(stations.get(i), new Point(x, y));
                angle += 360 / stations.size();
            }
        }
    }
    
    private void handleClick(int x, int y) {
        for (Map.Entry<Station, Point> entry : positions.entrySet()) {
            Point p = entry.getValue();
            if (Math.abs(x - p.x) < 20 && Math.abs(y - p.y) < 20) {
                selectedStation = entry.getKey();
                repaint();
                
                StringBuilder info = new StringBuilder("Station: " + selectedStation.name + "\n");
                info.append("ID: ").append(selectedStation.id).append("\n");
                info.append("Outgoing: ").append(selectedStation.adj.size()).append("\n");
                info.append("\nOutgoing connections:\n");
                for (Edge e : selectedStation.adj) {
                    info.append("  -> ").append(e.adj.name).append(" (").append(e.d).append(" km)\n");
                }
                JOptionPane.showMessageDialog(this, info.toString(), "Station Info", JOptionPane.INFORMATION_MESSAGE);
                break;
            }
        }
    }
    
    private void drawArrow(Graphics2D g2d, int x1, int y1, int x2, int y2, String label) {
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int offset = 20;
        int startX = x1 + (int)(offset * Math.cos(angle));
        int startY = y1 + (int)(offset * Math.sin(angle));
        int endX = x2 - (int)(offset * Math.cos(angle));
        int endY = y2 - (int)(offset * Math.sin(angle));
        
        
        g2d.setColor(new Color(0x4A9EFF));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(startX, startY, endX, endY);
        
        
        int arrowSize = 10;
        double arrowAngle = Math.toRadians(30);
        
        int arrowX = endX;
        int arrowY = endY;
        
        int x1Arrow = arrowX - (int)(arrowSize * Math.cos(angle - arrowAngle));
        int y1Arrow = arrowY - (int)(arrowSize * Math.sin(angle - arrowAngle));
        int x2Arrow = arrowX - (int)(arrowSize * Math.cos(angle + arrowAngle));
        int y2Arrow = arrowY - (int)(arrowSize * Math.sin(angle + arrowAngle));
        
        g2d.setColor(new Color(0x4A9EFF));
        g2d.fillPolygon(new int[]{arrowX, x1Arrow, x2Arrow}, 
                        new int[]{arrowY, y1Arrow, y2Arrow}, 3);
        
        
        int midX = (startX + endX) / 2;
        int midY = (startY + endY) / 2;
        g2d.setColor(new Color(0xFF7A7A));
        g2d.setFont(new Font("Arial", Font.PLAIN, 11));
        g2d.drawString(label, midX - 10, midY - 5);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        
        for (Station station : network.stations.values()) {
            Point from = positions.get(station);
            if (from == null) continue;
            
            for (Edge edge : station.adj) {
                Point to = positions.get(edge.adj);
                if (to == null) continue;
                
                drawArrow(g2d, from.x, from.y, to.x, to.y, String.valueOf(edge.d));
            }
        }
        
        
        for (Station station : network.stations.values()) {
            Point p = positions.get(station);
            if (p == null) continue;
            
            boolean isSelected = station.equals(selectedStation);
            
            
            g2d.setColor(isSelected ? Color.GREEN : Color.ORANGE);
            g2d.fill(new Ellipse2D.Double(p.x - 20, p.y - 20, 40, 40));
            
            g2d.setColor(new Color(0xDFE1E5));
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(new Ellipse2D.Double(p.x - 20, p.y - 20, 40, 40));
            
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics fm = g2d.getFontMetrics();
            int nameWidth = fm.stringWidth(station.name);
            g2d.drawString(station.name, p.x - nameWidth / 2, p.y + 5);
        }
    }
}