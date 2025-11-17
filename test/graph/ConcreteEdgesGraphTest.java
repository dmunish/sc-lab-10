/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing ConcreteEdgesGraph...
     */

    // Testing strategy for ConcreteEdgesGraph.toString()
    //   - Empty graph
    //   - Graph with vertices but no edges
    //   - Graph with vertices and edges

    @Test
    public void testToStringEmpty() {
        Graph<String> graph = emptyInstance();
        String result = graph.toString();
        assertTrue("Should contain vertices", result.contains("Vertices"));
        assertTrue("Should show empty vertices", result.contains("[]") || result.contains("empty"));
    }

    @Test
    public void testToStringWithVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        String result = graph.toString();
        assertTrue("Should contain vertex A", result.contains("A"));
        assertTrue("Should contain vertex B", result.contains("B"));
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        graph.set("B", "C", 3);
        String result = graph.toString();
        assertTrue("Should contain edge A->B", result.contains("A -> B"));
        assertTrue("Should contain edge B->C", result.contains("B -> C"));
    }

    /*
     * Testing Edge...
     */

    // Testing strategy for Edge
    //   - Construction with valid parameters
    //   - Construction with invalid parameters (null, negative weight)
    //   - Getters return correct values
    //   - toString format

    @Test
    public void testEdgeConstruction() {
        Edge edge = new Edge("A", "B", 5);
        assertEquals("Source should be A", "A", edge.getSource());
        assertEquals("Target should be B", "B", edge.getTarget());
        assertEquals("Weight should be 5", 5, edge.getWeight());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -1);
    }

    @Test
    public void testEdgeToString() {
        Edge edge = new Edge("A", "B", 5);
        String result = edge.toString();
        assertTrue("Should contain source and target", result.contains("A") && result.contains("B"));
        assertTrue("Should contain weight", result.contains("5"));
    }
}