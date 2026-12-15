
package de.ipb_halle.onehealth.mcp.application.port.out;

import java.util.List;

public interface EntitySearchPort {

    List<String> searchEntityIds(
            String query,
            int limit);
}
