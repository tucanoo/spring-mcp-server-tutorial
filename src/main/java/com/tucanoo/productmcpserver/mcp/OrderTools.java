package com.tucanoo.productmcpserver.mcp;

import com.tucanoo.productmcpserver.domain.Order;
import com.tucanoo.productmcpserver.domain.OrderStatus;
import com.tucanoo.productmcpserver.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * MCP tools for orders — including two that <em>change</em> state ({@code create_order} and
 * {@code update_order_status}), which is how we show an agent acting on the app, not just reading it.
 */
@Component
@RequiredArgsConstructor
public class OrderTools {

    private final OrderService orders;

    @McpTool(name = "get_order",
            description = "Get a single order by its numeric ID, including its line items, status and total.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public Order getOrder(
            @McpToolParam(description = "The order ID, e.g. 1001", required = true)
            long orderId) {
        return orders.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("No order with id " + orderId));
    }

    @McpTool(name = "list_orders",
            description = "List orders, optionally filtered by status. "
                    + "Valid statuses: NEW, PAID, SHIPPED, CANCELLED. Leave the status empty to list all orders.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public List<Order> listOrders(
            @McpToolParam(description = "Optional status filter (NEW, PAID, SHIPPED, CANCELLED); empty for all", required = false)
            String status) {
        OrderStatus filter = (status == null || status.isBlank())
                ? null
                : OrderStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        return orders.list(filter);
    }

    @McpTool(name = "create_order",
            description = "Create a new order for a customer: a quantity of a single product, by SKU. "
                    + "This reduces the product's stock and returns the created order.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = false))
    public Order createOrder(
            @McpToolParam(description = "Customer full name, e.g. 'Jane Doe'", required = true)
            String customerName,
            @McpToolParam(description = "Product SKU to order, e.g. 'SKU-1001'", required = true)
            String sku,
            @McpToolParam(description = "Quantity to order (1 or more)", required = true)
            int quantity) {
        return orders.create(customerName, sku, quantity);
    }

    @McpTool(name = "update_order_status",
            description = "Update the status of an existing order. Valid statuses: NEW, PAID, SHIPPED, CANCELLED.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = true))
    public Order updateOrderStatus(
            @McpToolParam(description = "The order ID to update", required = true)
            long orderId,
            @McpToolParam(description = "New status: NEW, PAID, SHIPPED or CANCELLED", required = true)
            String status) {
        OrderStatus newStatus = OrderStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        return orders.updateStatus(orderId, newStatus);
    }
}
