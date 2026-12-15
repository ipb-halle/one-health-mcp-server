
package de.ipb_halle.onehealth.mcp.adapter.outbound.postgres;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

@ExtendWith(MockitoExtension.class)
class PostgresEntitySearchAdapterTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private PostgresEntitySearchAdapter adapter;

    @Test
    void shouldSearchEntityIdsUsingQueryAndLimit() {

        when(jdbcTemplate.query(
                any(String.class),
                any(RowMapper.class),
                eq("%aspirin%"),
                eq(10)))
                .thenReturn(List.of("id-1", "id-2"));

        List<String> results = adapter.searchEntityIds("aspirin", 10);

        assertEquals(List.of("id-1", "id-2"), results);

        verify(jdbcTemplate).query(
                any(String.class),
                any(RowMapper.class),
                eq("%aspirin%"),
                eq(10));
    }
}
