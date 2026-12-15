
package de.ipb_halle.onehealth.mcp.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import de.ipb_halle.onehealth.mcp.application.port.out.GraphReadPort;
import de.ipb_halle.onehealth.mcp.domain.model.GraphEdge;
import de.ipb_halle.onehealth.mcp.domain.model.GraphNode;

@Service
public class GraphQueryService {

    private static final int DEFAULT_LIMIT = 20;
    private static final int MAX_LIMIT = 50;

    private final GraphReadPort graphReadPort;

    public GraphQueryService(GraphReadPort graphReadPort) {
        this.graphReadPort = graphReadPort;
    }

    public List<GraphNode> findNodes(
            String label,
            String uuid,
            int limit) {

        return graphReadPort.findNodes(
                normalizeFilter(label),
                normalizeFilter(uuid),
                normalizeLimit(limit));
    }

    public List<GraphEdge> findEdges(
            String sourceUuid,
            String targetUuid,
            String relationshipType,
            int limit) {

        return graphReadPort.findEdges(
                normalizeFilter(sourceUuid),
                normalizeFilter(targetUuid),
                normalizeFilter(relationshipType),
                normalizeLimit(limit));
    }

    private int normalizeLimit(int limit) {
        if (limit <= 0) {
            return DEFAULT_LIMIT;
        }

        return Math.min(limit, MAX_LIMIT);
    }

    private String normalizeFilter(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}
