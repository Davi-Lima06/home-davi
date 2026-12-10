package br.com.davi.homedavi.sales.adapter.in.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SalesMcpConfiguration {
  @Bean
  ToolCallbackProvider salesToolCallbackProvider(SalesMcpTools salesMcpTools) {
    return MethodToolCallbackProvider.builder().toolObjects(salesMcpTools).build();
  }
}
