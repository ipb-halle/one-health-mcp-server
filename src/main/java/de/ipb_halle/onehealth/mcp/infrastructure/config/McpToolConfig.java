
package de.ipb_halle.onehealth.mcp.infrastructure.config;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import de.ipb_halle.onehealth.mcp.adapter.inbound.mcp.OneHealthMcpTools;

@Configuration(proxyBeanMethods = false)
public class McpToolConfig {

    @Bean
    public ToolCallbackProvider oneHealthToolCallbackProvider(
            OneHealthMcpTools oneHealthMcpTools) {

        return MethodToolCallbackProvider.builder()
                .toolObjects(oneHealthMcpTools)
                .build();
    }
}
