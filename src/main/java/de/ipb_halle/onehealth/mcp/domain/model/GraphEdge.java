package de.ipb_halle.onehealth.mcp.domain.model;

import java.util.Map;

public record GraphEdge(
        String sourceUuid,
        String targetUuid,
        String relationshipType,
        Map<String, Object> properties) {
}