package de.ipb_halle.onehealth.mcp.adapter.outbound.neo4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.StreamSupport;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.types.Node;
import org.neo4j.driver.types.Relationship;
import org.springframework.stereotype.Repository;

import de.ipb_halle.onehealth.mcp.application.port.out.GraphReadPort;
import de.ipb_halle.onehealth.mcp.domain.model.GraphEdge;
import de.ipb_halle.onehealth.mcp.domain.model.GraphNode;

@Repository
public class Neo4jGraphReadAdapter implements GraphReadPort {

    private static final String FIND_NODES_QUERY = """
            MATCH (n)
            WHERE ($label IS NULL OR $label IN labels(n))
              AND ($uuid IS NULL OR n.OHUUID = $uuid)
            RETURN n
            LIMIT $limit
            """;

    private static final String FIND_EDGES_QUERY = """
            MATCH (source)-[r]->(target)
            WHERE ($sourceUuid IS NULL OR source.OHUUID = $sourceUuid)
              AND ($targetUuid IS NULL OR target.OHUUID = $targetUuid)
              AND ($relationshipType IS NULL OR type(r) = $relationshipType)
            RETURN source.OHUUID AS sourceUuid,
                   target.OHUUID AS targetUuid,
                   r
            LIMIT $limit
            """;

    private static final String FIND_NODE_BY_UUID_QUERY = """
            MATCH (n)
            WHERE n.OHUUID = $uuid
            RETURN n
            LIMIT 1
            """;

    private final Driver driver;

    public Neo4jGraphReadAdapter(Driver driver) {
        this.driver = driver;
    }

    @Override
    public List<GraphNode> findNodes(
            String label,
            String uuid,
            int limit) {

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("label", label);
        parameters.put("uuid", uuid);
        parameters.put("limit", limit);

        try (Session session = driver.session()) {
            return session.executeRead(transaction -> transaction.run(FIND_NODES_QUERY, parameters)
                    .list(record -> mapNode(record.get("n").asNode(), label)));
        }
    }

    @Override
    public List<GraphEdge> findEdges(
            String sourceUuid,
            String targetUuid,
            String relationshipType,
            int limit) {

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("sourceUuid", sourceUuid);
        parameters.put("targetUuid", targetUuid);
        parameters.put("relationshipType", relationshipType);
        parameters.put("limit", limit);

        try (Session session = driver.session()) {
            return session.executeRead(transaction -> transaction.run(FIND_EDGES_QUERY, parameters)
                    .list(record -> {
                        Relationship relationship = record.get("r").asRelationship();

                        return new GraphEdge(
                                record.get("sourceUuid").asString(null),
                                record.get("targetUuid").asString(null),
                                relationship.type(),
                                relationship.asMap());
                    }));
        }
    }

    @Override
    public Optional<GraphNode> findNodeByUuid(String uuid) {

        try (Session session = driver.session()) {
            return session.executeRead(transaction -> transaction.run(
                    FIND_NODE_BY_UUID_QUERY,
                    Map.of("uuid", uuid))
                    .list(record -> mapNode(record.get("n").asNode()))
                    .stream()
                    .findFirst());
        }
    }

    private GraphNode mapNode(Node node) {
        return mapNode(node, null);
    }

    private GraphNode mapNode(Node node, String preferredLabel) {

        List<String> labels = StreamSupport.stream(
                node.labels().spliterator(), false)
                .toList();

        String label = preferredLabel != null && labels.contains(preferredLabel)
                ? preferredLabel
                : labels.stream()
                        .sorted()
                        .findFirst()
                        .orElse("");

        return new GraphNode(
                node.get("OHUUID").asString(null),
                label,
                node.asMap());
    }
}
