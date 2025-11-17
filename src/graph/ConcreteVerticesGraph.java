/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * An implementation of Graph using vertices list representation.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   Represents a directed weighted graph where:
    //   - Each Vertex object represents a vertex and its outgoing edges
    // Representation invariant:
    //   - All vertex labels are unique
    //   - All edge weights are positive
    //   - All target vertices in edges must exist in vertices list
    // Safety from rep exposure:
    //   - All fields are private and final
    //   - vertices is mutable but defensive copying is used in return values
    //   - Vertex objects are mutable but not directly exposed

    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        // Check for unique vertex labels
        Set<String> labels = vertices.stream()
                .map(Vertex::getLabel)
                .collect(Collectors.toSet());
        assert labels.size() == vertices.size() : "Duplicate vertex labels found";

        // Check that all edge targets exist
        for (Vertex vertex : vertices) {
            for (String target : vertex.getTargets().keySet()) {
                assert vertices.stream().anyMatch(v -> v.getLabel().equals(target))
                        : "Target vertex not found: " + target;
            }
        }
    }

    @Override public boolean add(String vertex) {
        if (vertices.stream().anyMatch(v -> v.getLabel().equals(vertex))) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("Weight must be non-negative");
        }

        // Add vertices if they don't exist
        if (vertices.stream().noneMatch(v -> v.getLabel().equals(source))) {
            vertices.add(new Vertex(source));
        }
        if (vertices.stream().noneMatch(v -> v.getLabel().equals(target))) {
            vertices.add(new Vertex(target));
        }

        // Find source vertex and set the edge
        Vertex sourceVertex = vertices.stream()
                .filter(v -> v.getLabel().equals(source))
                .findFirst()
                .get();

        int previousWeight = sourceVertex.setEdge(target, weight);

        checkRep();
        return previousWeight;
    }

    @Override public boolean remove(String vertex) {
        Vertex toRemove = null;
        for (Vertex v : vertices) {
            if (v.getLabel().equals(vertex)) {
                toRemove = v;
                break;
            }
        }

        if (toRemove == null) {
            return false;
        }

        // Remove vertex
        vertices.remove(toRemove);

        // Remove all edges pointing to this vertex from other vertices
        for (Vertex v : vertices) {
            v.removeEdgeTo(vertex);
        }

        checkRep();
        return true;
    }

    @Override public Set<String> vertices() {
        return vertices.stream()
                .map(Vertex::getLabel)
                .collect(Collectors.toSet());
    }

    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> sourcesMap = new HashMap<>();
        for (Vertex vertex : vertices) {
            Integer weight = vertex.getEdgeWeight(target);
            if (weight != null) {
                sourcesMap.put(vertex.getLabel(), weight);
            }
        }
        return sourcesMap;
    }

    @Override public Map<String, Integer> targets(String source) {
        for (Vertex vertex : vertices) {
            if (vertex.getLabel().equals(source)) {
                return new HashMap<>(vertex.getTargets()); // Defensive copy
            }
        }
        return new HashMap<>();
    }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Graph with ").append(vertices.size()).append(" vertices:\n");
        for (Vertex vertex : vertices) {
            sb.append(vertex).append("\n");
        }
        return sb.toString();
    }
}

/**
 * Mutable vertex in a directed weighted graph.
 * This class is internal to the rep of ConcreteVerticesGraph.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets; // target vertex -> weight

    // Abstraction function:
    //   Represents a vertex with outgoing edges to other vertices
    // Representation invariant:
    //   - label is non-null, non-empty
    //   - all weights in targets are positive
    //   - no self-edges (target cannot be same as label)
    // Safety from rep exposure:
    //   - label is final and String is immutable
    //   - targets is mutable but defensive copying is used in getters

    public Vertex(String label) {
        if (label == null || label.isEmpty()) {
            throw new IllegalArgumentException("Label cannot be null or empty");
        }
        this.label = label;
        this.targets = new HashMap<>();
        checkRep();
    }

    private void checkRep() {
        assert label != null && !label.isEmpty() : "Label cannot be null or empty";
        for (Integer weight : targets.values()) {
            assert weight > 0 : "Edge weight must be positive";
        }
        assert !targets.containsKey(label) : "Self-edges are not allowed";
    }

    public String getLabel() {
        return label;
    }

    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets); // Defensive copy
    }

    public Integer getEdgeWeight(String target) {
        return targets.get(target);
    }

    /**
     * Set an edge from this vertex to target with given weight.
     * @param target the target vertex
     * @param weight the edge weight (0 to remove, positive to add/update)
     * @return the previous weight, or 0 if no such edge existed
     */
    public int setEdge(String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("Weight must be non-negative");
        }

        Integer previousWeight = targets.get(target);

        if (weight == 0) {
            // Remove edge
            targets.remove(target);
        } else {
            // Add or update edge
            targets.put(target, weight);
        }

        checkRep();
        return previousWeight != null ? previousWeight : 0;
    }

    /**
     * Remove any edge from this vertex to the given target.
     * @param target the target vertex to remove edges to
     */
    public void removeEdgeTo(String target) {
        targets.remove(target);
        checkRep();
    }

    @Override
    public String toString() {
        if (targets.isEmpty()) {
            return label + " (no outgoing edges)";
        }
        return label + " -> " + targets;
    }
}