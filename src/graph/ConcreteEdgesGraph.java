/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph using edges list representation.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   Represents a directed weighted graph where:
    //   - vertices set represents all vertices in the graph
    //   - edges list represents all directed edges with positive weights
    // Representation invariant:
    //   - All vertices in edges must be in vertices set
    //   - All edge weights must be positive
    //   - No duplicate edges (same source and target)
    // Safety from rep exposure:
    //   - All fields are private and final
    //   - vertices and edges are mutable, but defensive copying is used in return values
    //   - String and Edge are immutable

    public ConcreteEdgesGraph() {
        checkRep();
    }

    private void checkRep() {
        // Check that all vertices in edges exist in vertices set
        for (Edge edge : edges) {
            assert vertices.contains(edge.getSource()) : "Edge source not in vertices";
            assert vertices.contains(edge.getTarget()) : "Edge target not in vertices";
            assert edge.getWeight() > 0 : "Edge weight must be positive";
        }

        // Check for duplicate edges
        Set<String> edgeKeys = new HashSet<>();
        for (Edge edge : edges) {
            String key = edge.getSource() + "->" + edge.getTarget();
            assert !edgeKeys.contains(key) : "Duplicate edge found";
            edgeKeys.add(key);
        }
    }

    @Override public boolean add(String vertex) {
        if (vertices.contains(vertex)) {
            return false;
        }
        vertices.add(vertex);
        checkRep();
        return true;
    }

    @Override public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("Weight must be non-negative");
        }

        // Add vertices if they don't exist
        if (!vertices.contains(source)) {
            vertices.add(source);
        }
        if (!vertices.contains(target)) {
            vertices.add(target);
        }

        // Find existing edge
        Edge existingEdge = null;
        int previousWeight = 0;

        for (Edge edge : edges) {
            if (edge.getSource().equals(source) && edge.getTarget().equals(target)) {
                existingEdge = edge;
                previousWeight = edge.getWeight();
                break;
            }
        }

        if (weight == 0) {
            // Remove edge
            if (existingEdge != null) {
                edges.remove(existingEdge);
            }
        } else {
            if (existingEdge != null) {
                // Update existing edge
                edges.remove(existingEdge);
                edges.add(new Edge(source, target, weight));
            } else {
                // Add new edge
                edges.add(new Edge(source, target, weight));
            }
        }

        checkRep();
        return previousWeight;
    }

    @Override public boolean remove(String vertex) {
        if (!vertices.contains(vertex)) {
            return false;
        }

        // Remove vertex
        vertices.remove(vertex);

        // Remove all edges involving this vertex
        edges.removeIf(edge ->
                edge.getSource().equals(vertex) || edge.getTarget().equals(vertex));

        checkRep();
        return true;
    }

    @Override public Set<String> vertices() {
        return new HashSet<>(vertices); // Defensive copy
    }

    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> sourcesMap = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getTarget().equals(target)) {
                sourcesMap.put(edge.getSource(), edge.getWeight());
            }
        }
        return sourcesMap;
    }

    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> targetsMap = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getSource().equals(source)) {
                targetsMap.put(edge.getTarget(), edge.getWeight());
            }
        }
        return targetsMap;
    }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(vertices).append("\n");
        sb.append("Edges:\n");
        for (Edge edge : edges) {
            sb.append("  ").append(edge).append("\n");
        }
        return sb.toString();
    }
}

/**
 * Immutable directed weighted edge between two vertices.
 * This class is internal to the rep of ConcreteEdgesGraph.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   Represents a directed edge from source to target with given weight
    // Representation invariant:
    //   - source and target are non-null, non-empty strings
    //   - weight > 0
    // Safety from rep exposure:
    //   - All fields are private and final
    //   - String is immutable

    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source and target cannot be null");
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be positive");
        }

        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null && !source.isEmpty() : "Source cannot be null or empty";
        assert target != null && !target.isEmpty() : "Target cannot be null or empty";
        assert weight > 0 : "Weight must be positive";
    }

    public String getSource() {
        return source;
    }

    public String getTarget() {
        return target;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}