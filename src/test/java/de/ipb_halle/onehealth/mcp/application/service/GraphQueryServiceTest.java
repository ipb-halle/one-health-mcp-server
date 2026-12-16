
package de.ipb_halle.onehealth.mcp.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import de.ipb_halle.onehealth.mcp.application.port.out.GraphReadPort;
import de.ipb_halle.onehealth.mcp.domain.model.GraphEdge;
import de.ipb_halle.onehealth.mcp.domain.model.GraphNode;

@ExtendWith(MockitoExtension.class)
class GraphQueryServiceTest {

    @Mock
    private GraphReadPort graphReadPort;

    private GraphQueryService graphQueryService;

    @BeforeEach
    void setUp() {
        graphQueryService = new GraphQueryService(graphReadPort);
    }

    @Test
    void findNodesShouldNormalizeFiltersAndLimit() {
        List<GraphNode> expected = List.of();

        when(graphReadPort.findNodes("Plant", "uuid-123", 10))
                .thenReturn(expected);

        List<GraphNode> result = graphQueryService.findNodes(" Plant ", " uuid-123 ", 10);

        assertEquals(expected, result);
        verify(graphReadPort).findNodes("Plant", "uuid-123", 10);
    }

    @Test
    void findNodesShouldConvertBlankFiltersToNull() {
        graphQueryService.findNodes(" ", "", 10);

        verify(graphReadPort).findNodes(null, null, 10);
    }

    @Test
    void findNodesShouldUseDefaultLimitWhenLimitIsZeroOrNegative() {
        graphQueryService.findNodes(null, null, 0);

        verify(graphReadPort).findNodes(null, null, 20);
    }

    @Test
    void findNodesShouldCapLimitAtFifty() {
        graphQueryService.findNodes(null, null, 100);

        verify(graphReadPort).findNodes(null, null, 50);
    }

    @Test
    void findEdgesShouldNormalizeFiltersAndLimit() {
        List<GraphEdge> expected = List.of();

        when(graphReadPort.findEdges(
                "uuid-source", "uuid-target", "PRODUCES", 10))
                .thenReturn(expected);

        List<GraphEdge> result = graphQueryService.findEdges(
                " uuid-source ",
                " uuid-target ",
                " PRODUCES ",
                10);

        assertEquals(expected, result);

        verify(graphReadPort).findEdges(
                "uuid-source", "uuid-target", "PRODUCES", 10);
    }

    @Test
    void findEdgesShouldConvertBlankFiltersToNull() {
        graphQueryService.findEdges("", " ", null, 10);

        verify(graphReadPort).findEdges(null, null, null, 10);
    }

    @Test
    void findEdgesShouldUseDefaultLimitWhenLimitIsNegative() {
        graphQueryService.findEdges(null, null, null, -1);

        verify(graphReadPort).findEdges(null, null, null, 20);
    }

    @Test
    void findEdgesShouldCapLimitAtFifty() {
        graphQueryService.findEdges(null, null, null, 100);

        verify(graphReadPort).findEdges(null, null, null, 50);
    }
}
