
package de.ipb_halle.onehealth.mcp.adapter.inbound.mcp;

import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import de.ipb_halle.onehealth.mcp.application.service.EntitySearchService;
import de.ipb_halle.onehealth.mcp.application.service.GraphQueryService;
import de.ipb_halle.onehealth.mcp.domain.model.GraphEdge;
import de.ipb_halle.onehealth.mcp.domain.model.GraphNode;

@Component
public class OneHealthMcpTools {

    private final GraphQueryService graphQueryService;
    private final EntitySearchService entitySearchService;

    public OneHealthMcpTools(
            GraphQueryService graphQueryService,
            EntitySearchService entitySearchService) {
        this.graphQueryService = graphQueryService;
        this.entitySearchService = entitySearchService;
    }

    @Tool(name = "nodes", description = "Retrieve graph nodes with optional label and UUID filters.")
    public List<GraphNode> findNodes(
            @ToolParam(description = "Node label", required = false) String label,
            @ToolParam(description = "Node OHUUID", required = false) String uuid,
            @ToolParam(description = "Maximum number of results", required = false) Integer limit) {

        return graphQueryService.findNodes(
                label, uuid, limit == null ? 20 : limit);
    }

    @Tool(name = "edges", description = "Retrieve graph relationships with optional source, target and relationship type filters.")
    public List<GraphEdge> findEdges(
            @ToolParam(description = "Source node OHUUID", required = false) String sourceUuid,
            @ToolParam(description = "Target node OHUUID", required = false) String targetUuid,
            @ToolParam(description = "Relationship type", required = false) String relationshipType,
            @ToolParam(description = "Maximum number of results", required = false) Integer limit) {

        return graphQueryService.findEdges(
                sourceUuid,
                targetUuid,
                relationshipType,
                limit == null ? 20 : limit);
    }

    @Tool(name = "search", description = "Search N1H entities by keyword and return matching graph nodes.")
    public List<GraphNode> search(
            @ToolParam(description = "Search keyword", required = true) String query,
            @ToolParam(description = "Maximum number of results", required = false) Integer limit) {

        return entitySearchService.search(
                query, limit == null ? 20 : limit);
    }
}
