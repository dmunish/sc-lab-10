package graph;

import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;

import org.junit.Test;

public abstract class GraphInstanceTest {

    /*
     * Testing Strategy for Graph Instance Methods
     *
     * Partition the inputs for each operation:
     *
     * 1. add(vertex):
     *    - Vertex is new to the graph
     *    - Vertex already exists (duplicate)
     *
     * 2. remove(vertex):
     *    - Vertex exists
     *    - Vertex does not exist
     *    - Vertex has incoming edges
     *    - Vertex has outgoing edges
     *    - Vertex is isolated
     *
     * 3. set(source, target, weight):
     *    - Adding new edge (weight > 0, no prior edge)
     *    - Updating existing edge (weight > 0)
     *    - Removing an edge (weight = 0)
     *    - set on non-existing vertices (graph must add them)
     *
     * 4. vertices():
     *    - Empty graph
     *    - After adding vertices
     *    - After removing vertices
     *
     * 5. sources(target):
     *    - Target has no incoming edges
     *    - Target has 1 incoming edge
     *    - Target has multiple incoming edges
     *
     * 6. targets(source):
     *    - Same partitions as above for outgoing edges
     *
     * In all tests, a fresh graph must be created using emptyInstance().
     */


    /**
     * @return a fresh empty graph of type Graph<String>
     */
    public abstract Graph<String> emptyInstance();

    // ------------------------------------------------------
    // Basic vertex tests
    // ------------------------------------------------------

    @Test
    public void testInitialVerticesEmpty() {
        assertTrue("New graph should have no vertices", emptyInstance().vertices().isEmpty());
    }

    @Test
    public void testAddSingleVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.vertices().contains("A"));
        assertEquals(1, g.vertices().size());
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertFalse(g.add("A"));  // duplicate must be rejected
        assertEquals(1, g.vertices().size());
    }

    @Test
    public void testAddMultipleVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        g.add("C");
        assertEquals(Set.of("A", "B", "C"), g.vertices());
    }

    // ------------------------------------------------------
    // Removing vertices
    // ------------------------------------------------------

    @Test
    public void testRemoveExistingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.remove("A"));
        assertFalse(g.vertices().contains("A"));
    }

    @Test
    public void testRemoveNonexistentVertex() {
        Graph<String> g = emptyInstance();
        assertFalse(g.remove("X"));
    }

    @Test
    public void testRemoveVertexWithEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("C", "A", 3);

        assertTrue(g.vertices().contains("A"));
        assertTrue(g.remove("A"));

        // Edges involving A must be removed too
        assertFalse(g.sources("B").containsKey("A"));
        assertFalse(g.targets("C").containsKey("A"));
    }

    // ------------------------------------------------------
    // Edges: add, update, delete
    // ------------------------------------------------------

    @Test
    public void testAddNewEdgeAutoAddVertices() {
        Graph<String> g = emptyInstance();

        assertEquals(0, g.set("A", "B", 10)); // no previous edge
        assertTrue(g.vertices().containsAll(Set.of("A", "B")));

        assertEquals(Map.of("B", 10), g.targets("A"));
        assertEquals(Map.of("A", 10), g.sources("B"));
    }

    @Test
    public void testUpdateExistingEdge() {
        Graph<String> g = emptyInstance();

        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 8)); // update existing edge
        assertEquals(Map.of("B", 8), g.targets("A"));
    }

    @Test
    public void testDeleteEdge() {
        Graph<String> g = emptyInstance();

        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 0)); // delete edge

        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
    }

    @Test
    public void testDeleteNonexistentEdge() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 0)); // deleting non-existent edge returns 0
    }

    // ------------------------------------------------------
    // Vertices() correctness
    // ------------------------------------------------------

    @Test
    public void testVerticesAfterOperations() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.add("C");
        g.remove("B");

        assertEquals(Set.of("A", "C"), g.vertices());
    }

    // ------------------------------------------------------
    // Testing sources(target)
    // ------------------------------------------------------

    @Test
    public void testSourcesSingle() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);

        assertEquals(Map.of("A", 4), g.sources("B"));
    }

    @Test
    public void testSourcesMultiple() {
        Graph<String> g = emptyInstance();
        g.set("A", "X", 2);
        g.set("B", "X", 5);
        g.set("C", "X", 1);

        assertEquals(Map.of("A", 2, "B", 5, "C", 1), g.sources("X"));
    }

    @Test
    public void testSourcesEmpty() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.sources("A").isEmpty());
    }

    // ------------------------------------------------------
    // Testing targets(source)
    // ------------------------------------------------------

    @Test
    public void testTargetsSingle() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);

        assertEquals(Map.of("B", 3), g.targets("A"));
    }

    @Test
    public void testTargetsMultiple() {
        Graph<String> g = emptyInstance();
        g.set("X", "A", 7);
        g.set("X", "B", 2);
        g.set("X", "C", 5);

        assertEquals(Map.of("A", 7, "B", 2, "C", 5), g.targets("X"));
    }

    @Test
    public void testTargetsEmpty() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.targets("A").isEmpty());
    }
}
