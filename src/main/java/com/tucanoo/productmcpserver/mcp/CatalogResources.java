package com.tucanoo.productmcpserver.mcp;

import com.tucanoo.productmcpserver.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.stereotype.Component;

/**
 * A single MCP <em>resource</em> to show the second MCP primitive alongside tools.
 *
 * <p>Where a tool is an action the agent <em>calls</em>, a resource is read-only data the agent (or
 * user) can <em>load</em> by URI. Here {@code catalog://products/SKU-1001} returns a product summary.
 * The {@code {sku}} path variable is bound to the method parameter of the same name.
 */
@Component
@RequiredArgsConstructor
public class CatalogResources {

    private final CatalogService catalog;

    @McpResource(uri = "catalog://products/{sku}",
            name = "Product details",
            description = "Human-readable details for a product, addressed by SKU")
    public String product(String sku) {
        return catalog.findBySku(sku)
                .map(p -> """
                        %s — %s
                        Category: %s
                        Price: $%s
                        In stock: %d unit(s)

                        %s""".formatted(
                        p.getSku(), p.getName(), p.getCategory(), p.getPrice(), p.getStock(), p.getDescription()))
                .orElse("No product with SKU " + sku);
    }
}
