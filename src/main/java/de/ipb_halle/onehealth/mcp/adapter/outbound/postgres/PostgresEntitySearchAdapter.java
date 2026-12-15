
package de.ipb_halle.onehealth.mcp.adapter.outbound.postgres;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import de.ipb_halle.onehealth.mcp.application.port.out.EntitySearchPort;

@Repository
public class PostgresEntitySearchAdapter implements EntitySearchPort {

    private static final String SEARCH_ENTITY_IDS_SQL = """
            SELECT DISTINCT entityid
            FROM entity_string_index
            WHERE key ILIKE ?
            LIMIT ?
            """;

    private final JdbcTemplate jdbcTemplate;

    public PostgresEntitySearchAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<String> searchEntityIds(String query, int limit) {

        String searchPattern = "%" + query + "%";

        return jdbcTemplate.query(
                SEARCH_ENTITY_IDS_SQL,
                (resultSet, rowNumber) -> resultSet.getString("entityid"),
                searchPattern,
                limit);
    }
}
