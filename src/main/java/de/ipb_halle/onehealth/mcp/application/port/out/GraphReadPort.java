
package de.ipb_halle.onehealth.mcp.application.port.out;

import java.util.List;
import java.util.Optional;

import de.ipb_halle.onehealth.mcp.domain.model.GraphEdge;
import de.ipb_halle.onehealth.mcp.domain.model.GraphNode;

public interface GraphReadPort {

    List<GraphNode> findNodes(
            String label,
            String uuid,
            int limit);

    List<GraphEdge> findEdges(
            String sourceUuid,
            String targetUuid,
            String relationshipType,
            int limit);

    Optional<GraphNode> findNodeByUuid(String uuid);
}
