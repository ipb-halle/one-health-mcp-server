package de.ipb_halle.onehealth.mcp.adapter.inbound.mcp;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import de.ipb_halle.onehealth.mcp.application.service.EntitySearchService;
import de.ipb_halle.onehealth.mcp.application.service.GraphQueryService;
import de.ipb_halle.onehealth.mcp.domain.model.GraphEdge;
import de.ipb_halle.onehealth.mcp.domain.model.GraphNode;

@ExtendWith(MockitoExtension.class)
class OneHealthMcpToolsTest {

    @Mock
    private GraphQueryService graphQueryService;

    @Mock
    private EntitySearchService entitySearchService;

    private OneHealthMcpTools mcpTools;

    @BeforeEach
    void setUp() {
        mcpTools = new OneHealthMcpTools(
                graphQueryService, entitySearchService);
    }

    @Test
    void findNodesShouldDelegateToGraphQueryService() {
        List<GraphNode> expected = List.of();

        when(graphQueryService.findNodes("Plant", "uuid-123", 10))
                .thenReturn(expected);

        List<GraphNode> result = mcpTools.findNodes("Plant", "uuid-123", 10);

        assertEquals(expected, result);
        verify(graphQueryService).findNodes("Plant", "uuid-123", 10);
    }

    @Test
    void findNodesShouldUseDefaultLimitWhenLimitIsNull() {
        mcpTools.findNodes(null, null, null);

        verify(graphQueryService).findNodes(null, null, 20);
    }

    @Test
    void findEdgesShouldDelegateToGraphQueryService() {
        List<GraphEdge> expected = List.of();

        when(graphQueryService.findEdges(
                "source-123", "target-456", "PRODUCES", 10))
                .thenReturn(expected);

        List<GraphEdge> result = mcpTools.findEdges(
                "source-123", "target-456", "PRODUCES", 10);

        assertEquals(expected, result);
        verify(graphQueryService).findEdges(
                "source-123", "target-456", "PRODUCES", 10);
    }

    @Test
    void findEdgesShouldUseDefaultLimitWhenLimitIsNull() {
        mcpTools.findEdges(null, null, null, null);

        verify(graphQueryService).findEdges(null, null, null, 20);
    }

    @Test
    void searchShouldDelegateToEntitySearchService() {
        List<GraphNode> expected = List.of();

        when(entitySearchService.search("quercetin", 5))
                .thenReturn(expected);

        List<GraphNode> result = mcpTools.search("quercetin", 5);

        assertEquals(expected, result);
        verify(entitySearchService).search("quercetin", 5);
    }

    @Test
    void searchShouldUseDefaultLimitWhenLimitIsNull() {
        mcpTools.search("quercetin", null);

        verify(entitySearchService).search("quercetin", 20);
    }
}
