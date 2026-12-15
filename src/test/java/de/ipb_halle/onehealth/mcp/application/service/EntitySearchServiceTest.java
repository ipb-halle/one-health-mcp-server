package de.ipb_halle.onehealth.mcp.application.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import de.ipb_halle.onehealth.mcp.application.port.out.EntitySearchPort;
import de.ipb_halle.onehealth.mcp.application.port.out.GraphReadPort;
import de.ipb_halle.onehealth.mcp.domain.model.GraphNode;

@ExtendWith(MockitoExtension.class)
class EntitySearchServiceTest {

    @Mock
    private EntitySearchPort entitySearchPort;

    @Mock
    private GraphReadPort graphReadPort;

    @InjectMocks
    private EntitySearchService entitySearchService;

    @Test
    void shouldReturnMatchingNodes() {

        GraphNode node = new GraphNode(
                "uuid-1",
                "Plant",
                Map.of("name", "Ginkgo biloba"));

        when(entitySearchPort.searchEntityIds("Ginkgo", 10))
                .thenReturn(List.of("uuid-1"));

        when(graphReadPort.findNodeByUuid("uuid-1"))
                .thenReturn(Optional.of(node));

        List<GraphNode> results = entitySearchService.search("Ginkgo", 10);

        assertEquals(1, results.size());
        assertEquals("uuid-1", results.get(0).uuid());

        verify(entitySearchPort).searchEntityIds("Ginkgo", 10);
        verify(graphReadPort).findNodeByUuid("uuid-1");
    }

    @Test
    void shouldReturnEmptyListWhenNoEntityIdsFound() {

        when(entitySearchPort.searchEntityIds("Unknown", 10))
                .thenReturn(List.of());

        List<GraphNode> results = entitySearchService.search("Unknown", 10);

        assertTrue(results.isEmpty());

        verifyNoInteractions(graphReadPort);
    }

    @Test
    void shouldUseDefaultLimitWhenLimitIsZero() {

        when(entitySearchPort.searchEntityIds("Ginkgo", 20))
                .thenReturn(List.of());

        entitySearchService.search("Ginkgo", 0);

        verify(entitySearchPort).searchEntityIds("Ginkgo", 20);
    }

    @Test
    void shouldRestrictLimitToMaximumValue() {

        when(entitySearchPort.searchEntityIds("Ginkgo", 50))
                .thenReturn(List.of());

        entitySearchService.search("Ginkgo", 100);

        verify(entitySearchPort).searchEntityIds("Ginkgo", 50);
    }

    @Test
    void shouldRejectBlankQuery() {

        assertThrows(
                IllegalArgumentException.class,
                () -> entitySearchService.search("   ", 10));

        verifyNoInteractions(entitySearchPort, graphReadPort);
    }

    @Test
    void shouldTrimQueryBeforeSearching() {

        when(entitySearchPort.searchEntityIds("Ginkgo", 10))
                .thenReturn(List.of());

        entitySearchService.search("  Ginkgo  ", 10);

        verify(entitySearchPort).searchEntityIds("Ginkgo", 10);
    }
}