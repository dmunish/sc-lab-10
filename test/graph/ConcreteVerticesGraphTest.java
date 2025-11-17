/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /*
     * Testing ConcreteVerticesGraph...
     */

    // Testing strategy for ConcreteVerticesGraph.toString()
    //   - Empty graph
    //   - Graph with isolated vertices
    //   - Graph with vertices and edges

    @Test
    public void testToStringEmpty() {
        Graph<String> graph = emptyInstance();
        String result = graph.toString();
        assertTrue("Should indicate number of vertices", result.contains("0 vertices") || result.contains("empty"));
    }

    @Test
    public void testToStringWithIsolatedVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        String result = graph.toString();
        assertTrue("Should contain vertex A", result.contains("A"));
        assertTrue("Should contain vertex B", result.contains("B"));
        assertTrue("Should indicate no edges", result.contains("no outgoing edges"));
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        graph.set("B", "C", 3);
        String result = graph.toString();
        assertTrue("Should contain vertex A", result.contains("A"));
        assertTrue("Should contain vertex B", result.contains("B"));
        assertTrue("Should show edges", result.contains("->"));
    }

    /*
     * Testing Vertex...
     */

    // Testing strategy for Vertex
    //   - Construction with valid and invalid parameters
    //   - Setting and getting edges
    //   - Removing edges
    //   - toString format

    @Test
    public void testVertexConstruction() {
        Vertex vertex = new Vertex("A");
        assertEquals("Label should be A", "A", vertex.getLabel());
        assertTrue("New vertex should have no targets", vertex.getTargets().isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }

    @Test
    public void testVertexSetEdge() {
        Vertex vertex = new Vertex("A");
        int previous = vertex.setEdge("B", 5);
        assertEquals("No previous edge should return 0", 0, previous);

        Map<String, Integer> targets = vertex.getTargets();
        assertEquals("Should have one target", 1, targets.size());
        assertEquals("Edge weight should be 5", Integer.valueOf(5), targets.get("B"));
    }

    @Test
    public void testVertexUpdateEdge() {
        Vertex vertex = new Vertex("A");
        vertex.setEdge("B", 5);
        int previous = vertex.setEdge("B", 8);
        assertEquals("Previous weight should be 5", 5, previous);

        Map<String, Integer> targets = vertex.getTargets();
        assertEquals("Edge weight should be updated to 8", Integer.valueOf(8), targets.get("B"));
    }

    @Test
    public void testVertexRemoveEdge() {
        Vertex vertex = new Vertex("A");
        vertex.setEdge("B", 5);
        int previous = vertex.setEdge("B", 0);
        assertEquals("Previous weight should be 5", 5, previous);
        assertTrue("Edge should be removed", vertex.getTargets().isEmpty());
    }

    @Test
    public void testVertexToString() {
        Vertex vertex = new Vertex("A");
        vertex.setEdge("B", 5);
        vertex.setEdge("C", 3);
        String result = vertex.toString();
        assertTrue("Should contain label A", result.contains("A"));
        assertTrue("Should show edges", result.contains("->"));
        assertTrue("Should contain target B", result.contains("B"));
        assertTrue("Should contain target C", result.contains("C"));
    }
}