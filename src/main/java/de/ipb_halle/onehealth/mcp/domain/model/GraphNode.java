package de.ipb_halle.onehealth.mcp.domain.model;

import java.util.Map;

public record GraphNode(
        String uuid,
        String label,
        Map<String, Object> properties) {
}