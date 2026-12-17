
package de.ipb_halle.onehealth.mcp.adapter.outbound.neo4j;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.TransactionCallback;
import org.neo4j.driver.TransactionContext;
import org.neo4j.driver.Value;
import org.neo4j.driver.types.Node;
import org.neo4j.driver.types.Relationship;

import de.ipb_halle.onehealth.mcp.domain.model.GraphNode;

class Neo4jGraphReadAdapterTest {

    private Driver driver;
    private Session session;
    private TransactionContext transaction;
    private Neo4jGraphReadAdapter adapter;

    @BeforeEach
    void setUp() {
        driver = org.mockito.Mockito.mock(Driver.class);
        session = org.mockito.Mockito.mock(Session.class);
        transaction = org.mockito.Mockito.mock(TransactionContext.class);

        when(driver.session()).thenReturn(session);

        doAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.execute(transaction);
        }).when(session).executeRead(any(TransactionCallback.class));

        adapter = new Neo4jGraphReadAdapter(driver);
    }

    @Test
    void shouldFindNodesAndMapThemToGraphNodes() {

        Node node = org.mockito.Mockito.mock(Node.class);
        Value nodeValue = org.mockito.Mockito.mock(Value.class);
        Record record = org.mockito.Mockito.mock(Record.class);
        Result result = org.mockito.Mockito.mock(Result.class);

        when(transaction.run(any(String.class), any(Map.class)))
                .thenReturn(result);

        when(record.get("n")).thenReturn(nodeValue);
        when(nodeValue.asNode()).thenReturn(node);
        when(node.labels()).thenReturn(List.of("Entity", "Plant"));
        when(node.get("OHUUID")).thenReturn(
                org.neo4j.driver.Values.value("plant-123"));
        when(node.asMap()).thenReturn(Map.of("name", "Example Plant"));

        when(result.list(any(Function.class))).thenAnswer(invocation -> {
            Function<Record, GraphNode> mapper = invocation.getArgument(0);
            return List.of(mapper.apply(record));
        });

        List<GraphNode> nodes = adapter.findNodes("Plant", null, 10);

        assertEquals(1, nodes.size());
        assertEquals("plant-123", nodes.get(0).uuid());
        assertEquals("Plant", nodes.get(0).label());
        assertEquals("Example Plant", nodes.get(0).properties().get("name"));
    }

    @Test
    void shouldFindEdgesAndMapThemToGraphEdges() {

        org.neo4j.driver.Value sourceUuid = org.neo4j.driver.Values.value("plant-123");
        org.neo4j.driver.Value targetUuid = org.neo4j.driver.Values.value("disease-456");

        Relationship relationship = org.mockito.Mockito.mock(Relationship.class);

        Record record = org.mockito.Mockito.mock(Record.class);
        Result result = org.mockito.Mockito.mock(Result.class);

        when(transaction.run(any(String.class), any(Map.class)))
                .thenReturn(result);

        when(record.get("sourceUuid")).thenReturn(sourceUuid);
        when(record.get("targetUuid")).thenReturn(targetUuid);
        Value relationshipValue = org.mockito.Mockito.mock(Value.class);

        when(record.get("r")).thenReturn(relationshipValue);
        when(relationshipValue.asRelationship()).thenReturn(relationship);

        when(relationship.type()).thenReturn("TREATS");
        when(relationship.asMap()).thenReturn(Map.of("source", "literature"));

        when(result.list(any(Function.class))).thenAnswer(invocation -> {
            Function<Record, de.ipb_halle.onehealth.mcp.domain.model.GraphEdge> mapper = invocation.getArgument(0);
            return List.of(mapper.apply(record));
        });

        var edges = adapter.findEdges(
                "plant-123",
                "disease-456",
                "TREATS",
                10);

        assertEquals(1, edges.size());
        assertEquals("plant-123", edges.get(0).sourceUuid());
        assertEquals("disease-456", edges.get(0).targetUuid());
        assertEquals("TREATS", edges.get(0).relationshipType());
        assertEquals("literature", edges.get(0).properties().get("source"));
    }

    @Test
    void shouldFindNodeByUuid() {

        Node node = org.mockito.Mockito.mock(Node.class);
        Value nodeValue = org.mockito.Mockito.mock(Value.class);
        Record record = org.mockito.Mockito.mock(Record.class);
        Result result = org.mockito.Mockito.mock(Result.class);

        when(transaction.run(any(String.class), any(Map.class)))
                .thenReturn(result);

        when(record.get("n")).thenReturn(nodeValue);
        when(nodeValue.asNode()).thenReturn(node);
        when(node.labels()).thenReturn(List.of("Plant"));
        when(node.get("OHUUID")).thenReturn(
                org.neo4j.driver.Values.value("plant-123"));
        when(node.asMap()).thenReturn(Map.of("name", "Example Plant"));

        when(result.list(any(Function.class))).thenAnswer(invocation -> {
            Function<Record, GraphNode> mapper = invocation.getArgument(0);
            return List.of(mapper.apply(record));
        });

        var resultNode = adapter.findNodeByUuid("plant-123");

        assertEquals(true, resultNode.isPresent());
        assertEquals("plant-123", resultNode.get().uuid());
        assertEquals("Plant", resultNode.get().label());
    }

    @Test
    void shouldReturnEmptyWhenNodeIsNotFound() {

        Result result = org.mockito.Mockito.mock(Result.class);

        when(transaction.run(any(String.class), any(Map.class)))
                .thenReturn(result);

        when(result.list(any(Function.class)))
                .thenReturn(List.of());

        var resultNode = adapter.findNodeByUuid("unknown-uuid");

        assertEquals(true, resultNode.isEmpty());
    }
}
