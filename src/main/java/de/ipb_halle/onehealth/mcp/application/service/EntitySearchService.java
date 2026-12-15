package de.ipb_halle.onehealth.mcp.application.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import de.ipb_halle.onehealth.mcp.application.port.out.EntitySearchPort;
import de.ipb_halle.onehealth.mcp.application.port.out.GraphReadPort;
import de.ipb_halle.onehealth.mcp.domain.model.GraphNode;

@Service
public class EntitySearchService {

    private static final int DEFAULT_LIMIT = 20;
    private static final int MAX_LIMIT = 50;

    private final EntitySearchPort entitySearchPort;
    private final GraphReadPort graphReadPort;

    public EntitySearchService(
            EntitySearchPort entitySearchPort,
            GraphReadPort graphReadPort) {
        this.entitySearchPort = entitySearchPort;
        this.graphReadPort = graphReadPort;
    }

    public List<GraphNode> search(String query, int limit) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Search query must not be empty");
        }

        if (limit <= 0) {
            limit = DEFAULT_LIMIT;
        }

        if (limit > MAX_LIMIT) {
            limit = MAX_LIMIT;
        }

        List<String> entityIds = entitySearchPort.searchEntityIds(query.trim(), limit);

        List<GraphNode> results = new ArrayList<>();

        for (String entityId : entityIds) {
            graphReadPort.findNodeByUuid(entityId)
                    .ifPresent(results::add);
        }

        return results;
    }
}