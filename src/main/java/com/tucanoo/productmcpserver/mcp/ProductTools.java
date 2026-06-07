package com.tucanoo.productmcpserver.mcp;

import com.tucanoo.productmcpserver.domain.Product;
import com.tucanoo.productmcpserver.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MCP tools for the product catalog.
 *
 * <p>Each method is a normal Spring bean method annotated with {@link McpTool}. Spring AI's
 * annotation scanner discovers them on startup, generates a JSON schema from the parameters,
 * and advertises them to any connected AI agent. The bodies just delegate to {@link CatalogService}
 * — the MCP layer stays thin.
 */
@Component
@RequiredArgsConstructor
public class ProductTools {

    private final CatalogService catalog;

    @McpTool(name = "search_products",
            description = "Search the product catalog by keyword. Matches product name, description, "
                    + "category or SKU. Returns matching products with their price and current stock.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public List<Product> searchProducts(
            @McpToolParam(description = "Keyword to search for, e.g. 'headphones' or 'keyboard'", required = true)
            String query) {
        return catalog.search(query);
    }

    @McpTool(name = "get_product",
            description = "Get the full details of a single product by its SKU.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public Product getProduct(
            @McpToolParam(description = "The product SKU, e.g. 'SKU-1001'", required = true)
            String sku) {
        return catalog.findBySku(sku)
                .orElseThrow(() -> new IllegalArgumentException("No product with SKU " + sku));
    }

    @McpTool(name = "check_stock",
            description = "Check how many units of a product are currently in stock, by SKU.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public StockInfo checkStock(
            @McpToolParam(description = "The product SKU to check, e.g. 'SKU-1002'", required = true)
            String sku) {
        Product product = catalog.findBySku(sku)
                .orElseThrow(() -> new IllegalArgumentException("No product with SKU " + sku));
        return new StockInfo(product.getSku(), product.getName(), product.getStock(), product.getStock() > 0);
    }
}
